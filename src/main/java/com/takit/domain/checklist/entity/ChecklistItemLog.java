/* 
 * Copyright (c) TAKIT 
 */
package com.takit.domain.checklist.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import org.hibernate.annotations.CreationTimestamp;

import com.takit.domain.store.entity.StoreMember;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(
    name = "checklist_item_log",
    uniqueConstraints = @UniqueConstraint(columnNames = {"checklist_item_id", "work_date"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
public class ChecklistItemLog {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long checklistItemLogId;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "checklist_item_id", nullable = false)
  private ChecklistItem checklistItem;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "store_member_id", nullable = false)
  private StoreMember storeMember;

  @Column(nullable = false)
  private LocalDate workDate;

  @CreationTimestamp
  @Column(nullable = false, updatable = false)
  private LocalDateTime completedAt;
}
