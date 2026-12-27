/*
 * SPDX-License-Identifier: GPL-3.0-only
 * Copyright (C) 2026 Roey Qian
 *
 * This file is part of Magnatour.
 * Full license text available in the LICENSE file in the project root.
 */
package roeyqian.magnatour.mixinhelper.universe;

// Minecraft
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.level.GameType;

// Other
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class VoidFlightStateTest {

  private final Abilities abilities = new Abilities();

  @Test
  void preservesExternalFlightAndLatestSpeed() {
    abilities.mayfly = abilities.flying = true;
    abilities.setFlyingSpeed(0.17F);
    var state = VoidFlightState.apply(null, abilities, false, 0.08F);
    state.restore(abilities, false);
    assertEquals(0.17F, abilities.getFlyingSpeed());
    state = VoidFlightState.apply(null, abilities, false, 0.08F);
    abilities.setFlyingSpeed(0.31F);
    VoidFlightState.apply(state, abilities, false, 0.2F).restore(abilities, false);
    assertEquals(0.31F, abilities.getFlyingSpeed());
    assertTrue(abilities.mayfly);
    assertTrue(abilities.flying);
  }

  @Test
  void respectsModeChanges() {
    var state = VoidFlightState.apply(null, abilities, false, 0.08F);
    GameType.SPECTATOR.updatePlayerAbilities(abilities);
    state.restore(abilities, true);
    assertTrue(abilities.mayfly);
    assertTrue(abilities.flying);
    GameType.CREATIVE.updatePlayerAbilities(abilities);
    state = VoidFlightState.apply(null, abilities, true, 0.08F);
    GameType.SURVIVAL.updatePlayerAbilities(abilities);
    state = VoidFlightState.apply(state, abilities, false, 0.08F);
    assertTrue(abilities.mayfly);
    state.restore(abilities, false);
    assertFalse(abilities.mayfly);
  }

  @Test
  void sprintAndReloadPreserveBaseline() {
    float original = abilities.getFlyingSpeed();
    var state = VoidFlightState.apply(null, abilities, false, 0.08F);
    assertTrue(abilities.mayfly);
    abilities.flying = true;
    state = VoidFlightState.apply(state, abilities, false, 0.24F);
    assertEquals(0.24F, abilities.getFlyingSpeed());
    var saved = VoidFlightState.CODEC.encodeStart(NbtOps.INSTANCE, state).getOrThrow();
    var loaded = new Abilities();
    loaded.apply(abilities.pack());
    state = VoidFlightState.CODEC.parse(NbtOps.INSTANCE, saved).getOrThrow();
    VoidFlightState.apply(state, loaded, false, 0.08F).restore(loaded, false);
    assertFalse(loaded.mayfly);
    assertFalse(loaded.flying);
    assertEquals(original, loaded.getFlyingSpeed());
  }

}
