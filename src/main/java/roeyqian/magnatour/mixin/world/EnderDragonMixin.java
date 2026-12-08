/*
 * SPDX-License-Identifier: GPL-3.0-only
 * Copyright (C) 2026 Roey Qian
 *
 * This file is part of Magnatour.
 * Full license text available in the LICENSE file in the project root.
 */
package roeyqian.magnatour.mixin.world;

// Minecraft
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.player.Player;

// SpongePowered Mixin
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Magnatour
import roeyqian.magnatour.mixinhelper.base.DragonRewardAccess;
import roeyqian.magnatour.registry.stuff.MagnaItems;

@Mixin(value = EnderDragon.class, priority = 3600000)
public abstract class EnderDragonMixin implements DragonRewardAccess {

  @Unique
  private Boolean magnatour$universeReward;

  @Override
  public boolean magnatour$hasUniverseReward() {
    EnderDragon dragon = (EnderDragon) (Object) this;
    if (!(dragon.level() instanceof ServerLevel)) return false;

    // Capture once: repeated death callbacks must not replace the original reward.
    if (this.magnatour$universeReward == null) {
      this.magnatour$universeReward = this.magnatour$qualifiesForUniverseReward();
    }
    return this.magnatour$universeReward;
  }

  @Unique
  private boolean magnatour$qualifiesForUniverseReward() {
    Player player = ((EnderDragon) (Object) this).getLastHurtByPlayer();
    return player != null
        && player.getInventory().contains(stack -> stack.is(MagnaItems.UNIVERSE_GEMRED))
        && player.getInventory().contains(stack -> stack.is(MagnaItems.UNIVERSE_GEMBLUE))
        && player.getInventory().contains(stack -> stack.is(MagnaItems.UNIVERSE_GEMYELLOW))
        && player.getInventory().contains(stack -> stack.is(MagnaItems.UNIVERSE_GEMGREEN))
        && player.getInventory().contains(stack -> stack.is(MagnaItems.UNIVERSE_GEMBLACK))
        && player.getInventory().contains(stack -> stack.is(MagnaItems.UNIVERSE_GEMWHITE));
  }

  /* Ender Dragon: Preserve the qualified killer through the death animation. */
  @Inject(method = "handleKillingBlow", at = @At("HEAD"))
  private void inHandleKillingBlow(
      CallbackInfo ci
  ) {
    this.magnatour$hasUniverseReward();
  }

  /* Ender Dragon: Handle direct kills, which skip the normal death animation. */
  @Inject(method = "kill", at = @At("HEAD"))
  private void inKill(
      ServerLevel world,
      CallbackInfo ci
  ) {
    this.magnatour$hasUniverseReward();
  }

}
