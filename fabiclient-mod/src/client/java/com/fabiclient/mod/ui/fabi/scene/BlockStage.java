package com.fabiclient.mod.ui.fabi.scene;

public interface BlockStage {
	int READY = 0;
	int BUILDING = 1;
	int FAILED = 2;
	int LOADING = 0xFF15131A;

	int prepare(BlockScene scene);

	boolean render(BlockScene scene, BlockView view);

	final class BlockView {
		public final float x;
		public final float y;
		public final float z;
		public final float yaw;
		public final float pitch;
		public final float fov;
		public final float seconds;
		public final float scale;
		public final float fade;
		public final boolean fresh;
		public final int windowWidth;
		public final int windowHeight;

		BlockView(ScenePose pose, float seconds, float scale, float fade, boolean fresh, int windowWidth, int windowHeight) {
			this.x = pose.x;
			this.y = pose.y;
			this.z = pose.z;
			this.yaw = pose.yaw;
			this.pitch = pose.pitch;
			this.fov = pose.fov;
			this.seconds = seconds;
			this.scale = scale;
			this.fade = fade;
			this.fresh = fresh;
			this.windowWidth = windowWidth;
			this.windowHeight = windowHeight;
		}
	}
}
