package com.travelaide.langchain.preferences;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PreferenceRepository extends JpaRepository<Preferences, String> {
  Preferences findFirstByUserIdAndType(String userId, PreferenceType type);
}
