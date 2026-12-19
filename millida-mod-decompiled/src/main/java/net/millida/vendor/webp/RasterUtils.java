package net.millida.vendor.webp;

import java.awt.Point;
import java.awt.image.DataBuffer;
import java.awt.image.DataBufferInt;
import java.awt.image.PixelInterleavedSampleModel;
import java.awt.image.Raster;
import java.awt.image.SampleModel;
import java.awt.image.SinglePixelPackedSampleModel;
import java.awt.image.WritableRaster;

public final class RasterUtils {
   private RasterUtils() {
   }

   public static Raster asByteRaster(Raster raster) {
      return asByteRaster0(raster);
   }

   public static WritableRaster asByteRaster(WritableRaster raster) {
      return (WritableRaster)asByteRaster0(raster);
   }

   private static Raster asByteRaster0(Raster raster) {
      switch (raster.getTransferType()) {
         case 0:
            return raster;
         case 3:
            SampleModel sampleModel = raster.getSampleModel();
            if (!(sampleModel instanceof SinglePixelPackedSampleModel)) {
               throw new IllegalArgumentException(
                  String.format("Requires SinglePixelPackedSampleModel, %s not supported", sampleModel.getClass().getSimpleName())
               );
            }

            int bands = 4;
            final DataBufferInt buffer = (DataBufferInt)raster.getDataBuffer();
            int w = raster.getWidth();
            int h = raster.getHeight();
            int size = buffer.getSize();
            return new WritableRaster(
               new PixelInterleavedSampleModel(0, w, h, 4, w * 4, createBandOffsets((SinglePixelPackedSampleModel)sampleModel)), new DataBuffer(0, size * 4) {
                  final int[] MASKS = new int[]{-256, -65281, -16711681, 16777215};

                  @Override
                  public int getElem(int bank, int i) {
                     int index = i / 4;
                     int shift = i % 4 * 8;
                     return buffer.getElem(index) >>> shift & 0xFF;
                  }

                  @Override
                  public void setElem(int bank, int i, int val) {
                     int index = i / 4;
                     int element = i % 4;
                     int shift = element * 8;
                     int value = buffer.getElem(index) & this.MASKS[element] | (val & 0xFF) << shift;
                     buffer.setElem(index, value);
                  }
               }, new Point()
            ) {};
         default:
            throw new IllegalArgumentException(String.format("Raster type %d not supported", raster.getTransferType()));
      }
   }

   private static int[] createBandOffsets(SinglePixelPackedSampleModel sampleModel) {
      Validate.notNull(sampleModel, "sampleModel");
      int[] masks = sampleModel.getBitMasks();
      int[] offs = new int[masks.length];

      for (int i = 0; i < masks.length; i++) {
         int mask = masks[i];
         int off = 0;
         if (mask != 0) {
            while ((mask & 0xFF) == 0) {
               mask >>>= 8;
               off++;
            }
         }

         offs[i] = off;
      }

      return offs;
   }
}
