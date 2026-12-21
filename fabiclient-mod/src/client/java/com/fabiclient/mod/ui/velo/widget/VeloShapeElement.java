/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.velo.widget;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.gui.GuiGraphics;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fc;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.state.GuiElementRenderState;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.render.TextureSetup;

/**
 * One GUI element made of many quads (float corners, one color per vertex) - plain rectangles,
 * and the anti-aliased rounded shapes {@link VeloDraw} builds (a polygon plus a one-pixel alpha
 * fringe that the vertex-color interpolation turns into a smooth edge).
 *
 * Vanilla files every GUI element into a layer tree by testing its bounds against every element
 * already placed (GuiRenderState#findAppropriateNode) - quadratic in the element count. A rounded
 * panel drawn as a dozen-plus separate fill() rows paid that test a dozen-plus times, which made
 * Velo's HUD and menus one of the biggest CPU costs of a frame. Submitting the whole shape as a
 * single element pays it once and produces the exact same pixels (the GUI mesh is plain quads,
 * so one element can carry any number of them).
 */
record VeloShapeElement(Matrix3x2fc pose, float[] xy, int[] colors, int quadCount, ScreenRectangle scissorArea, ScreenRectangle bounds)
		implements GuiElementRenderState {

	static void submit(GuiGraphics context, float[] xy, int[] colors, int quadCount, int minX, int minY, int maxX, int maxY) {
		Matrix3x2f pose = new Matrix3x2f(context.pose());
		ScreenRectangle scissor = com.fabiclient.mod.ui.velo.util.GuiAccess.peekScissor(context);
		ScreenRectangle bounds = new ScreenRectangle(minX, minY, maxX - minX, maxY - minY).transformMaxBounds(pose);
		if (scissor != null) {
			bounds = scissor.intersection(bounds);
		}
		if (bounds == null) {
			return;
		}
		com.fabiclient.mod.ui.velo.util.GuiAccess.submit(context, new VeloShapeElement(pose, java.util.Arrays.copyOf(xy, quadCount * 8),
				java.util.Arrays.copyOf(colors, quadCount * 4), quadCount, scissor, bounds));
	}

	@Override
	public void buildVertices(VertexConsumer vertices) {
		// A Matrix3x2f copy: 1.21.10 only takes the class, newer versions the interface too.
		org.joml.Matrix3x2f matrix = new org.joml.Matrix3x2f(pose);
		for (int v = 0; v < quadCount * 4; v++) {
			vertices.addVertexWith2DPose(matrix, xy[v * 2], xy[v * 2 + 1]).setColor(colors[v]);
		}
	}

	@Override
	public RenderPipeline pipeline() {
		return RenderPipelines.GUI;
	}

	@Override
	public TextureSetup textureSetup() {
		return TextureSetup.noTexture();
	}
}
