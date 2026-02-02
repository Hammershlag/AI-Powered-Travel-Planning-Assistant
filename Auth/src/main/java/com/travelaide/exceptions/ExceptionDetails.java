package com.travelaide.exceptions;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.travelaide.utils.JsonDateDeserializer;
import com.travelaide.utils.JsonDateSerializer;
import lombok.Getter;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

public class ExceptionDetails {

  @JsonDeserialize(using = JsonDateDeserializer.class)
  @JsonSerialize(using = JsonDateSerializer.class)
  private final LocalDateTime timestamp;

  @Getter private final HttpStatus status;

  @Getter private final String errorMessage;

  public ExceptionDetails(HttpStatus status, String errorMessage) {
    timestamp = LocalDateTime.now();
    this.status = status;
    this.errorMessage = errorMessage;
  }
}
