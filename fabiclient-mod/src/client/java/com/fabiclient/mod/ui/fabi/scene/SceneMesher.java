package com.fabiclient.mod.ui.fabi.scene;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

final class SceneMesher {
	private static final int START_BYTES = 0x100000;
	private static final int GLOW_PER_LEVEL = 9;

	private SceneMesher() {
	}

	static Meshes build(BlockScene scene, BlockState[] states) {
		int[] emission = new int[states.length];
		boolean[] opaque = new boolean[states.length];
		for (int i = 0; i < states.length; ++i) {
			emission[i] = states[i].getLightEmission();
			opaque[i] = states[i].canOcclude();
		}
		SceneLight light = SceneLight.compute(scene, emission, opaque);
		SceneLevel level = new SceneLevel(scene, states);
		level.light(light);
		ByteBufferBuilder solidBytes = new ByteBufferBuilder(START_BYTES);
		ByteBufferBuilder clearBytes = new ByteBufferBuilder(START_BYTES);
		try {
			LitConsumer solid = new LitConsumer(new BufferBuilder(solidBytes, VertexFormat.Mode.QUADS, DefaultVertexFormat.BLOCK), light);
			LitConsumer clear = new LitConsumer(new BufferBuilder(clearBytes, VertexFormat.Mode.QUADS, DefaultVertexFormat.BLOCK), light);
			tessellate(scene, states, level, solid, clear);
			Meshes meshes = new Meshes(solidBytes, clearBytes);
			meshes.solid = solid.written() > 0 ? solid.build() : null;
			meshes.clear = clear.written() > 0 ? clear.build() : null;
			return meshes;
		} catch (RuntimeException broken) {
			solidBytes.close();
			clearBytes.close();
			throw broken;
		}
	}

	private static void tessellate(BlockScene scene, BlockState[] states, SceneLevel level, LitConsumer solid, LitConsumer clear) {
		BlockRenderDispatcher dispatcher = Minecraft.getInstance().getBlockRenderer();
		ModelBlockRenderer models = dispatcher.getModelRenderer();
		PoseStack pose = new PoseStack();
		RandomSource random = RandomSource.create();
		List<BlockModelPart> parts = new ArrayList<>();
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int y = 0; y < scene.height; ++y) {
			for (int z = 0; z < scene.depth; ++z) {
				for (int x = 0; x < scene.width; ++x) {
					LitConsumer out;
					BlockState state;
					int id = scene.cell(x, y, z);
					if (id == 0 || (state = states[id]).isAir() || buried(scene, states, x, y, z)) continue;
					pos.set(x, y, z);
					int glow = state.getLightEmission() * GLOW_PER_LEVEL;
					FluidState fluid = state.getFluidState();
					int sway = scene.swayKey(id, x, y, z);
					if (!fluid.isEmpty() && (state.getBlock() instanceof LiquidBlock || scene.wet(id))) {
						out = translucent(ItemBlockRenderTypes.getRenderLayer(fluid)) ? clear : solid;
						out.begin(x & 0xFFFFFFF0, y & 0xFFFFFFF0, z & 0xFFFFFFF0, glow, 0);
						dispatcher.renderLiquid(pos, level, out, state, fluid);
						out.finish();
					}
					if (state.getRenderShape() != RenderShape.MODEL) continue;
					parts.clear();
					random.setSeed(state.getSeed(pos));
					dispatcher.getBlockModel(state).collectParts(random, parts);
					if (parts.isEmpty()) continue;
					out = translucent(ItemBlockRenderTypes.getChunkRenderType(state)) ? clear : solid;
					out.begin(0.0f, 0.0f, 0.0f, glow, sway);
					pose.pushPose();
					pose.translate((float) x, (float) y, (float) z);
					if (state.getLightEmission() == 0 && parts.get(0).useAmbientOcclusion()) {
						models.tesselateWithAO(level, parts, state, pos, pose, out, true, OverlayTexture.NO_OVERLAY);
					} else {
						models.tesselateWithoutAO(level, parts, state, pos, pose, out, true, OverlayTexture.NO_OVERLAY);
					}
					pose.popPose();
					out.finish();
				}
			}
		}
	}

	private static boolean buried(BlockScene scene, BlockState[] states, int x, int y, int z) {
		if (!states[scene.cell(x, y, z)].isSolidRender()) {
			return false;
		}
		for (Direction side : Direction.values()) {
			int nx = x + side.getStepX();
			int ny = y + side.getStepY();
			int nz = z + side.getStepZ();
			if (!scene.inside(nx, ny, nz) || states[scene.cell(nx, ny, nz)].isSolidRender()) continue;
			return false;
		}
		return true;
	}

	private static boolean translucent(ChunkSectionLayer layer) {
		return layer == ChunkSectionLayer.TRANSLUCENT || layer == ChunkSectionLayer.TRIPWIRE;
	}

	static final class Meshes implements AutoCloseable {
		private final ByteBufferBuilder solidBytes;
		private final ByteBufferBuilder clearBytes;
		MeshData solid;
		MeshData clear;

		Meshes(ByteBufferBuilder solidBytes, ByteBufferBuilder clearBytes) {
			this.solidBytes = solidBytes;
			this.clearBytes = clearBytes;
		}

		@Override
		public void close() {
			if (this.solid != null) {
				this.solid.close();
			}
			if (this.clear != null) {
				this.clear.close();
			}
			this.solidBytes.close();
			this.clearBytes.close();
		}
	}
}
