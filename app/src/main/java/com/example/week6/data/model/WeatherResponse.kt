package com.example.week6.data.model

import com.google.gson.annotations.SerializedName

data class WeatherResponse(
    @SerializedName("location")
    val location: Location,

    @SerializedName("current")
    val current: Current
)

data class Location(
    @SerializedName("name")
    val name: String,

    @SerializedName("region")
    val region: String,

    @SerializedName("country")
    val country: String
)

data class Current(
    @SerializedName("temp_c")
    val tempC: Double,

    @SerializedName("condition")
    val condition: Condition,

    @SerializedName("wind_kph")
    val windKph: Double,

    @SerializedName("humidity")
    val humidity: Int,

    @SerializedName("feelslike_c")
    val feelslikeC: Double
)

data class Condition(
    @SerializedName("text")
    val text: String
)