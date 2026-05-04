package com.example.lab3newspaging

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.paging.LoadState
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private val viewModel: NewsViewModel by viewModels()

    private lateinit var edtSearch: EditText
    private lateinit var btnSearch: Button
    private lateinit var rvNews: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvMessage: TextView

    private lateinit var newsAdapter: NewsAdapter
    private lateinit var sentimentAnalyzer: SentimentAnalyzer

    private var searchJob: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        edtSearch = findViewById(R.id.edtSearch)
        btnSearch = findViewById(R.id.btnSearch)
        rvNews = findViewById(R.id.rvNews)
        progressBar = findViewById(R.id.progressBar)
        tvMessage = findViewById(R.id.tvMessage)

        sentimentAnalyzer = SentimentAnalyzer(this)

        setupRecyclerView()
        setupSearchButton()

        loadNews("technology")
    }

    private fun setupRecyclerView() {
        newsAdapter = NewsAdapter(sentimentAnalyzer) { article ->
            openArticle(article)
        }

        rvNews.layoutManager = LinearLayoutManager(this)
        rvNews.adapter = newsAdapter

        newsAdapter.addLoadStateListener { loadState ->
            val isLoading = loadState.refresh is LoadState.Loading
            progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE

            val errorState = loadState.refresh as? LoadState.Error
                ?: loadState.append as? LoadState.Error
                ?: loadState.prepend as? LoadState.Error

            if (errorState != null) {
                tvMessage.visibility = View.VISIBLE
                tvMessage.text = "Error: ${errorState.error.message}"
            } else {
                tvMessage.visibility = View.GONE
            }
        }
    }

    private fun setupSearchButton() {
        btnSearch.setOnClickListener {
            val query = edtSearch.text.toString().trim()

            if (query.isEmpty()) {
                tvMessage.visibility = View.VISIBLE
                tvMessage.text = "Please enter a keyword"
            } else {
                loadNews(query)
            }
        }
    }

    private fun loadNews(query: String) {
        searchJob?.cancel()

        searchJob = lifecycleScope.launch {
            viewModel.getNews(query).collectLatest { pagingData ->
                newsAdapter.submitData(pagingData)
            }
        }
    }

    private fun openArticle(article: Article) {
        val url = article.url

        if (!url.isNullOrBlank()) {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            startActivity(intent)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        sentimentAnalyzer.close()
    }
}