package net.millida.vendor.webp.vp8;

import java.io.IOException;

final class SegmentQuants {
   private int qIndex;
   private final SegmentQuant[] segQuants = new SegmentQuant[4];

   public SegmentQuants() {
      for (int x = 0; x < 4; x++) {
         this.segQuants[x] = new SegmentQuant();
      }
   }

   private static DeltaQ get_delta_q(BoolDecoder bc, int prev) throws IOException {
      DeltaQ ret = new DeltaQ();
      ret.v = 0;
      ret.update = false;
      if (bc.readBit() > 0) {
         ret.v = bc.readLiteral(4);
         if (bc.readBit() > 0) {
            ret.v = -ret.v;
         }
      }

      if (ret.v != prev) {
         ret.update = true;
      }

      return ret;
   }

   public int getqIndex() {
      return this.qIndex;
   }

   public SegmentQuant[] getSegQuants() {
      return this.segQuants;
   }

   public void parse(BoolDecoder bc, boolean segmentation_enabled, boolean mb_segement_abs_delta) throws IOException {
      this.qIndex = bc.readLiteral(7);
      boolean q_update = false;
      DeltaQ v = get_delta_q(bc, 0);
      int y1dc_delta_q = v.v;
      q_update = q_update || v.update;
      v = get_delta_q(bc, 0);
      int y2dc_delta_q = v.v;
      q_update = q_update || v.update;
      v = get_delta_q(bc, 0);
      int y2ac_delta_q = v.v;
      q_update = q_update || v.update;
      v = get_delta_q(bc, 0);
      int uvdc_delta_q = v.v;
      q_update = q_update || v.update;
      v = get_delta_q(bc, 0);
      int uvac_delta_q = v.v;
      if (!q_update && !v.update) {
         boolean var23 = false;
      } else {
         boolean var10000 = true;
      }

      for (SegmentQuant s : this.segQuants) {
         if (!segmentation_enabled) {
            s.setQindex(this.qIndex);
         } else if (!mb_segement_abs_delta) {
            s.setQindex(s.getQindex() + this.qIndex);
         }

         s.setY1dc(y1dc_delta_q);
         s.setY2dc(y2dc_delta_q);
         s.setY2ac_delta_q(y2ac_delta_q);
         s.setUvdc_delta_q(uvdc_delta_q);
         s.setUvac_delta_q(uvac_delta_q);
      }
   }
}
