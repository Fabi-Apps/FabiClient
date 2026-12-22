package com.fabiclient.mod.ui.fabi.scene;

import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;

final class SceneLevel implements BlockAndTintGetter {
	private static final int WATER = 4159204;
	private static final int GRASS = 7979098;
	private static final int FOLIAGE = 5877296;
	private static final int DRY_FOLIAGE = 10518860;
	private static final BlockState OUTSIDE = Blocks.STONE.defaultBlockState();
	private static final int HEADROOM = 16;
	private final BlockScene scene;
	private final BlockState[] states;
	private SceneLight light;

	SceneLevel(BlockScene scene, BlockState[] states) {
		this.scene = scene;
		this.states = states;
	}

	void light(SceneLight computed) {
		this.light = computed;
	}

	@Override
	public BlockState getBlockState(BlockPos pos) {
		if (!this.scene.inside(pos.getX(), pos.getY(), pos.getZ())) {
			return OUTSIDE;
		}
		return this.states[this.scene.cell(pos.getX(), pos.getY(), pos.getZ())];
	}

	@Override
	public FluidState getFluidState(BlockPos pos) {
		return this.getBlockState(pos).getFluidState();
	}

	@Override
	public BlockEntity getBlockEntity(BlockPos pos) {
		return null;
	}

	@Override
	public float getShade(Direction direction, boolean shade) {
		if (!shade) {
			return 1.0f;
		}
		return switch (direction) {
			case DOWN -> 0.5f;
			case UP -> 1.0f;
			case NORTH, SOUTH -> 0.8f;
			default -> 0.6f;
		};
	}

	@Override
	public LevelLightEngine getLightEngine() {
		return LevelLightEngine.EMPTY;
	}

	@Override
	public int getBlockTint(BlockPos pos, ColorResolver resolver) {
		if (resolver == BiomeColors.WATER_COLOR_RESOLVER) {
			return this.scene.tint(BlockScene.WATER_TINT, pos.getX(), pos.getZ(), WATER);
		}
		if (resolver == BiomeColors.GRASS_COLOR_RESOLVER) {
			return this.scene.tint(BlockScene.GRASS_TINT, pos.getX(), pos.getZ(), GRASS);
		}
		if (resolver == BiomeColors.FOLIAGE_COLOR_RESOLVER) {
			return this.scene.tint(BlockScene.FOLIAGE_TINT, pos.getX(), pos.getZ(), FOLIAGE);
		}
		if (resolver == BiomeColors.DRY_FOLIAGE_COLOR_RESOLVER) {
			return this.scene.tint(BlockScene.DRY_FOLIAGE_TINT, pos.getX(), pos.getZ(), DRY_FOLIAGE);
		}
		return 0xFFFFFF;
	}

	@Override
	public int getBrightness(LightLayer layer, BlockPos pos) {
		if (this.light == null) {
			return 0;
		}
		return layer == LightLayer.SKY
				? this.light.skyLevel(pos.getX(), pos.getY(), pos.getZ())
				: this.light.blockLevel(pos.getX(), pos.getY(), pos.getZ());
	}

	@Override
	public int getRawBrightness(BlockPos pos, int darkening) {
		return Math.max(this.getBrightness(LightLayer.SKY, pos) - darkening, this.getBrightness(LightLayer.BLOCK, pos));
	}

	@Override
	public int getHeight() {
		return this.scene.height + HEADROOM;
	}

	@Override
	public int getMinY() {
		return 0;
	}
}
