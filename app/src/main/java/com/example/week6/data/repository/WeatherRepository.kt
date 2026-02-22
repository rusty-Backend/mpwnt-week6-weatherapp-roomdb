package com.example.week6.data.repository

import com.example.week6.BuildConfig
import com.example.week6.data.local.WeatherDao
import com.example.week6.data.local.WeatherEntity
import com.example.week6.data.remote.RetrofitInstance
import kotlinx.coroutines.flow.Flow

class WeatherRepository(private val weatherDao: WeatherDao) {

    private val CACHE_TIMEOUT = 30 * 60 * 1000L

    suspend fun getWeather(city: String): Result<Pair<WeatherEntity, Boolean>> {
        return try {
            val cachedWeather = weatherDao.getWeatherByCity(city)
            val now = System.currentTimeMillis()

            if (cachedWeather != null && (now - cachedWeather.timestamp) < CACHE_TIMEOUT) {
                Result.success(Pair(cachedWeather, true))
            } else {
                val response = RetrofitInstance.api.getCurrentWeather(
                    city = city,
                    apiKey = BuildConfig.API_KEY
                )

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


    fun getAllWeather(): Flow<List<WeatherEntity>> {
        return weatherDao.getAllWeather()
    }


    suspend fun deleteWeather(cityName: String) {
        weatherDao.deleteWeather(cityName)
    }


    suspend fun clearAllWeather() {
        weatherDao.deleteAllWeather()
    }
}