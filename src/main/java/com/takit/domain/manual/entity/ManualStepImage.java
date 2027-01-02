/* 
 * Copyright (c) TAKIT 
 */
package com.takit.domain.manual.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;

import com.takit.domain.image.entity.Image;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "manual_step_image")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ManualStepImage {
  @EmbeddedId private ManualStepImageId id = new ManualStepImageId();

  @MapsId("manualStepId")
  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "manual_step_id")
  private ManualStep manualStep;

  @MapsId("imageId")
  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "image_id")
  private Image image;

  @Column(nullable = false)
  private int sortOrder;

  public ManualStepImage(ManualStep manualStep, Image image, int sortOrder) {
    this.manualStep = manualStep;
    this.image = image;
    this.sortOrder = sortOrder;
  }
}
