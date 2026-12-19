package net.millida.vendor.webp.vp8;

final class Segment {
   int P0;
   int P1;
   int P2;
   int P3;
   int Q0;
   int Q1;
   int Q2;
   int Q3;

   @Override
   public String toString() {
      // Reconstruido del bytecode (vineflower no pudo decompilarlo):
      // toString() = P3 P2 P1 P0 Q0 Q1 Q2 Q3 en hex, separados por espacio.
      return Globals.toHex(this.P3) + " " + Globals.toHex(this.P2) + " " + Globals.toHex(this.P1) + " " + Globals.toHex(this.P0)
         + " " + Globals.toHex(this.Q0) + " " + Globals.toHex(this.Q1) + " " + Globals.toHex(this.Q2) + " " + Globals.toHex(this.Q3);
   }
}
