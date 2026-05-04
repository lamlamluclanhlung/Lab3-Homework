package com.example.lab3newspaging

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import coil.load

class NewsAdapter(
    private val sentimentAnalyzer: SentimentAnalyzer,
    private val onArticleClick: (Article) -> Unit
) : PagingDataAdapter<Article, NewsAdapter.NewsViewHolder>(ARTICLE_DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NewsViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_article, parent, false)

        return NewsViewHolder(
            itemView = view,
            sentimentAnalyzer = sentimentAnalyzer,
            onArticleClick = onArticleClick
        )
    }

    override fun onBindViewHolder(holder: NewsViewHolder, position: Int) {
        val article = getItem(position)

        if (article != null) {
            holder.bind(article)
        }
    }

    class NewsViewHolder(
        itemView: View,
        private val sentimentAnalyzer: SentimentAnalyzer,
        private val onArticleClick: (Article) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {

        private val imgArticle: ImageView = itemView.findViewById(R.id.imgArticle)
        private val tvTitle: TextView = itemView.findViewById(R.id.tvArticleTitle)
        private val tvDescription: TextView = itemView.findViewById(R.id.tvArticleDescription)
        private val tvSource: TextView = itemView.findViewById(R.id.tvArticleSource)
        private val tvSentiment: TextView = itemView.findViewById(R.id.tvSentiment)

        fun bind(article: Article) {
            tvTitle.text = article.title ?: "No title"
            tvDescription.text = article.description ?: "No description"

            val sourceName = article.source?.name ?: "Unknown source"
            val publishedAt = article.publishedAt ?: ""
            tvSource.text = "$sourceName • $publishedAt"

            imgArticle.load(article.urlToImage) {
                crossfade(true)
                placeholder(android.R.drawable.ic_menu_report_image)
                error(android.R.drawable.ic_menu_report_image)
            }

            val sentiment = sentimentAnalyzer.analyze(
                article.title.orEmpty() + " " + article.description.orEmpty()
            )

            tvSentiment.text = sentiment.label
            tvSentiment.setBackgroundColor(sentiment.color)

            itemView.setOnClickListener {
                onArticleClick(article)
            }
        }
    }

    companion object {
        private val ARTICLE_DIFF = object : DiffUtil.ItemCallback<Article>() {
            override fun areItemsTheSame(oldItem: Article, newItem: Article): Boolean {
                return oldItem.url == newItem.url
            }

            override fun areContentsTheSame(oldItem: Article, newItem: Article): Boolean {
                return oldItem == newItem
            }
        }
    }
}