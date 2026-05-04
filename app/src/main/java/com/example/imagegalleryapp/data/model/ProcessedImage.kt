package com.example.imagegalleryapp.data.model

data class ProcessedImage(
    val imageItem: ImageItem,       // thông tin ảnh gốc
    val aiTags: List<String>        // nhãn AI từ ML Kit, ví dụ ["Dog", "Sky", "Grass"]
)