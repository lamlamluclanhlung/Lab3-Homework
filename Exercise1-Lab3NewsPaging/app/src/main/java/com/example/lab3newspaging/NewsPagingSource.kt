package com.example.lab3newspaging

import androidx.paging.PagingSource
import androidx.paging.PagingState

class NewsPagingSource(
    private val service: NewsApiService,
    private val query: String
) : PagingSource<Int, Article>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Article> {
        val page = params.key ?: 1

        return try {
            val response = service.getEverything(
                query = query,
                page = page,
                pageSize = 20,
                apiKey = ApiKeys.NEWS_API_KEY
            )

            val articles = response.articles.filter {
                !it.title.isNullOrBlank()
            }

            LoadResult.Page(
                data = articles,
                prevKey = if (page == 1) null else page - 1,
                nextKey = if (articles.isEmpty()) null else page + 1
            )

        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, Article>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            val page = state.closestPageToPosition(anchorPosition)
            page?.prevKey?.plus(1) ?: page?.nextKey?.minus(1)
        }
    }
}