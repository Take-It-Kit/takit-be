/* 
 * Copyright (c) TAKIT 
 */
package com.takit.domain.checklist.entity;

import static org.junit.jupiter.api.Assertions.*;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.takit.domain.checklist.enums.RepeatType;
import com.takit.domain.checklist.exception.ChecklistErrorCode;
import com.takit.global.exception.CustomException;

class ChecklistTest {
  private final LocalDate friday = LocalDate.of(2026, 12, 25);

  @Test
  void overnightStartsOnScheduledDay() {
    Checklist list =
        Checklist.builder()
            .repeatType(RepeatType.WEEKLY)
            .dayOfWeek(Set.of(DayOfWeek.FRIDAY))
            .startTime(LocalTime.of(22, 0))
            .endTime(LocalTime.of(2, 0))
            .build();
    list.validateSchedule();
    assertTrue(list.endsNextDay());
    assertTrue(list.appliesOn(friday));
    assertFalse(list.appliesOn(friday.plusDays(1)));
  }

  @Test
  void onceWithoutTime() {
    Checklist list = Checklist.builder().repeatType(RepeatType.ONCE).specificDate(friday).build();
    list.validateSchedule();
    assertTrue(list.appliesOn(friday));
    assertFalse(list.appliesOn(friday.plusWeeks(1)));
    assertFalse(list.endsNextDay());
  }

  @Test
  void rejectsIncompleteSchedule() {
    CustomException missing =
        assertThrows(
            CustomException.class,
            () -> Checklist.builder().repeatType(RepeatType.WEEKLY).build().validateSchedule());
    assertSame(ChecklistErrorCode.INVALID_REPEAT_SETTING, missing.getErrorCode());
    CustomException invalid =
        assertThrows(
            CustomException.class,
            () ->
                Checklist.builder()
                    .repeatType(RepeatType.ONCE)
                    .specificDate(friday)
                    .startTime(LocalTime.NOON)
                    .build()
                    .validateSchedule());
    assertSame(ChecklistErrorCode.INVALID_WORK_TIME, invalid.getErrorCode());
  }

  @Test
  void weekdayCodesRoundTrip() {
    WeekdayConverter converter = new WeekdayConverter();
    for (DayOfWeek day : DayOfWeek.values()) {
      assertEquals(day, converter.convertToEntityAttribute(converter.convertToDatabaseColumn(day)));
    }
  }
}
