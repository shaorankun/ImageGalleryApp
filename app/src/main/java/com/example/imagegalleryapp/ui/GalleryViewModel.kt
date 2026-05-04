package com.example.imagegalleryapp.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.cachedIn
import androidx.paging.filter
import com.example.imagegalleryapp.BuildConfig
import com.example.imagegalleryapp.data.network.RetrofitInstance
import com.example.imagegalleryapp.data.paging.ImagePagingSource
import com.example.imagegalleryapp.ml.ImageAnalyzer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine

class GalleryViewModel(application: Application) : AndroidViewModel(application) {
    // AndroidViewModel thay vì ViewModel thông thường
    // vì ta cần Context để khởi tạo ImageAnalyzer
    // application context an toàn hơn activity context — không bị leak

    private val apiKey = BuildConfig.PIXABAY_API_KEY
    private val imageAnalyzer = ImageAnalyzer(application)

    // searchQuery là MutableStateFlow — giống LiveData nhưng dùng với coroutine
    // mỗi khi user gõ tìm kiếm, ta update flow này
    val searchQuery = MutableStateFlow("")

    // flow ảnh gốc từ Paging
    private val imageFlow = Pager(
        config = PagingConfig(
            pageSize = 20,
            enablePlaceholders = false
        ),
        pagingSourceFactory = {
            ImagePagingSource(
                api = RetrofitInstance.api,
                apiKey = apiKey,
                query = "nature",       // từ khóa mặc định khi mở app
                imageAnalyzer = imageAnalyzer
            )
        }
    ).flow.cachedIn(viewModelScope)

    // combine: gộp 2 flow lại
    // mỗi khi imageFlow hoặc searchQuery thay đổi → tự động tính lại
    val images = imageFlow.combine(searchQuery) { pagingData, query ->
        if (query.isEmpty()) {
            // không có search query → hiển thị tất cả
            pagingData
        } else {
            // có search query → filter theo AI tags
            pagingData.filter { processedImage ->
                processedImage.aiTags.any { tag ->
                    tag.contains(query, ignoreCase = true)
                }
            }
        }
    }.cachedIn(viewModelScope)
}