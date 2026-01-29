package com.company.assetfixed.asset;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.oned.Code128Writer;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

public final class BarcodeUtils {
  private BarcodeUtils() {}

  public static byte[] generateBarcode(String text, int width, int height) {
    try {
      BitMatrix matrix = new Code128Writer().encode(text, BarcodeFormat.CODE_128, width, height);
      return toPngBytes(matrix);
    } catch (Exception ex) {
      throw new IllegalStateException("条码生成失败", ex);
    }
  }

  public static byte[] generateQrCode(String text, int size) {
    try {
      BitMatrix matrix = new QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, size, size);
      return toPngBytes(matrix);
    } catch (Exception ex) {
      throw new IllegalStateException("二维码生成失败", ex);
    }
  }

  private static byte[] toPngBytes(BitMatrix matrix) throws IOException {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    MatrixToImageWriter.writeToStream(matrix, "PNG", out);
    return out.toByteArray();
  }
}
