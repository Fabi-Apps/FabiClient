package net.millida.vendor.webp.vp8;

final class SegmentQuant {
   private int filterStrength;
   private int Qindex;
   private int uvac;
   private int uvdc;
   private int y1ac;
   private int y1dc;
   private int y2ac;
   private int y2dc;

   public int getQindex() {
      return this.Qindex;
   }

   public int getUvac_delta_q() {
      return this.uvac;
   }

   public int getUvdc_delta_q() {
      return this.uvdc;
   }

   public int getY1ac() {
      return this.y1ac;
   }

   public int getY1dc() {
      return this.y1dc;
   }

   public int getY2ac_delta_q() {
      return this.y2ac;
   }

   public int getY2dc() {
      return this.y2dc;
   }

   public void setFilterStrength(int value) {
      this.filterStrength = value;
   }

   public void setQindex(int qindex) {
      this.Qindex = qindex;
   }

   public void setUvac_delta_q(int uvac_delta_q) {
      this.uvac = Globals.vp8AcQLookup[Globals.clamp(this.Qindex + uvac_delta_q, 127)];
   }

   public void setUvdc_delta_q(int uvdc_delta_q) {
      this.uvdc = Globals.vp8DcQLookup[Globals.clamp(this.Qindex + uvdc_delta_q, 127)];
   }

   public void setY1ac() {
      this.y1ac = Globals.vp8AcQLookup[Globals.clamp(this.Qindex, 127)];
   }

   public void setY1dc(int y1dc) {
      this.y1dc = Globals.vp8DcQLookup[Globals.clamp(this.Qindex + y1dc, 127)];
      this.setY1ac();
   }

   public void setY2ac_delta_q(int y2ac_delta_q) {
      this.y2ac = Globals.vp8AcQLookup[Globals.clamp(this.Qindex + y2ac_delta_q, 127)] * 155 / 100;
      if (this.y2ac < 8) {
         this.y2ac = 8;
      }
   }

   public void setY2dc(int y2dc_delta_q) {
      this.y2dc = Globals.vp8DcQLookup[Globals.clamp(this.Qindex + y2dc_delta_q, 127)] * 2;
   }

   public int getFilterStrength() {
      return this.filterStrength;
   }
}
