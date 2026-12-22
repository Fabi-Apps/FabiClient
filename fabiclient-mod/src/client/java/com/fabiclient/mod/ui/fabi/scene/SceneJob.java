package com.fabiclient.mod.ui.fabi.scene;

import com.fabiclient.mod.FabiClientMod;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

final class SceneJob {
	final BlockScene scene;
	final Object key;
	private volatile boolean done;
	private volatile Throwable error;
	private volatile SceneMesher.Meshes meshes;

	private SceneJob(BlockScene scene, Object key) {
		this.scene = scene;
		this.key = key;
	}

	static Object modelKey() {
		return Minecraft.getInstance().getBlockRenderer().getBlockModel(Blocks.STONE.defaultBlockState());
	}

	static SceneJob start(BlockScene scene, Object key) {
		SceneJob job = new SceneJob(scene, key);
		Thread thread = new Thread(job::run, "FabiClient menu scene mesher");
		thread.setDaemon(true);
		thread.setPriority(Math.max(Thread.MIN_PRIORITY, 3));
		thread.start();
		return job;
	}

	boolean done() {
		return this.done;
	}

	Throwable error() {
		return this.error;
	}

	SceneMesher.Meshes meshes() {
		return this.meshes;
	}

	private void run() {
		try {
			this.meshes = SceneMesher.build(this.scene, resolve(this.scene));
		} catch (Throwable broken) {
			this.error = broken;
		} finally {
			this.done = true;
		}
	}

	static BlockState[] resolve(BlockScene scene) {
		BlockState[] states = new BlockState[scene.paletteSize()];
		List<String> missing = new ArrayList<>();
		for (int i = 0; i < states.length; ++i) {
			String state = scene.state(i);
			try {
				states[i] = BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK, state, false).blockState();
			} catch (CommandSyntaxException unknown) {
				states[i] = Blocks.AIR.defaultBlockState();
				missing.add(state);
			}
		}
		if (!missing.isEmpty()) {
			FabiClientMod.LOGGER.warn("La escena 3D del menú omitió bloques desconocidos en esta versión: {}", missing);
		}
		return states;
	}
}
