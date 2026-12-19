package net.millida.core.hud;

public interface HudCanvas {
   int LINE_HEIGHT = 9;

   void fill(int var1, int var2, int var3, int var4, int var5);

   void text(String var1, int var2, int var3, int var4);

   int textWidth(String var1);

   void push();

   void translate(float var1, float var2);

   void scale(float var1);

   void pop();

   boolean item(Object var1, int var2, int var3);

   default boolean image(Object texture, int x, int y, int width, int height) {
      return false;
   }

   default Object itemStack(String resourceId) {
      return null;
   }

   boolean blur(int var1, int var2, int var3, int var4);

   default boolean glass(float left, float top, float right, float bottom, float corner, boolean round, int square) {
      return false;
   }

   default int guiScale() {
      return 1;
   }

   default Object texture(String key, int width, int height, int[] argb) {
      return null;
   }

   default boolean image(Object texture, int x, int y, int width, int height, int argb) {
      return false;
   }

   default boolean imageRegion(
      Object texture, int x, int y, int width, int height, int textureWidth, int textureHeight, int u, int v, int regionWidth, int regionHeight, int argb
   ) {
      return false;
   }

   default boolean textureUpdate(Object texture, String key, int width, int height, int[] argb) {
      return false;
   }

   default boolean face(Object skin, int x, int y, int size) {
      return false;
   }

   default boolean entityHead(Object entity, int x, int y, int size) {
      return false;
   }

   default boolean effectIcon(String effectId, int x, int y, int size) {
      return false;
   }

   default void clip(int left, int top, int right, int bottom) {
   }

   default void unclip() {
   }
}
