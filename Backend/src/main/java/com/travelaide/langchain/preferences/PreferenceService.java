package com.travelaide.langchain.preferences;

import com.travelaide.user.CurrentUserService;
import lombok.CustomLog;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@CustomLog
@Service
@RequiredArgsConstructor
public class PreferenceService {
  private final PreferenceRepository preferenceRepository;
  private final CurrentUserService currentUserService;

  // Weight calculation configuration
  private static final int NEUTRAL = 5000;
  private static final int MIN_VAL = 0;
  private static final int MAX_VAL = 10000;
  private static final int EPSILON = 250;
  private static final int MULTIPLIER = 100;
  private static final int MAX_COUNT = 10;
  private static final int DECAY_STEP = 250;

  private record WeightAndCount(Short weight, Integer count) {}

  public List<Preference> updatePreferences(PreferenceDTO preferenceDTO) {
    Preferences finalPreferences = new Preferences();
    List<Preference> preferencesList = new java.util.ArrayList<>();

    Preferences existing =
        preferenceRepository.findFirstByUserIdAndType(
            currentUserService.getId(), PreferenceType.GENERAL);

    if (existing != null) {
      finalPreferences.setId(existing.getId());
      finalPreferences.setUser(existing.getUser());
      finalPreferences.setType(existing.getType());
    } else {
      finalPreferences.setUser(currentUserService.getUser());
      finalPreferences.setType(PreferenceType.GENERAL);
    }

    if (preferenceDTO.getPreferences() != null) {
      for (PreferenceDTO.SinglePreference pref : preferenceDTO.getPreferences()) {
        WeightAndCount result;

        String safeKey = pref.getKey();
        if (pref.getKey().matches(".*_\\d+$")) {
          safeKey = pref.getKey().trim().toLowerCase().replaceAll("_\\d+$", "");
        }

        if (existing != null && existing.getPreferences() != null) {
          Preference dbPref =
              findPreferenceByKeyAndValue(safeKey, pref.getValue(), existing.getPreferences());
          if (dbPref != null) {
            result =
                calculateNewWeightForPreference(
                    pref.getImportance(), dbPref.getWeight(), dbPref.getCount());
          } else {
            result = calculateNewWeightForPreference(pref.getImportance(), null, null);
          }
        } else {
          result = calculateNewWeightForPreference(pref.getImportance(), null, null);
        }
        if (result.weight() == NEUTRAL && result.count() == 0) {
          continue;
        }
        preferencesList.add(
            new Preference(safeKey, pref.getValue(), result.weight(), result.count()));
      }
    }

    if (existing != null && existing.getPreferences() != null) {
      for (Preference pref : existing.getPreferences()) {
        if (findPreferenceByKeyAndValue(pref.getKey(), pref.getValue(), preferencesList) == null) {
          WeightAndCount result = decayPreference(pref.getWeight(), pref.getCount());
          if (result.weight() == NEUTRAL && result.count() == 0) {
            continue;
          }
          preferencesList.add(
              new Preference(pref.getKey(), pref.getValue(), result.weight(), result.count()));
        }
      }
    }

    finalPreferences.setPreferences(preferencesList);
    Preferences saved = preferenceRepository.save(finalPreferences);
    if (saved.getId() == null) {
      log.error("Failed to update preferences for user: {}", currentUserService.getId());
      return null;
    }
    return preferencesList;
  }

  private WeightAndCount calculateNewWeightForPreference(
      Importance importance, Short oldWeight, Integer count) {
    // 0. Safety Checks & Initialization
    int currentWeight = (oldWeight != null) ? oldWeight : NEUTRAL;
    int currentCount = (count != null) ? count : 0;
    int scalar = importance.getScalar();

    // 1. Analyze Current Stance
    int currentSign = 0;
    if (currentWeight > NEUTRAL + EPSILON) {
      currentSign = 1;
    } else if (currentWeight < NEUTRAL - EPSILON) {
      currentSign = -1;
    }

    // 3. Update Momentum (Count)
    if (currentCount != 0 && (importance.equals(Importance.NEUTRAL) || currentSign == 0)) {
      // SPECIAL CASE: Explicit Neutral
      // If the user says "Neutral", we dampen the momentum.
      // We aren't reinforcing, nor conflicting, just fading interest.
      currentCount = currentCount < 0 ? currentCount - 1 : currentCount + 1;
    } else if (scalar > 0) {
      // Reinforce existing or neutral state
      currentCount++;
    } else if (scalar < 0) {
      // Conflict (e.g., Liked vs Unliked)
      currentCount--;
    }

    // 4. Clamp Momentum & Check for Reset
    if (Math.abs(currentCount) > MAX_COUNT) {
      currentCount = currentCount < 0 ? -MAX_COUNT : MAX_COUNT;
    }

    // If momentum drops to zero, it means the user's preference
    // has faded or been neutralized. We hard reset to start fresh.
    if (currentCount == 0) {
      return new WeightAndCount((short) NEUTRAL, 0);
    }

    // 5. Calculate Weight Delta
    // If scalar is 0 (Neutral), delta will be 0.
    // The weight stays the same, but the count (stability) has decreased.
    int delta = scalar * MULTIPLIER * currentCount;

    // 6. Apply & Clamp Weight
    int newWeight = currentWeight + delta;

    if (newWeight > MAX_VAL) newWeight = MAX_VAL;
    if (newWeight < MIN_VAL) newWeight = MIN_VAL;

    // 7. Check Final Dead-zone
    if (newWeight >= (NEUTRAL - EPSILON) && newWeight <= (NEUTRAL + EPSILON)) {
      return new WeightAndCount((short) NEUTRAL, 0);
    }

    return new WeightAndCount((short) newWeight, currentCount);
  }

  private WeightAndCount decayPreference(Short oldWeight, Integer count) {
    int currentWeight = (oldWeight != null) ? oldWeight : NEUTRAL;
    int currentCount = (count != null) ? count : 0;

    // If already neutral/reset, do nothing
    if (currentCount == 0 || currentWeight == NEUTRAL) {
      return new WeightAndCount((short) NEUTRAL, 0);
    }

    // 1. Calculate Decay Direction
    if (currentWeight > NEUTRAL) {
      currentWeight -= DECAY_STEP;
      // Don't overshoot below Neutral
      if (currentWeight < NEUTRAL) currentWeight = NEUTRAL;
    } else {
      currentWeight += DECAY_STEP;
      // Don't overshoot above Neutral
      if (currentWeight > NEUTRAL) currentWeight = NEUTRAL;
    }

    // 2. Check Dead-zone
    // If the weight has drifted inside the epsilon deadzone,
    // the preference is now too weak to matter. We fully reset it.
    if (currentWeight >= (NEUTRAL - EPSILON) && currentWeight <= (NEUTRAL + EPSILON)) {
      // Reset both weight AND momentum
      return new WeightAndCount((short) NEUTRAL, 0);
    }

    // 3. Return Update
    // We update the weight, but we KEEP the count.
    return new WeightAndCount((short) currentWeight, currentCount);
  }

  public List<Preference> getPreferences() {
    Preferences p =
        preferenceRepository.findFirstByUserIdAndType(
            currentUserService.getId(), PreferenceType.GENERAL);
    return p != null ? p.getPreferences() : null;
  }

  public List<Preference> getPreferencesWithoutCount() {
    List<Preference> preferences = getPreferences();
    if (preferences == null) {
      return new ArrayList<>();
    }
    return preferences.stream()
        .map(pref -> new Preference(pref.getKey(), pref.getValue(), pref.getWeight(), null))
        .toList();
  }

  public Map<String, String> getPreferenceKeysAndValues() {
    List<Preference> preferences = getPreferences();
    if (preferences == null) {
      return new HashMap<>();
    }

    Map<String, String> result = new HashMap<>();
    Map<String, Integer> keyCounters = new HashMap<>();

    for (Preference pref : preferences) {
      String baseKey = pref.getKey();
      String value = pref.getValue();

      int counter = keyCounters.getOrDefault(baseKey, 0);

      String finalKey = baseKey + "_" + counter;
      result.put(finalKey, value);
      keyCounters.put(baseKey, counter + 1);
    }

    return result;
  }

  private Preference findPreferenceByKeyAndValue(
      String key, String value, List<Preference> preferences) {
    for (Preference pref : preferences) {
      if (pref.getKey().equals(key) && pref.getValue().equals(value)) {
        return pref;
      }
    }
    return null;
  }
}
