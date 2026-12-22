package com.fabiclient.mod.ui.fabi.scene;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.texture.OverlayTexture;

final class LitConsumer implements VertexConsumer {
	private static final float ENCODE = 0.5f;
	private static final float REACH = 0.5f;
	private final BufferBuilder out;
	private final SceneLight light;
	private final float[] rgb = new float[3];
	private float offsetX;
	private float offsetY;
	private float offsetZ;
	private int glow;
	private int sway;
	private int written;
	private boolean open;
	private float x;
	private float y;
	private float z;
	private int color;
	private float u;
	private float v;
	private int packedLight;
	private float nx;
	private float ny;
	private float nz;

	LitConsumer(BufferBuilder out, SceneLight light) {
		this.out = out;
		this.light = light;
	}

	void begin(float offsetX, float offsetY, float offsetZ, int glow, int sway) {
		this.finish();
		this.offsetX = offsetX;
		this.offsetY = offsetY;
		this.offsetZ = offsetZ;
		this.glow = Math.max(0, Math.min(255, glow));
		this.sway = sway;
	}

	void finish() {
		if (this.open) {
			this.open = false;
			this.emit(this.x, this.y, this.z, this.color, this.u, this.v, this.packedLight, this.nx, this.ny, this.nz);
		}
	}

	int written() {
		return this.written;
	}

	MeshData build() {
		this.finish();
		return this.out.build();
	}

	@Override
	public void addVertex(float x, float y, float z, int color, float u, float v, int overlay, int light, float nx, float ny, float nz) {
		this.finish();
		this.emit(x + this.offsetX, y + this.offsetY, z + this.offsetZ, color, u, v, light, nx, ny, nz);
	}

	@Override
	public VertexConsumer addVertex(float x, float y, float z) {
		this.finish();
		this.open = true;
		this.x = x + this.offsetX;
		this.y = y + this.offsetY;
		this.z = z + this.offsetZ;
		this.color = -1;
		this.u = 0.0f;
		this.v = 0.0f;
		this.packedLight = 0;
		this.nx = 0.0f;
		this.ny = 1.0f;
		this.nz = 0.0f;
		return this;
	}

	@Override
	public VertexConsumer setColor(int red, int green, int blue, int alpha) {
		this.color = ((alpha & 0xFF) << 24) | ((red & 0xFF) << 16) | ((green & 0xFF) << 8) | (blue & 0xFF);
		return this;
	}

	@Override
	public VertexConsumer setColor(int argb) {
		this.color = argb;
		return this;
	}

	@Override
	public VertexConsumer setUv(float u, float v) {
		this.u = u;
		this.v = v;
		return this;
	}

	@Override
	public VertexConsumer setUv1(int u, int v) {
		return this;
	}

	@Override
	public VertexConsumer setUv2(int u, int v) {
		this.packedLight = (u & 0xFFFF) | ((v & 0xFFFF) << 16);
		return this;
	}

	@Override
	public VertexConsumer setNormal(float x, float y, float z) {
		this.nx = x;
		this.ny = y;
		this.nz = z;
		return this;
	}

	@Override
	public VertexConsumer setLineWidth(float width) {
		return this;
	}

	private void emit(float px, float py, float pz, int argb, float tu, float tv, int lightmap, float qx, float qy, float qz) {
		this.light.sample(px + qx * REACH, py + qy * REACH, pz + qz * REACH, this.rgb);
		int red = channel((argb >> 16) & 0xFF, this.rgb[0]);
		int green = channel((argb >> 8) & 0xFF, this.rgb[1]);
		int blue = channel(argb & 0xFF, this.rgb[2]);
		int alpha = 255 - this.glow;
		this.out.addVertex(px, py, pz, (alpha << 24) | (red << 16) | (green << 8) | blue, tu, tv,
				OverlayTexture.NO_OVERLAY, this.swayed(lightmap, py), qx, qy, qz);
		++this.written;
	}

	private int swayed(int lightmap, float vertexY) {
		if (this.sway == 0) {
			return lightmap;
		}
		int sky = Math.min(255, (lightmap >>> 16) & 0xFFFF);
		return (lightmap & 0xFFFF) | ((sky + BlockScene.swayAt(this.sway, vertexY) * 256) << 16);
	}

	private static int channel(int base, float lit) {
		return Math.max(0, Math.min(255, Math.round((float) base * lit * ENCODE)));
	}
}
