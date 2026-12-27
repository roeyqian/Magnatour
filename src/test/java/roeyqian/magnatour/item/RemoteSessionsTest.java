/*
 * SPDX-License-Identifier: GPL-3.0-only
 * Copyright (C) 2026 Roey Qian
 *
 * This file is part of Magnatour.
 * Full license text available in the LICENSE file in the project root.
 */
package roeyqian.magnatour.item;

// Minecraft
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.TicketStorage;

// Magnatour
import static roeyqian.magnatour.item.RemoteAccessManager.TICKET;

// Other
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RemoteSessionsTest {

  private final Object menu = new Object();
  private final Object player = new Object();

  private final ChunkPos first = new ChunkPos(1, 2);

  private final TicketStorage storage = new TicketStorage();

  private final RemoteSessions<Object, ChunkPos, Object> sessions = new RemoteSessions<>(
      chunk -> storage.addTicketWithRadius(TICKET, chunk, 2),
      chunk -> storage.removeTicketWithRadius(TICKET, chunk, 2));

  @BeforeAll
  static void bootstrap() {
    SharedConstants.tryDetectVersion();
    Bootstrap.bootStrap();
  }

  @Test
  void preexistingForcedChunkSurvivesClose() {
    storage.updateChunkForced(first, true);
    sessions.begin(player, first);
    sessions.opened(player, menu);
    assertFalse(TICKET.persist());
    assertFalse(TICKET.hasTimeout());
    assertEquals(2, storage.getTickets(first.pack()).size());
    sessions.closed(player, menu);
    assertTrue(storage.getForceLoadedChunks().contains(first.pack()));
    assertEquals(1, storage.getTickets(first.pack()).size());
  }

  @Test
  void sharedTicketSurvivesSwitchAndLateClose() {
    Object other = new Object();
    Object replacement = new Object();
    ChunkPos next = new ChunkPos(3, 4);
    sessions.begin(player, first);
    sessions.opened(player, menu);
    sessions.begin(other, new ChunkPos(1, 2));
    sessions.begin(player, next);
    sessions.closed(player, menu);
    sessions.opened(player, replacement);
    sessions.closed(player, menu);
    assertTrue(sessions.active(player));
    assertEquals(1, storage.getTickets(first.pack()).size());
    sessions.end(other);
    assertTrue(storage.getTickets(first.pack()).isEmpty());
    assertTrue(storage.hasTickets());
    sessions.closed(player, replacement);
    assertFalse(storage.hasTickets());
  }

  @Test
  void unloadAndReentryDoNotRetainSessions() {
    sessions.begin(player, first);
    sessions.opened(player, menu);
    sessions.begin(player, first);
    sessions.endMatching(first::equals);
    assertFalse(sessions.active(player));
    assertFalse(storage.hasTickets());
    Object rejoined = new Object();
    sessions.begin(rejoined, first);
    sessions.end(player);
    assertTrue(sessions.active(rejoined));
    sessions.end(rejoined);
    assertFalse(storage.hasTickets());
  }

}
