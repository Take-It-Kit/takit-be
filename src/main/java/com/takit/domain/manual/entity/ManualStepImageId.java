/* 
 * Copyright (c) TAKIT 
 */
package com.takit.domain.manual.entity;

import java.io.Serializable;

import jakarta.persistence.Embeddable;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Embeddable
@Getter
@EqualsAndHashCode
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class ManualStepImageId implements Serializable {
  private Long manualStepId;
  private Long imageId;
}
