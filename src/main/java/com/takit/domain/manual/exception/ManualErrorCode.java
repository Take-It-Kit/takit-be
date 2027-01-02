/* 
 * Copyright (c) TAKIT 
 */
package com.takit.domain.manual.exception;

import org.springframework.http.HttpStatus;

import com.takit.global.exception.model.BaseErrorCode;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ManualErrorCode implements BaseErrorCode {
  INVALID_STEP_PARENT("M001", "단계에는 업무 또는 레시피 하나만 지정해야 합니다.", HttpStatus.BAD_REQUEST);

  private final String code;
  private final String message;
  private final HttpStatus status;
}
