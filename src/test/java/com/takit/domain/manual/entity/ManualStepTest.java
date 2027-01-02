/* 
 * Copyright (c) TAKIT 
 */
package com.takit.domain.manual.entity;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import com.takit.domain.manual.exception.ManualErrorCode;
import com.takit.global.exception.CustomException;

class ManualStepTest {
  @Test
  void exactlyOneParent() {
    Recipe recipe = Recipe.builder().build();
    TaskManual task = TaskManual.builder().build();
    ManualStep.builder().recipe(recipe).build().validateParent();
    ManualStep.builder().taskManual(task).build().validateParent();
    CustomException missing =
        assertThrows(CustomException.class, () -> ManualStep.builder().build().validateParent());
    assertSame(ManualErrorCode.INVALID_STEP_PARENT, missing.getErrorCode());
    CustomException invalid =
        assertThrows(
            CustomException.class,
            () -> ManualStep.builder().recipe(recipe).taskManual(task).build().validateParent());
    assertSame(ManualErrorCode.INVALID_STEP_PARENT, invalid.getErrorCode());
  }
}
