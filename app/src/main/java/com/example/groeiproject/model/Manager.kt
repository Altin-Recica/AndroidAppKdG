package com.example.groeiproject.model

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.groeiproject.data.DeveloperApiService
import com.example.groeiproject.data.GameApiService
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class Manager(
    private val developerApiService: DeveloperApiService,
    private val gameApiService: GameApiService
) : ViewModel() {

    fun readAllDevelopers(): List<Developer> {
        Log.i(TAG, "List of developers requested!")
        return runBlocking {
            developerApiService.getDevelopers()
        }
    }

    fun readAllGames(): List<Game> {
        Log.i(TAG, "List of games requested!")
        return runBlocking {
            gameApiService.getGames()
        }
    }

    fun readDeveloperById(id: Int): Developer? {
        Log.i(TAG, "Developer with ID $id requested!")
        return runBlocking {
            developerApiService.getDevelopers().find { developer -> developer.id == id }
        }
    }

    fun readGameById(id: Int): Game? {
        return runBlocking {
            gameApiService.getGames().find { game -> game.id == id.toString() }
        }
    }

    fun createDeveloper(developer: Developer) {
        runBlocking {
            developerApiService.addDevelopers(developer)
        }
    }

    fun createGame(game: Game) {
        runBlocking {
            gameApiService.addGames(game)
        }
    }

    fun updateDeveloperId(id: Int, newId: Int) {
        runBlocking {
            val developer = developerApiService.getDevelopers().find { developer -> developer.id == id }
            developer?.let { dev ->
                dev.id = newId
                developerApiService.setDevelopers(id.toString(), dev)
            }
        }
    }

    fun updateDeveloperName(id: Int, newName: String) {
        runBlocking {
            val developer = developerApiService.getDevelopers().find { developer -> developer.id == id }
            developer?.let { dev ->
                dev.name = newName
                developerApiService.setDevelopers(id.toString(), dev)
            }
        }
    }

    fun updateDeveloperFounded(id: Int, newFounded: String) {
        runBlocking {
            val developer = developerApiService.getDevelopers().find { developer -> developer.id == id }
            developer?.let { dev ->
                dev.founded = newFounded
                developerApiService.setDevelopers(id.toString(), dev)
            }
        }
    }

    fun updateDeveloperFounder(id: Int, newFounder: String) {
        runBlocking {
            val developer = developerApiService.getDevelopers().find { developer -> developer.id == id }
            developer?.let { dev ->
                dev.founder = newFounder
                developerApiService.setDevelopers(id.toString(), dev)
            }
        }
    }

    fun updateDeveloperLocation(id: Int, newLocation: String) {
        runBlocking {
            val developer = developerApiService.getDevelopers().find { developer -> developer.id == id }
            developer?.let { dev ->
                Log.i(TAG, "Location of ${dev.name} updated!")
                dev.location = newLocation
                developerApiService.setDevelopers(id.toString(), dev)
            }
        }
    }

    fun updateDeveloperPopularGames(id: Int, newPopularGames: List<String>) {
        runBlocking {
            val developer = developerApiService.getDevelopers().find { developer -> developer.id == id }
            developer?.let { dev ->
                dev.popularGames = newPopularGames
                developerApiService.setDevelopers(id.toString(), dev)
            }
        }
    }

    fun updateGameId(id: Int, newId: Int) {
        runBlocking {
            val game = gameApiService.getGames().find { game -> game.id == id.toString() }
            game?.let { g ->
                g.id = newId.toString()
                gameApiService.setGames(id.toString(), g)
            }
        }
    }

    fun updateGameTitle(id: Int, newTitle: String) {
        runBlocking {
            val game = gameApiService.getGames().find { game -> game.id == id.toString() }
            game?.let { g ->
                Log.i(TAG, "Title of ${g.title} updated!")
                g.title = newTitle
                gameApiService.setGames(id.toString(), g)
            }
        }
    }

    fun updateGameDeveloperId(id: Int, newDeveloperId: Int) {
        runBlocking {
            val game = gameApiService.getGames().find { game -> game.id == id.toString() }
            game?.let { g ->
                g.developerId = newDeveloperId
                gameApiService.setGames(id.toString(), g)
            }
        }
    }

    fun updateGameReleaseDate(id: Int, newReleaseDate: String) {
        runBlocking {
            val game = gameApiService.getGames().find { game -> game.id == id.toString() }
            game?.let { g ->
                g.releaseDate = newReleaseDate
                gameApiService.setGames(id.toString(), g)
            }
        }
    }

    fun updateGameMultiplayer(id: Int, newMultiplayer: Boolean) {
        runBlocking {
            val game = gameApiService.getGames().find { game -> game.id == id.toString() }
            game?.let { g ->
                g.multiplayer = newMultiplayer
                gameApiService.setGames(id.toString(), g)
            }
        }
    }

    fun updateGameRating(id: Int, newRating: Double) {
        runBlocking {
            val game = gameApiService.getGames().find { game -> game.id == id.toString() }
            game?.let { g ->
                g.rating = newRating
                gameApiService.setGames(id.toString(), g)
            }
        }
    }

    fun updateGamePlatforms(id: Int, newPlatforms: List<String>) {
        runBlocking {
            val game = gameApiService.getGames().find { game -> game.id == id.toString() }
            game?.let { g ->
                g.platforms = newPlatforms
                gameApiService.setGames(id.toString(), g)
            }
        }
    }

    fun deleteDeveloper(id: Int) {
        runBlocking {
            developerApiService.deleteDevelopers(id.toString())
        }
    }

    fun deleteGame(id: Int) {
        runBlocking {
            gameApiService.deleteGame(id.toString())
        }
    }

    companion object {
        const val TAG = "Manager"
    }
}