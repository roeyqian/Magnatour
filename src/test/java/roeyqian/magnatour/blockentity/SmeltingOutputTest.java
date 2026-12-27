/*
 * SPDX-License-Identifier: GPL-3.0-only
 * Copyright (C) 2026 Roey Qian
 *
 * This file is part of Magnatour.
 * Full license text available in the LICENSE file in the project root.
 */
package roeyqian.magnatour.blockentity;

// Minecraft
import net.minecraft.SharedConstants;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;

// Other
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SmeltingOutputTest {

  @BeforeAll
  static void bootstrap() {
    SharedConstants.tryDetectVersion();
    Bootstrap.bootStrap();
    BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(VanillaRegistries.createWorldLookup())
        .forEach(components -> components.apply());
  }

  @Test
  void differentComponentsPreventStacking() {
    var items = inventory(1);
    var result = new ItemStack(Items.IRON_INGOT, 3);
    result.set(DataComponents.CUSTOM_NAME, Component.literal("Custom"));
    assertFalse(SmeltingOutput.trySmelt(items, result, 64));
    assertEquals(2, items.getFirst().getCount());
    assertEquals(1, items.get(2).getCount());
  }

  @Test
  void emptySlotRespectsContainerAndItemLimits() {
    var items = inventory(0);
    assertFalse(SmeltingOutput.trySmelt(items, new ItemStack(Items.IRON_INGOT, 3), 2));
    assertFalse(SmeltingOutput.trySmelt(items, new ItemStack(Items.IRON_SWORD, 2), 64));
    assertTrue(items.get(2).isEmpty());
    assertEquals(2, items.getFirst().getCount());
  }

  @Test
  void exactFitStopsBeforeNextBatch() {
    var items = inventory(61);
    var result = new ItemStack(Items.IRON_INGOT, 3);
    assertTrue(SmeltingOutput.trySmelt(items, result, 64));
    assertFalse(SmeltingOutput.trySmelt(items, result, 64));
    assertEquals(1, items.getFirst().getCount());
    assertEquals(64, items.get(2).getCount());
  }

  @Test
  void insufficientSpacePreservesBothStacks() {
    var items = inventory(63);
    var result = new ItemStack(Items.IRON_INGOT, 3);
    assertFalse(SmeltingOutput.canSmelt(items, result, 64));
    assertFalse(SmeltingOutput.trySmelt(items, result, 64));
    assertEquals(2, items.getFirst().getCount());
    assertEquals(63, items.get(2).getCount());
  }

  @Test
  void singleResultFillsLastSpace() {
    var items = inventory(63);
    assertTrue(SmeltingOutput.trySmelt(items, new ItemStack(Items.IRON_INGOT), 64));
    assertEquals(1, items.getFirst().getCount());
    assertEquals(64, items.get(2).getCount());
  }

  @Test
  void twoBatchesProduceSixIngots() {
    var items = inventory(0);
    var result = new ItemStack(Items.IRON_INGOT, 3);
    assertTrue(SmeltingOutput.trySmelt(items, result, 64));
    assertEquals(3, items.get(2).getCount());
    assertTrue(items.get(2).is(Items.IRON_INGOT));
    assertEquals(1, items.getFirst().getCount());
    assertTrue(SmeltingOutput.trySmelt(items, result, 64));
    assertEquals(6, items.get(2).getCount());
    assertTrue(items.getFirst().isEmpty());
    assertEquals(3, result.getCount());
  }

  private static NonNullList<ItemStack> inventory(
      int outputCount
  ) {
    var items = NonNullList.withSize(3, ItemStack.EMPTY);
    items.set(0, new ItemStack(Items.RAW_IRON, 2));
    if (outputCount > 0) items.set(2, new ItemStack(Items.IRON_INGOT, outputCount));
    return items;
  }

}
