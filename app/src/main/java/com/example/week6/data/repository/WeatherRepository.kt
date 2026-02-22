package com.example.week6.data.repository

import com.example.week6.BuildConfig
import com.example.week6.data.local.WeatherDao
import com.example.week6.data.local.WeatherEntity
import com.example.week6.data.remote.RetrofitInstance
import kotlinx.coroutines.flow.Flow

class WeatherRepository(private val weatherDao: WeatherDao) {

    // Cache timeout: 30 minutes
    private val CACHE_TIMEOUT = 30 * 60 * 1000L

    /**
     * Get weather with Room caching:
     * 1. Check Room database for cached data
     * 2. If cache is fresh (<30 min), return cached data
     * 3. If cache is stale or missing, fetch from API and update Room
     */
    suspend fun getWeather(city: String): Result<Pair<WeatherEntity, Boolean>> {
        return try {
            // Check Room database first
            val cachedWeather = weatherDao.getWeatherByCity(city)
            val now = System.currentTimeMillis()

            if (cachedWeather != null && (now - cachedWeather.timestamp) < CACHE_TIMEOUT) {
                // Cache HIT - data is fresh
                Result.success(Pair(cachedWeather, true))
            } else {
                // Cache MISS - fetch from API
                val response = RetrofitInstance.api.getCurrentWeather(
                    city = city,
                    apiKey = BuildConfig.API_KEY
                )

                // Convert API response to Room entity
                val weatherEntity = WeatherEntity(
                    cityName = response.location.name,
                    temperature = response.current.tempC,
                    condition = response.current.condition.text,
                    humidity = response.current.humidity,
                    windSpeed = response.current.windKph,
                    feelsLike = response.current.feelslikeC,
                    timestamp = now
                )

                // Save to Room database
                weatherDao.insertWeather(weatherEntity)

                Result.success(Pair(weatherEntity, false))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Get all cached weather from Room (as Flow for reactive updates)
     */
    fun getAllWeather(): Flow<List<WeatherEntity>> {
        return weatherDao.getAllWeather()
    }

    /**
     * Delete specific city from Room
     */
    suspend fun deleteWeather(cityName: String) {
        weatherDao.deleteWeather(cityName)
    }

    /**
     * Clear all cached weather from Room
     */
    suspend fun clearAllWeather() {
        weatherDao.deleteAllWeather()
    }
}