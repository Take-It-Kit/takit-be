/* 
 * Copyright (c) TAKIT 
 */
package com.takit.domain.checklist.exception;

import org.springframework.http.HttpStatus;

import com.takit.global.exception.model.BaseErrorCode;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ChecklistErrorCode implements BaseErrorCode {
  INVALID_REPEAT_SETTING("CL001", "반복 요일 또는 특정 날짜를 지정해야 합니다.", HttpStatus.BAD_REQUEST),
  INVALID_WORK_TIME("CL002", "시작과 종료 시간은 서로 다르게 입력하거나 둘 다 생략해야 합니다.", HttpStatus.BAD_REQUEST);

  private final String code;
  private final String message;
  private final HttpStatus status;
}
