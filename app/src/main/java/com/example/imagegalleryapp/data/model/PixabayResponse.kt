package com.example.imagegalleryapp.data.model

data class PixabayResponse(
    val totalHits: Int,         // tổng số ảnh tìm được
    val hits: List<ImageItem>   // danh sách ảnh của trang hiện tại
)