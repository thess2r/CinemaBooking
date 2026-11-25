package com.example.cinemabooking.data.model



data class OnlineMovie(
    val id: String,
    val title: String,
    val description: String,
    val releaseDate: String,
    val runningTime: String,
    val image: String?
)