package com.example.imagegalleryapp.ml

import android.content.Context
import android.util.Log
import coil.ImageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions
import kotlinx.coroutines.tasks.await
import android.graphics.drawable.BitmapDrawable

class ImageAnalyzer(private val context: Context) {

    // tạo labeler với ngưỡng confidence 0.7
    // nghĩa là chỉ lấy nhãn có độ chắc chắn >= 70%
    private val labeler = ImageLabeling.getClient(
        ImageLabelerOptions.Builder()
            .setConfidenceThreshold(0.7f)
            .build()
    )

    suspend fun analyzeImage(imageUrl: String): List<String> {
        return try {
            // Bước 1: dùng Coil download ảnh từ URL về dạng Bitmap
            val imageLoader = ImageLoader(context)
            val request = ImageRequest.Builder(context)
                .data(imageUrl)
                .allowHardware(false)  // ML Kit cần software bitmap, không dùng hardware
                .build()

            val result = imageLoader.execute(request)
            val bitmap = (result as SuccessResult).drawable
                .let { (it as BitmapDrawable).bitmap }

            // Bước 2: đưa bitmap vào ML Kit
            val image = InputImage.fromBitmap(bitmap, 0)

            // Bước 3: chạy model AI, await() chờ kết quả
            val labels = labeler.process(image).await()

            // Bước 4: lấy tối đa 3 nhãn có confidence cao nhất
            labels.take(3).map { it.text }

        } catch (e: Exception) {
            Log.e("ImageAnalyzer", "Error analyzing image: ${e.message}")
            emptyList()  // nếu lỗi thì trả về list rỗng, không crash app
        }
    }
}