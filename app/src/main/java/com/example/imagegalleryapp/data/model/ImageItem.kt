package com.example.imagegalleryapp.data.model

data class ImageItem(
    val id: Int,
    val webformatURL: String,       // ảnh kích thước vừa, dùng để hiển thị
    val largeImageURL: String,      // ảnh kích thước lớn, dùng khi xem chi tiết
    val tags: String,               // tags do người dùng tự đặt, ví dụ "nature, sky"
    val user: String,               // tên tác giả
    val likes: Int,
    val downloads: Int
)