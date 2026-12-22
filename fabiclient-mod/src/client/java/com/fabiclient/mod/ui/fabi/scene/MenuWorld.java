package com.fabiclient.mod.ui.fabi.scene;

import com.fabiclient.mod.FabiClientMod;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.nio.ByteBuffer;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;
import org.lwjgl.system.MemoryStack;

public final class MenuWorld implements BlockStage {
	private static final MenuWorld INSTANCE = new MenuWorld();
	private static final String NAMESPACE = "fabiclient";
	private static final int SCENE_INFO_BYTES = 224;
	private static final int POST_INFO_BYTES = 48;
	private static final int MIN_SIZE = 64;
	private static final int BLOOM_DIVISOR = 4;
	private static final float NEAR = 0.05f;
	private static final float SOLID_CUTOUT = 0.5f;
	private static final float CLEAR_CUTOUT = 0.01f;
	private RenderPipeline solidPipeline;
	private RenderPipeline clearPipeline;
	private RenderPipeline brightPipeline;
	private RenderPipeline blurPipeline;
	private RenderPipeline finalPipeline;
	private RenderPipeline skyPipeline;
	private boolean checked;
	private boolean broken;
	private SceneJob job;
	private BlockScene builtFor;
	private Object builtKey;
	private GpuBuffer solid;
	private GpuBuffer clear;
	private int solidIndices;
	private int clearIndices;
	private TextureTarget scene;
	private TextureTarget bloomA;
	private TextureTarget bloomB;
	private GpuBuffer sceneInfo;
	private GpuBuffer brightInfo;
	private GpuBuffer blurWide;
	private GpuBuffer blurTall;
	private GpuBuffer finalInfo;

	private MenuWorld() {
	}

	public static BlockStage stage() {
		return INSTANCE;
	}

	@Override
	public int prepare(BlockScene wanted) {
		if (this.broken || !RenderSystem.isOnRenderThread()) {
			return FAILED;
		}
		if (!this.checked) {
			this.checked = true;
			if (!this.pipelines()) {
				return this.fail("No se pudieron compilar los shaders de la escena 3D del menú", null);
			}
		}
		Object key = SceneJob.modelKey();
		if (this.builtFor == wanted && this.builtKey == key && this.solid != null) {
			return READY;
		}
		if (this.job == null) {
			this.job = SceneJob.start(wanted, key);
			return BUILDING;
		}
		if (!this.job.done()) {
			return BUILDING;
		}
		SceneJob finished = this.job;
		this.job = null;
		if (finished.error() != null) {
			return this.fail("No se pudo construir la malla de la escena 3D del menú", finished.error());
		}
		try (SceneMesher.Meshes meshes = finished.meshes()) {
			if (finished.scene != wanted || finished.key != key) {
				return BUILDING;
			}
			if (meshes.solid == null) {
				return this.fail("La escena 3D del menú resultó vacía", null);
			}
			this.upload(meshes);
		}
		this.builtFor = wanted;
		this.builtKey = key;
		return READY;
	}

	@Override
	public boolean render(BlockScene built, BlockStage.BlockView view) {
		if (this.broken || this.solid == null || this.builtFor != built) {
			return false;
		}
		Minecraft client = Minecraft.getInstance();
		RenderTarget main = client.getMainRenderTarget();
		if (main == null || main.getColorTextureView() == null) {
			return false;
		}
		int width = Math.max(MIN_SIZE, Math.round((float) main.width * view.scale));
		int height = Math.max(MIN_SIZE, Math.round((float) main.height * view.scale));
		boolean resized = this.targets(width, height);
		GpuDevice device = RenderSystem.getDevice();
		CommandEncoder encoder = device.createCommandEncoder();
		if (view.fresh || resized) {
			this.drawScene(client, encoder, built, view);
			this.drawBloom(encoder, built);
		}
		this.drawFinal(encoder, main, built, view);
		return true;
	}

	private int fail(String reason, Throwable cause) {
		this.broken = true;
		FabiClientMod.LOGGER.warn("{}{}, se restaura el fondo clásico", reason, cause == null ? "" : ": " + cause);
		return FAILED;
	}

	private boolean pipelines() {
		this.solidPipeline = blocks("solid", false);
		this.clearPipeline = blocks("translucent", true);
		this.brightPipeline = post("bright", "PostInfo", "InSampler");
		this.blurPipeline = post("blur", "PostInfo", "InSampler");
		this.finalPipeline = post("final", "PostInfo", "SceneSampler", "BloomSampler");
		this.skyPipeline = post("sky", "SceneInfo");
		GpuDevice device = RenderSystem.getDevice();
		for (RenderPipeline pipeline : new RenderPipeline[] {
				this.solidPipeline, this.clearPipeline, this.brightPipeline, this.blurPipeline, this.finalPipeline, this.skyPipeline
		}) {
			if (!device.precompilePipeline(pipeline).isValid()) {
				return false;
			}
		}
		return true;
	}

	private static RenderPipeline blocks(String name, boolean translucent) {
		RenderPipeline.Builder builder = RenderPipeline.builder()
				.withLocation(Identifier.fromNamespaceAndPath(NAMESPACE, "pipeline/menu_scene_" + name))
				.withVertexShader(Identifier.fromNamespaceAndPath(NAMESPACE, "core/scene/blocks"))
				.withFragmentShader(Identifier.fromNamespaceAndPath(NAMESPACE, "core/scene/blocks"))
				.withSampler("Sampler0")
				.withUniform("SceneInfo", UniformType.UNIFORM_BUFFER)
				.withShaderDefine("ALPHA_CUTOUT", translucent ? CLEAR_CUTOUT : SOLID_CUTOUT)
				.withVertexFormat(DefaultVertexFormat.BLOCK, VertexFormat.Mode.QUADS)
				.withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
				.withCull(true)
				.withDepthWrite(true);
		builder = translucent ? builder.withBlend(BlendFunction.TRANSLUCENT) : builder.withoutBlend();
		return builder.build();
	}

	private static RenderPipeline post(String name, String uniform, String... samplers) {
		RenderPipeline.Builder builder = RenderPipeline.builder()
				.withLocation(Identifier.fromNamespaceAndPath(NAMESPACE, "pipeline/menu_scene_" + name))
				.withVertexShader(Identifier.fromNamespaceAndPath(NAMESPACE, "core/scene/quad"))
				.withFragmentShader(Identifier.fromNamespaceAndPath(NAMESPACE, "core/scene/" + name))
				.withUniform(uniform, UniformType.UNIFORM_BUFFER);
		for (String sampler : samplers) {
			builder = builder.withSampler(sampler);
		}
		return builder.withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
				.withDepthWrite(false)
				.withCull(false)
				.withoutBlend()
				.withColorWrite(true, true)
				.withVertexFormat(DefaultVertexFormat.EMPTY, VertexFormat.Mode.TRIANGLES)
				.build();
	}

	private void upload(SceneMesher.Meshes meshes) {
		release(this.solid);
		release(this.clear);
		this.solid = null;
		this.clear = null;
		GpuDevice device = RenderSystem.getDevice();
		this.solid = device.createBuffer(() -> "FabiClient menu scene solid", GpuBuffer.USAGE_VERTEX, meshes.solid.vertexBuffer());
		this.solidIndices = meshes.solid.drawState().indexCount();
		if (meshes.clear != null) {
			this.clear = device.createBuffer(() -> "FabiClient menu scene translucent", GpuBuffer.USAGE_VERTEX, meshes.clear.vertexBuffer());
			this.clearIndices = meshes.clear.drawState().indexCount();
		} else {
			this.clearIndices = 0;
		}
	}

	private boolean targets(int width, int height) {
		if (this.sceneInfo == null) {
			GpuDevice device = RenderSystem.getDevice();
			int usage = GpuBuffer.USAGE_UNIFORM | GpuBuffer.USAGE_COPY_DST;
			this.sceneInfo = device.createBuffer(() -> "FabiClient menu scene info", usage, SCENE_INFO_BYTES);
			this.brightInfo = device.createBuffer(() -> "FabiClient menu scene bright", usage, POST_INFO_BYTES);
			this.blurWide = device.createBuffer(() -> "FabiClient menu scene blur wide", usage, POST_INFO_BYTES);
			this.blurTall = device.createBuffer(() -> "FabiClient menu scene blur tall", usage, POST_INFO_BYTES);
			this.finalInfo = device.createBuffer(() -> "FabiClient menu scene final", usage, POST_INFO_BYTES);
		}
		if (this.scene != null && this.scene.width == width && this.scene.height == height) {
			return false;
		}
		this.destroy();
		int bloomWidth = Math.max(8, width / BLOOM_DIVISOR);
		int bloomHeight = Math.max(8, height / BLOOM_DIVISOR);
		this.scene = new TextureTarget("FabiClient menu scene", width, height, true);
		this.bloomA = new TextureTarget("FabiClient menu scene glow", bloomWidth, bloomHeight, false);
		this.bloomB = new TextureTarget("FabiClient menu scene glow blur", bloomWidth, bloomHeight, false);
		return true;
	}

	private void drawScene(Minecraft client, CommandEncoder encoder, BlockScene built, BlockStage.BlockView view) {
		float aspect = (float) this.scene.width / (float) this.scene.height;
		float cosPitch = (float) Math.cos(view.pitch);
		float forwardX = (float) Math.sin(view.yaw) * cosPitch;
		float forwardY = (float) Math.sin(view.pitch);
		float forwardZ = (float) Math.cos(view.yaw) * cosPitch;
		Matrix4f viewProjection = new Matrix4f()
				.perspective((float) Math.toRadians(view.fov), aspect, NEAR, built.far)
				.lookAt(view.x, view.y, view.z, view.x + forwardX, view.y + forwardY, view.z + forwardZ, 0.0f, 1.0f, 0.0f);
		int fog = built.fogColor;
		float[] sky = built.shaderInfo(view, aspect);
		try (MemoryStack stack = MemoryStack.stackPush()) {
			Std140Builder info = Std140Builder.onStack(stack, SCENE_INFO_BYTES)
					.putMat4f(viewProjection)
					.putVec4(view.x, view.y, view.z, view.seconds)
					.putVec4(red(fog), green(fog), blue(fog), 1.0f)
					.putVec4(built.fogStart, built.fogEnd, built.flicker, 0.0f);
			for (int i = 0; i < 28; i += 4) {
				info.putVec4(sky[i], sky[i + 1], sky[i + 2], sky[i + 3]);
			}
			encoder.writeToBuffer(this.sceneInfo.slice(), info.get());
		}
		encoder.clearColorAndDepthTextures(this.scene.getColorTexture(), 0xFF000000 | fog, this.scene.getDepthTexture(), 1.0);
		try (RenderPass pass = encoder.createRenderPass(() -> "FabiClient menu scene sky", this.scene.getColorTextureView(), OptionalInt.empty())) {
			pass.setPipeline(this.skyPipeline);
			pass.setUniform("SceneInfo", this.sceneInfo);
			pass.draw(0, 3);
		}
		RenderSystem.AutoStorageIndexBuffer sequence = RenderSystem.getSequentialBuffer(VertexFormat.Mode.QUADS);
		GpuBuffer indices = sequence.getBuffer(Math.max(this.solidIndices, this.clearIndices));
		AbstractTexture atlas = client.getTextureManager().getTexture(TextureAtlas.LOCATION_BLOCKS);
		try (RenderPass pass = encoder.createRenderPass(() -> "FabiClient menu scene",
				this.scene.getColorTextureView(), OptionalInt.empty(), this.scene.getDepthTextureView(), OptionalDouble.empty())) {
			pass.setPipeline(this.solidPipeline);
			pass.setUniform("SceneInfo", this.sceneInfo);
			pass.bindTexture("Sampler0", atlas.getTextureView(), atlas.getSampler());
			pass.setVertexBuffer(0, this.solid);
			pass.setIndexBuffer(indices, sequence.type());
			pass.drawIndexed(0, 0, this.solidIndices, 1);
			if (this.clear != null && this.clearIndices > 0) {
				pass.setPipeline(this.clearPipeline);
				pass.setUniform("SceneInfo", this.sceneInfo);
				pass.bindTexture("Sampler0", atlas.getTextureView(), atlas.getSampler());
				pass.setVertexBuffer(0, this.clear);
				pass.setIndexBuffer(indices, sequence.type());
				pass.drawIndexed(0, 0, this.clearIndices, 1);
			}
		}
	}

	private void drawBloom(CommandEncoder encoder, BlockScene built) {
		post(encoder, this.brightInfo, 1.0f / (float) this.scene.width, 1.0f / (float) this.scene.height, 0.0f, 0.0f, built.bloomThreshold, 0.0f, 0.0f, 0.0f, 0);
		post(encoder, this.blurWide, 0.0f, 0.0f, 1.0f / (float) this.bloomA.width, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0);
		post(encoder, this.blurTall, 0.0f, 0.0f, 0.0f, 1.0f / (float) this.bloomB.height, 0.0f, 0.0f, 0.0f, 0.0f, 0);
		GpuSampler linear = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
		pass(encoder, "FabiClient menu scene bright", this.bloomA, this.brightPipeline, this.brightInfo, new String[] {"InSampler"}, new RenderTarget[] {this.scene}, linear);
		pass(encoder, "FabiClient menu scene blur wide", this.bloomB, this.blurPipeline, this.blurWide, new String[] {"InSampler"}, new RenderTarget[] {this.bloomA}, linear);
		pass(encoder, "FabiClient menu scene blur tall", this.bloomA, this.blurPipeline, this.blurTall, new String[] {"InSampler"}, new RenderTarget[] {this.bloomB}, linear);
	}

	private void drawFinal(CommandEncoder encoder, RenderTarget main, BlockScene built, BlockStage.BlockView view) {
		post(encoder, this.finalInfo, 1.0f / (float) this.scene.width, 1.0f / (float) this.scene.height, built.underwater, view.seconds,
				built.bloomStrength, built.vignette, view.fade, (float) this.scene.width / (float) main.width, LOADING);
		GpuSampler linear = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
		try (RenderPass pass = encoder.createRenderPass(() -> "FabiClient menu scene final", main.getColorTextureView(), OptionalInt.empty())) {
			pass.setPipeline(this.finalPipeline);
			pass.setUniform("PostInfo", this.finalInfo);
			pass.bindTexture("SceneSampler", this.scene.getColorTextureView(), linear);
			pass.bindTexture("BloomSampler", this.bloomA.getColorTextureView(), linear);
			pass.draw(0, 3);
		}
	}

	private static void pass(CommandEncoder encoder, String label, RenderTarget into, RenderPipeline pipeline, GpuBuffer info,
			String[] names, RenderTarget[] inputs, GpuSampler sampler) {
		try (RenderPass pass = encoder.createRenderPass(() -> label, into.getColorTextureView(), OptionalInt.empty())) {
			pass.setPipeline(pipeline);
			pass.setUniform("PostInfo", info);
			for (int i = 0; i < names.length; ++i) {
				pass.bindTexture(names[i], inputs[i].getColorTextureView(), sampler);
			}
			pass.draw(0, 3);
		}
	}

	private static void post(CommandEncoder encoder, GpuBuffer into, float texelX, float texelY, float stepX, float stepY,
			float a, float b, float c, float d, int tint) {
		try (MemoryStack stack = MemoryStack.stackPush()) {
			ByteBuffer data = Std140Builder.onStack(stack, POST_INFO_BYTES)
					.putVec4(texelX, texelY, stepX, stepY)
					.putVec4(a, b, c, d)
					.putVec4(red(tint), green(tint), blue(tint), 1.0f)
					.get();
			encoder.writeToBuffer(into.slice(), data);
		}
	}

	private void destroy() {
		for (TextureTarget target : new TextureTarget[] {this.scene, this.bloomA, this.bloomB}) {
			if (target != null) {
				target.destroyBuffers();
			}
		}
		this.scene = null;
		this.bloomA = null;
		this.bloomB = null;
	}

	private static void release(GpuBuffer buffer) {
		if (buffer != null && !buffer.isClosed()) {
			buffer.close();
		}
	}

	private static float red(int rgb) {
		return (float) ((rgb >> 16) & 0xFF) / 255.0f;
	}

	private static float green(int rgb) {
		return (float) ((rgb >> 8) & 0xFF) / 255.0f;
	}

	private static float blue(int rgb) {
		return (float) (rgb & 0xFF) / 255.0f;
	}
}
