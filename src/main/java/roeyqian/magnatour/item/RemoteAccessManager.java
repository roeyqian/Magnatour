/*
 * SPDX-License-Identifier: GPL-3.0-only
 * Copyright (C) 2026 Roey Qian
 *
 * This file is part of Magnatour.
 * Full license text available in the LICENSE file in the project root.
 */
package roeyqian.magnatour.item;

// Fabric
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLevelEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;

// Minecraft
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.ChunkPos;

public final class RemoteAccessManager {

  static final TicketType TICKET = new TicketType(TicketType.NO_TIMEOUT,
      TicketType.FLAG_LOADING | TicketType.FLAG_SIMULATION | TicketType.FLAG_KEEP_DIMENSION_ACTIVE);

  private static final RemoteSessions<ServerPlayer, Target, AbstractContainerMenu> SESSIONS =
      new RemoteSessions<>(target -> target.world.getChunkSource().addTicketWithRadius(TICKET, target.chunk, 2),
          target -> target.world.getChunkSource().removeTicketWithRadius(TICKET, target.chunk, 2));

  private RemoteAccessManager() {}

  public static void endRemoteAccess(
      ServerPlayer player
  ) {
    SESSIONS.closed(player, player.containerMenu);
  }

  public static void finishOpenRemote(
      ServerPlayer player,
      AbstractContainerMenu previous,
      boolean success
  ) {
    if (!success || player.containerMenu == previous || player.containerMenu == player.inventoryMenu) {
      SESSIONS.end(player);
    } else {
      SESSIONS.opened(player, player.containerMenu);
    }
  }

  public static boolean isRemoteAccessing(
      Player player
  ) {
    return player instanceof ServerPlayer serverPlayer && SESSIONS.active(serverPlayer);
  }

  public static void register() {
    Registry.register(BuiltInRegistries.TICKET_TYPE, "magnatour:remote_access_ticket", TICKET);
    ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> SESSIONS.end(handler.player));
    ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> SESSIONS.end(oldPlayer));
    ServerLevelEvents.UNLOAD.register((server, level) -> SESSIONS.endMatching(target -> target.world == level));
  }

  public static void startRemoteAccess(
      ServerPlayer player,
      ServerLevel world,
      BlockPos pos
  ) {
    ChunkPos chunk = ChunkPos.containing(pos);
    SESSIONS.begin(player, new Target(world, chunk));
    world.getChunkSource().getChunk(chunk.x(), chunk.z(), true);
  }

  private record Target(
      ServerLevel world,
      ChunkPos chunk
  ) {}

}
