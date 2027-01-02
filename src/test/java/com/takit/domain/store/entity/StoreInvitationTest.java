/* 
 * Copyright (c) TAKIT 
 */
package com.takit.domain.store.entity;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

class StoreInvitationTest {
  @Test
  void expiresAtExactDeadline() {
    LocalDateTime deadline = LocalDateTime.of(2027, 1, 1, 12, 0);
    StoreInvitation invitation = StoreInvitation.builder().expireAt(deadline).build();
    assertFalse(invitation.isExpired(deadline.minusSeconds(1)));
    assertTrue(invitation.isExpired(deadline));
    assertTrue(invitation.isExpired(deadline.plusSeconds(1)));
  }
}
