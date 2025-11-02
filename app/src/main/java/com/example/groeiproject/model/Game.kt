package com.example.groeiproject.model

data class Game(
    var id: String,
    var title: String,
    var developerId: Int,
    var releaseDate: String,
    var multiplayer: Boolean,
    var rating: Double,
    var platforms: List<String>,
    val logo : String
)
