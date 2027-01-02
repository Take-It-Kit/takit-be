/* 
 * Copyright (c) TAKIT 
 */
package com.takit.domain.notice.entity;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

class NoticeTest {
  private final LocalDateTime now = LocalDateTime.of(2027, 1, 1, 12, 0);

  @Test
  void newDraftCanBePublishedAndPinnedIndependently() {
    assertTrue(Notice.builder().build().isDraft());
    Notice notice = Notice.builder().isDraft(false).build();
    notice.pin(now);
    assertTrue(notice.isPinned());
    assertEquals(now, notice.getPinnedAt());
    notice.unpin();
    assertFalse(notice.isPinned());
    assertNull(notice.getPinnedAt());
    assertFalse(notice.isDraft());
  }

  @Test
  void viewingDoesNotConfirmRequiredReading() {
    Notice notice = Notice.builder().build();
    NoticeRead view = NoticeRead.builder().notice(notice).build();
    NoticeRequiredReader reader = NoticeRequiredReader.builder().notice(notice).build();
    view.markRead(now);
    assertNull(reader.getReadAt());
    reader.markRead(now.plusMinutes(1));
    view.markRead(now.plusHours(1));
    reader.markRead(now.plusHours(1));
    assertEquals(now, view.getReadAt());
    assertEquals(now.plusMinutes(1), reader.getReadAt());
  }
}
