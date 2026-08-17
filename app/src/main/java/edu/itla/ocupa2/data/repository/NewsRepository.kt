package edu.itla.ocupa2.data.repository

import edu.itla.ocupa2.data.remote.NewsService
import edu.itla.ocupa2.data.remote.dto.NewsItem

sealed class NewsResult {
    data class Success(val items: List<NewsItem>) : NewsResult()
    data class Error(val message: String) : NewsResult()
}

class NewsRepository(private val newsService: NewsService) {

    suspend fun getNews(): NewsResult {
        return try {
            val response = newsService.getNews()
            val items = response.body()?.data
            if (response.isSuccessful && items != null) {
                NewsResult.Success(items)
            } else {
                NewsResult.Error("No se pudieron cargar las noticias (${response.code()})")
            }
        } catch (e: Exception) {
            NewsResult.Error("Error de conexión: ${e.localizedMessage}")
        }
    }
}