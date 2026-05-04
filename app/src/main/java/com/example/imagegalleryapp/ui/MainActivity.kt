package com.example.imagegalleryapp.ui

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ProgressBar
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import androidx.paging.LoadState
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.imagegalleryapp.R
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private val viewModel: GalleryViewModel by viewModels()
    private lateinit var imageAdapter: ImageAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        setupRecyclerView()
        setupSearch()
        observeImages()
        observeLoadState()
    }

    private fun setupRecyclerView() {
        imageAdapter = ImageAdapter()

        findViewById<RecyclerView>(R.id.rvGallery).apply {
            adapter = imageAdapter

            // GridLayoutManager: hiển thị dạng lưới 2 cột
            // thay vì LinearLayoutManager (1 cột) như NewsApp
            layoutManager = GridLayoutManager(this@MainActivity, 2)
        }
    }

    private fun setupSearch() {
        findViewById<EditText>(R.id.etSearch).doAfterTextChanged { text ->
            // doAfterTextChanged: được gọi mỗi khi user gõ thêm ký tự
            // cập nhật searchQuery trong ViewModel
            // ViewModel sẽ tự động filter lại danh sách ảnh
            viewModel.searchQuery.value = text.toString()
        }
    }

    private fun observeImages() {
        lifecycleScope.launch {
            viewModel.images.collect { pagingData ->
                imageAdapter.submitData(pagingData)
            }
        }
    }

    private fun observeLoadState() {
        val progressBar = findViewById<ProgressBar>(R.id.progressBar)

        imageAdapter.addLoadStateListener { loadState ->
            when (loadState.refresh) {
                is LoadState.Loading -> {
                    progressBar.visibility = View.VISIBLE
                }
                else -> {
                    progressBar.visibility = View.GONE
                }
            }
        }
    }
}