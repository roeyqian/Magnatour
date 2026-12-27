/*
 * SPDX-License-Identifier: GPL-3.0-only
 * Copyright (C) 2026 Roey Qian
 *
 * This file is part of Magnatour.
 * Full license text available in the LICENSE file in the project root.
 */
package roeyqian.magnatour.mixinhelper.universe;

// Mojang
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

// Minecraft
import net.minecraft.world.entity.player.Abilities;

// JSpecify
import org.jspecify.annotations.Nullable;

/** Saved alongside vanilla abilities so a reload cannot turn armor bonuses into the baseline. */
record VoidFlightState(
    float previousSpeed, float appliedSpeed,
    boolean grantedFlight
) {

  static final Codec<VoidFlightState> CODEC = RecordCodecBuilder.create(instance -> instance.group(
      Codec.FLOAT.fieldOf("previous_speed").forGetter(VoidFlightState::previousSpeed),
      Codec.FLOAT.fieldOf("applied_speed").forGetter(VoidFlightState::appliedSpeed),
      Codec.BOOL.fieldOf("granted_flight").forGetter(VoidFlightState::grantedFlight)
  ).apply(instance, VoidFlightState::new));

  static VoidFlightState apply(
      @Nullable VoidFlightState state,
      Abilities abilities,
      boolean modeAllowsFlight,
      float speed
  ) {
    float current = abilities.getFlyingSpeed();
    // Remember another provider's latest speed, even if it changed while equipped.
    float previous = state != null && current == state.appliedSpeed ? state.previousSpeed : current;
    boolean granted = !modeAllowsFlight && (!abilities.mayfly || (state != null && state.grantedFlight));
    abilities.mayfly = true;
    if (current != speed) abilities.setFlyingSpeed(speed);
    if (state != null && state.previousSpeed == previous && state.appliedSpeed == speed
        && state.grantedFlight == granted) return state;
    return new VoidFlightState(previous, speed, granted);
  }

  void restore(
      Abilities abilities,
      boolean modeAllowsFlight
  ) {
    if (abilities.getFlyingSpeed() == appliedSpeed) abilities.setFlyingSpeed(previousSpeed);
    if (grantedFlight && !modeAllowsFlight) {
      abilities.mayfly = false;
      abilities.flying = false;
    }
  }

}
