/* 
 * Copyright (c) TAKIT 
 */
package com.takit.domain.checklist.entity;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import org.hibernate.annotations.Check;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.takit.domain.checklist.enums.RepeatType;
import com.takit.domain.checklist.exception.ChecklistErrorCode;
import com.takit.domain.store.entity.Store;
import com.takit.global.exception.CustomException;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "checklist")
@Check(
    constraints =
        "((repeat_type = 'WEEKLY' AND specific_date IS NULL) OR (repeat_type = 'ONCE' AND specific_date IS NOT NULL)) AND ((start_time IS NULL AND end_time IS NULL) OR (start_time IS NOT NULL AND end_time IS NOT NULL AND start_time <> end_time))")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
public class Checklist {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long checklistId;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "store_id", nullable = false)
  private Store store;

  @Column(nullable = false, length = 100)
  private String name;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private RepeatType repeatType;

  private LocalDate specificDate;

  private LocalTime startTime;

  private LocalTime endTime;

  @Getter(AccessLevel.NONE)
  @Column(nullable = false)
  private boolean isNextDay;

  @CreationTimestamp
  @Column(nullable = false, updatable = false)
  private LocalDateTime createdAt;

  @UpdateTimestamp
  @Column(nullable = false)
  private LocalDateTime updatedAt;

  @ElementCollection
  @CollectionTable(name = "checklist_day", joinColumns = @JoinColumn(name = "checklist_id"))
  @Convert(converter = WeekdayConverter.class)
  @Column(nullable = false, length = 3)
  @Builder.Default
  private Set<DayOfWeek> dayOfWeek = new HashSet<>();

  public Set<DayOfWeek> getDayOfWeek() {
    return Collections.unmodifiableSet(dayOfWeek);
  }

  public boolean endsNextDay() {
    return startTime != null && endTime != null && endTime.isBefore(startTime);
  }

  public boolean appliesOn(LocalDate date) {
    return repeatType == RepeatType.ONCE
        ? date.equals(specificDate)
        : dayOfWeek.contains(date.getDayOfWeek());
  }

  @PrePersist
  @PreUpdate
  void validateSchedule() {
    boolean weekly = repeatType == RepeatType.WEEKLY;
    if (Objects.isNull(repeatType)
        || weekly != (specificDate == null)
        || weekly == dayOfWeek.isEmpty()) {
      throw new CustomException(ChecklistErrorCode.INVALID_REPEAT_SETTING);
    }
    if ((startTime == null) != (endTime == null)
        || (startTime != null && startTime.equals(endTime))) {
      throw new CustomException(ChecklistErrorCode.INVALID_WORK_TIME);
    }
    isNextDay = endsNextDay();
  }
}
