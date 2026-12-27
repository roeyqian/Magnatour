/*
 * SPDX-License-Identifier: GPL-3.0-only
 * Copyright (C) 2026 Roey Qian
 *
 * This file is part of Magnatour.
 * Full license text available in the LICENSE file in the project root.
 */
package roeyqian.magnatour.blockentity;

// Minecraft
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;

public final class SmeltingOutput {

  private static final int OUTPUT_SLOT = 2;

  private SmeltingOutput() {}

  public static boolean canSmelt(
      NonNullList<ItemStack> items,
      ItemStack result,
      int maxCount
  ) {
    if (items.getFirst().isEmpty() || result.isEmpty()) return false;

    ItemStack output = items.get(OUTPUT_SLOT);
    if (!output.isEmpty() && !ItemStack.isSameItemSameComponents(output, result)) return false;

    int limit = Math.min(maxCount, result.getMaxStackSize());
    return result.getCount() <= limit - output.getCount();
  }

  public static boolean trySmelt(
      NonNullList<ItemStack> items,
      ItemStack result,
      int maxCount
  ) {
    if (!canSmelt(items, result, maxCount)) return false;

    ItemStack output = items.get(OUTPUT_SLOT);
    if (output.isEmpty()) {
      items.set(OUTPUT_SLOT, result.copy());
    } else {
      output.grow(result.getCount());
    }
    items.getFirst().shrink(1);
    return true;
  }

}
