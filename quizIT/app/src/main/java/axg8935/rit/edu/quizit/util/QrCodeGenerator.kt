package axg8935.rit.edu.quizit.util

import android.graphics.Bitmap
import android.graphics.Color
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object QrCodeGenerator {

    suspend fun generateQrCodeBitmap(
        text: String,
        width: Int = 512,
        height: Int = 512
    ): Bitmap? = withContext(Dispatchers.IO) {
        val writer = QRCodeWriter()
        try {
            val hints = mapOf(EncodeHintType.CHARACTER_SET to "UTF-8")

            val bitMatrix = writer.encode(text, BarcodeFormat.QR_CODE, width, height, hints)

            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565)

            for (x in 0 until width) {
                for (y in 0 until height) {
                    bitmap.setPixel(x, y, if (bitMatrix[x, y]) Color.BLACK else Color.WHITE)
                }
            }
            bitmap
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
