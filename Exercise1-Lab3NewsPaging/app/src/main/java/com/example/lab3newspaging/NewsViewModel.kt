package com.example.lab3newspaging

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn

class NewsViewModel : ViewModel() {

    private val repository = NewsRepository()

    fun getNews(query: String) =
        repository.getNews(query).cachedIn(viewModelScope)
}