package com.example.groeiproject.model

data class Developer(
    var id: Int,
    var name: String,
    var founded: String,
    var founder: String,
    var location: String,
    val logo: String,
    var popularGames: List<String>
)