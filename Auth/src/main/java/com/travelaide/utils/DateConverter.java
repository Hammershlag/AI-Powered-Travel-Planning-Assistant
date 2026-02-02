package com.travelaide.utils;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Date;


@Component
@RequiredArgsConstructor
public class DateConverter {
  private final Clock clock;

  public Date toDate(LocalDateTime localDateTime) {
    if (localDateTime == null) {
      return null;
    }
    return Date.from(localDateTime.atZone(clock.getZone()).toInstant());
  }

  public LocalDateTime toLocalDateTime(Date date) {
    if (date == null) {
      return null;
    }
    return LocalDateTime.ofInstant(date.toInstant(), clock.getZone());
  }
}
