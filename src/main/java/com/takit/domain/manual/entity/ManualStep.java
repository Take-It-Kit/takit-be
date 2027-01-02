/* 
 * Copyright (c) TAKIT 
 */
package com.takit.domain.manual.entity;

import java.time.LocalDateTime;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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

import com.takit.domain.manual.exception.ManualErrorCode;
import com.takit.global.exception.CustomException;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "manual_step")
@Check(constraints = "(recipe_id IS NULL) <> (task_manual_id IS NULL)")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
public class ManualStep {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long manualStepId;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "recipe_id")
  private Recipe recipe;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "task_manual_id")
  private TaskManual taskManual;

  @Column(nullable = false, columnDefinition = "text")
  private String content;

  @Column(nullable = false)
  private int sortOrder;

  @CreationTimestamp
  @Column(nullable = false, updatable = false)
  private LocalDateTime createdAt;

  @UpdateTimestamp
  @Column(nullable = false)
  private LocalDateTime updatedAt;

  @PrePersist
  @PreUpdate
  void validateParent() {
    if (Objects.isNull(recipe) == Objects.isNull(taskManual)) {
      throw new CustomException(ManualErrorCode.INVALID_STEP_PARENT);
    }
  }
}
