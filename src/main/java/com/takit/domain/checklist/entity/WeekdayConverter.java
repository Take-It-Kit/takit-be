/* 
 * Copyright (c) TAKIT 
 */
package com.takit.domain.checklist.entity;

import java.time.DayOfWeek;
import java.util.Arrays;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class WeekdayConverter implements AttributeConverter<DayOfWeek, String> {
  @Override
  public String convertToDatabaseColumn(DayOfWeek day) {
    return day == null ? null : day.name().substring(0, 3);
  }

  @Override
  public DayOfWeek convertToEntityAttribute(String value) {
    if (value == null) return null;
    return Arrays.stream(DayOfWeek.values())
        .filter(day -> convertToDatabaseColumn(day).equals(value))
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException("잘못된 요일 코드"));
  }
}
