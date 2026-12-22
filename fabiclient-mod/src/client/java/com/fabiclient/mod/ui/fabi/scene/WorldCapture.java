package com.fabiclient.mod.ui.fabi.scene;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public final class WorldCapture implements WorldMemory.Probe {
	private WorldCapture() {
	}

	public static void install() {
		WorldMemory.install(new WorldCapture());
	}

	@Override
	public WorldMemory.Spot spot() {
		Minecraft client = Minecraft.getInstance();
		ClientLevel level = client.level;
		LocalPlayer player = client.player;
		if (level == null || player == null) {
			return null;
		}
		String key;
		IntegratedServer local = client.getSingleplayerServer();
		if (local != null) {
			key = WorldMemory.worldKey(local.getWorldData().getLevelName());
		} else {
			ServerData server = client.getCurrentServer();
			if (server == null || server.ip == null) {
				return null;
			}
			key = WorldMemory.serverKey(server.ip);
		}
		int dimension = level.dimension() == Level.NETHER ? 1 : (level.dimension() == Level.END ? 2 : 0);
		return new WorldMemory.Spot(
				key,
				local == null,
				player.getX(),
				player.getY(),
				player.getZ(),
				player.getViewYRot(1.0f),
				dimension,
				level.getDayTime(),
				new Sight(level));
	}

	private static final class Sight implements WorldMemory.Sight {
		private final ClientLevel level;
		private final BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
		private final BlockPos.MutableBlockPos tinted = new BlockPos.MutableBlockPos();

		Sight(ClientLevel level) {
			this.level = level;
		}

		@Override
		public Object block(int x, int y, int z) {
			return this.level.getBlockState(this.at.set(x, y, z));
		}

		@Override
		public boolean air(Object state) {
			return ((BlockState) state).isAir();
		}

		@Override
		public String name(Object state) {
			return BlockStateParser.serialize((BlockState) state);
		}

		@Override
		public int tint(int kind, int x, int y, int z) {
			return switch (kind) {
				case BlockScene.GRASS_TINT -> BiomeColors.getAverageGrassColor(this.level, this.tinted.set(x, y, z));
				case BlockScene.FOLIAGE_TINT -> BiomeColors.getAverageFoliageColor(this.level, this.tinted.set(x, y, z));
				case BlockScene.WATER_TINT -> BiomeColors.getAverageWaterColor(this.level, this.tinted.set(x, y, z));
				case BlockScene.DRY_FOLIAGE_TINT -> BiomeColors.getAverageDryFoliageColor(this.level, this.tinted.set(x, y, z));
				default -> -1;
			};
		}

		@Override
		public boolean opaque(Object state) {
			return ((BlockState) state).canOcclude();
		}

		@Override
		public boolean fluid(Object state) {
			return !((BlockState) state).getFluidState().isEmpty();
		}

		@Override
		public int emission(Object state) {
			return ((BlockState) state).getLightEmission();
		}
	}
}
