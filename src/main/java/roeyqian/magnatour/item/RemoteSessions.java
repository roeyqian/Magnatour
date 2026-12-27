/*
 * SPDX-License-Identifier: GPL-3.0-only
 * Copyright (C) 2026 Roey Qian
 *
 * This file is part of Magnatour.
 * Full license text available in the LICENSE file in the project root.
 */
package roeyqian.magnatour.item;

// Java Standard
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Predicate;

/** Server-thread only. Minecraft coalesces equal tickets, so only the last viewer releases one. */
final class RemoteSessions<P, T, M> {

  private final Consumer<T> acquire;
  private final Consumer<T> release;

  private final Map<P, M> menus = new IdentityHashMap<>();

  private final Map<P, T> targets = new IdentityHashMap<>();

  private final Map<T, Integer> viewers = new HashMap<>();

  RemoteSessions(
      Consumer<T> acquire, Consumer<T> release
  ) {
    this.acquire = acquire;
    this.release = release;
  }

  void end(
      P player
  ) {
    menus.remove(player);
    T target = targets.remove(player);
    if (target != null && viewers.merge(target, -1, Integer::sum) == 0) {
      viewers.remove(target);
      release.accept(target);
    }
  }

  boolean active(
      P player
  ) {
    return targets.containsKey(player);
  }

  void begin(
      P player,
      T target
  ) {
    // Opening a replacement menu calls removed() on the old one synchronously.
    menus.remove(player);
    if (target.equals(targets.get(player))) return;
    end(player);
    if (!viewers.containsKey(target)) acquire.accept(target);
    viewers.merge(target, 1, Integer::sum);
    targets.put(player, target);
  }

  void closed(
      P player,
      M menu
  ) {
    if (menus.get(player) == menu) end(player);
  }

  void endMatching(
      Predicate<T> matches
  ) {
    targets.keySet().stream().filter(player -> matches.test(targets.get(player))).toList().forEach(this::end);
  }

  void opened(
      P player,
      M menu
  ) {
    if (active(player)) menus.put(player, menu);
  }

}
