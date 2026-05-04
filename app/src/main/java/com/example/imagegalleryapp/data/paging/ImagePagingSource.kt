package com.example.imagegalleryapp.data.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.example.imagegalleryapp.data.model.ProcessedImage
import com.example.imagegalleryapp.data.network.PixabayApiService
import com.example.imagegalleryapp.ml.ImageAnalyzer

class ImagePagingSource(
    private val api: PixabayApiService,
    private val apiKey: String,
    private val query: String,
    private val imageAnalyzer: ImageAnalyzer  // inject vào để phân tích ảnh
) : PagingSource<Int, ProcessedImage>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, ProcessedImage> {
        return try {
            val page = params.key ?: 1

            // Bước 1: gọi Pixabay API lấy danh sách ảnh
            val response = api.searchImages(
                apiKey = apiKey,
                query = query,
                perPage = params.loadSize,
                page = page
            )

            // Bước 2: với mỗi ảnh, chạy ML Kit để lấy nhãn AI
            // map = duyệt qua từng ảnh và transform thành ProcessedImage
            val processedImages = response.hits.map { imageItem ->
                val aiTags = imageAnalyzer.analyzeImage(imageItem.webformatURL)
                ProcessedImage(
                    imageItem = imageItem,
                    aiTags = aiTags
                )
            }

            LoadResult.Page(
                data = processedImages,
                prevKey = if (page == 1) null else page - 1,
                nextKey = if (response.hits.isEmpty()) null else page + 1
            )

        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, ProcessedImage>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            state.closestPageToPosition(anchorPosition)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(anchorPosition)?.nextKey?.minus(1)
        }
    }
}