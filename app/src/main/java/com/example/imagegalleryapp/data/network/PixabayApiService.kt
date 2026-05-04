package com.example.imagegalleryapp.data.network

import com.example.imagegalleryapp.data.model.PixabayResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface PixabayApiService {

    @GET("api/")
    suspend fun searchImages(
        @Query("key") apiKey: String,       // API key xác thực
        @Query("q") query: String,          // từ khóa tìm kiếm
        @Query("image_type") imageType: String = "photo",  // chỉ lấy ảnh thật, không lấy vector/illustration
        @Query("per_page") perPage: Int,    // số ảnh mỗi trang (3-200)
        @Query("page") page: Int            // trang số mấy
    ): PixabayResponse
}