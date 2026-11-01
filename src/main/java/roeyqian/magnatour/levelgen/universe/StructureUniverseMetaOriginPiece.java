/*
 * SPDX-License-Identifier: GPL-3.0-only
 * Copyright (C) 2026 Roey Qian
 *
 * This file is part of Magnatour.
 * Full license text available in the LICENSE file in the project root.
 */
package roeyqian.magnatour.levelgen.universe;

// Minecraft
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;

// JSpecify
import org.jspecify.annotations.NonNull;

// Magnatour
import roeyqian.magnatour.registry.stuff.MagnaBlocks;

public final class StructureUniverseMetaOriginPiece extends StructurePiece {

  private static final int BASE_Y = 30;
  private static final int MAX_XZ = 11;
  private static final int MIN_XZ = -11;
  private static final int TOP_Y = 32;

  public StructureUniverseMetaOriginPiece(
      StructurePieceType type
  ) {
    super(type, 0, new BoundingBox(
        MIN_XZ, BASE_Y, MIN_XZ, MAX_XZ, TOP_Y, MAX_XZ
    ));
  }

  public StructureUniverseMetaOriginPiece(
      StructurePieceType type,
      CompoundTag tag
  ) {
    super(type, tag);
  }

  @Override
  public void postProcess(
      @NonNull WorldGenLevel level,
      @NonNull StructureManager structureManager,
      @NonNull ChunkGenerator generator,
      @NonNull RandomSource random,
      @NonNull BoundingBox box,
      @NonNull ChunkPos chunkPos,
      @NonNull BlockPos pivot
  ) {
    // Generate only this chunk's intersection so neighboring chunks can finish independently.
    int minX = Math.max(this.boundingBox.minX(), box.minX());
    int minY = Math.max(this.boundingBox.minY(), box.minY());
    int minZ = Math.max(this.boundingBox.minZ(), box.minZ());
    int maxX = Math.min(this.boundingBox.maxX(), box.maxX());
    int maxY = Math.min(this.boundingBox.maxY(), box.maxY());
    int maxZ = Math.min(this.boundingBox.maxZ(), box.maxZ());
    BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

    for (int x = minX; x <= maxX; x++) {
      for (int y = minY; y <= maxY; y++) {
        for (int z = minZ; z <= maxZ; z++) {
          level.setBlock(pos.set(x, y, z), getBlockState(x, y, z), 2);
        }
      }
    }
  }

  @Override
  protected void addAdditionalSaveData(
      @NonNull StructurePieceSerializationContext context,
      @NonNull CompoundTag tag
  ) {
    // The superclass persists the bounding box; the platform has no additional mutable state.
  }

  private static BlockState getBlockState(
      int x, int y, int z
  ) {
    int absX = Math.abs(x);
    int absZ = Math.abs(z);
    int radius = Math.max(absX, absZ);

    // Layout and block states sampled from saves/DevTest-26_3, magnatour:universe_meta.
    if (radius > MAX_XZ) return Blocks.AIR.defaultBlockState();

    if (y == BASE_Y) {
      if (radius == MAX_XZ) {
        // Preserve the three horizontal logs on the west edge of the saved platform.
        return MagnaBlocks.UNIVERSE_WOOD.defaultBlockState().setValue(
            BlockStateProperties.AXIS,
            x == MIN_XZ && absZ <= 1 ? Direction.Axis.X : Direction.Axis.Y
        );
      }
      return MagnaBlocks.UNIVERSE_DARK_AIR.defaultBlockState();
    }

    if (y == BASE_Y + 1 && radius <= 7) {
      if (radius <= 4) return MagnaBlocks.UNIVERSE_DARK_BLOCK.defaultBlockState();
      if (radius == 6 && Math.min(absX, absZ) >= 2) {
        return MagnaBlocks.UNIVERSE_LEAVES.defaultBlockState()
            .setValue(BlockStateProperties.PERSISTENT, true);
      }
      return MagnaBlocks.UNIVERSE_LIGHT_BLOCK.defaultBlockState();
    }

    if (y == TOP_Y) {
      if (radius <= 1) return MagnaBlocks.UNIVERSE_META_PORTAL.defaultBlockState();
      if (radius == 2) {
        if (absX == 2 && absZ == 2) {
          return MagnaBlocks.UNIVERSE_LIBRARY.defaultBlockState().setValue(
              BlockStateProperties.HORIZONTAL_FACING,
              z < 0 ? Direction.NORTH : Direction.SOUTH
          );
        }
        return MagnaBlocks.UNIVERSE_BLOCK.defaultBlockState()
            .setValue(BlockStateProperties.LIT, true);
      }
      if (x == -6 && z == 0) return MagnaBlocks.UNIVERSE_POOL.defaultBlockState();
      if (x == 6 && z == 0) return MagnaBlocks.UNIVERSE_PRIMARY_BLOCK.defaultBlockState();
      if (x == 0 && z == -6) {
        return MagnaBlocks.UNIVERSE_FORGE.defaultBlockState()
            .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH);
      }
      if (x == 0 && z == 6) return MagnaBlocks.UNIVERSE_DOT.defaultBlockState();
    }

    return Blocks.AIR.defaultBlockState();
  }

}
