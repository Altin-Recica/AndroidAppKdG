package com.example.groeiproject

import android.annotation.SuppressLint
import android.content.ContentValues
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.ExposedDropdownMenuDefaults.TrailingIcon
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil.annotation.ExperimentalCoilApi
import coil.compose.rememberImagePainter
import com.example.groeiproject.model.Developer
import com.example.groeiproject.model.Game
import com.example.groeiproject.model.Manager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GamesListScreen(
    developerId: Int,
    manager: Manager,
    onBack: () -> Unit,
    navController: NavHostController
) {
    val games = remember { manager.readAllGames().filter { it.developerId == developerId } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface),
    ) {

        TopAppBar(
            title = {
                Text(
                    stringResource(R.string.games),
                    color = MaterialTheme.colorScheme.onPrimary
                )
            },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.back),
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            },
            actions = {
                IconButton(onClick = {
                    navController.navigate("addGame/${developerId}")
                }) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add Game",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
                IconButton(onClick = {
                    navController.navigate("settingsScreen")
                }) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Settings",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            },
            colors = TopAppBarDefaults.mediumTopAppBarColors(
                containerColor = MaterialTheme.colorScheme.primary,
                titleContentColor = MaterialTheme.colorScheme.onPrimary,
                navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                actionIconContentColor = MaterialTheme.colorScheme.onPrimary
            )

        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .background(MaterialTheme.colorScheme.surface),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(games) { game ->
                GameCard(
                    game = game,
                    navController = navController,
                    onDelete = { manager.deleteGame(game.id.toInt()) },
                    onEditTitle = {
                        navController.navigate("editGameTitle/${game.id}")
                    },
                    developerId = developerId
                )
            }
        }
    }
}


@OptIn(ExperimentalCoilApi::class)
@Composable
fun GameCard(
    game: Game,
    navController: NavHostController,
    onDelete: () -> Unit,
    onEditTitle: () -> Unit, // New callback for editing the title
    developerId: Int
) {
    var showDialog by remember { mutableStateOf(false) }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text(stringResource(R.string.are_you_sure)) },
            text = { Text(stringResource(R.string.delete_confirmation)) },
            confirmButton = {
                Button(
                    onClick = {
                        onDelete()
                        showDialog = false
                        navController.popBackStack()
                        navController.navigate("gamesList/$developerId")
                        Log.i(ContentValues.TAG, "Game delete confirmed!")
                    }
                ) {
                    Text(stringResource(R.string.confirm))
                }
            },
            dismissButton = {
                Button(
                    onClick = {
                        showDialog = false
                        Log.i(ContentValues.TAG, "Game delete denied!")
                    }
                ) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.outline,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(16.dp)
        ) {
            Image(
                painter = rememberImagePainter(game.logo),
                contentDescription = stringResource(R.string.game_logo),
                modifier = Modifier.size(100.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            val displayedTitle =
                if (game.title.length > 21) "${game.title.take(21)}..." else game.title
            Text(
                text = displayedTitle,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                maxLines = 1,
                modifier = Modifier.clickable(onClick = onEditTitle)
            )
            Spacer(modifier = Modifier.weight(1f))
            IconButton(onClick = {
                showDialog = true
                Log.i(ContentValues.TAG, "Delete button pressed!")
            }) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = stringResource(R.string.delete_game)
                )
            }
        }
    }
}

@Composable
fun EditGameTitleScreen(navController: NavHostController, manager: Manager, index: Int) {
    var newTitle by remember { mutableStateOf("") }
    NavBar(title = "Add Game", navController = navController)
    Column(
        modifier =
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TextField(
            value = newTitle,
            onValueChange = { newTitle = it },
            textStyle = TextStyle(color = MaterialTheme.colorScheme.onSurface),
            label = {
                Text(
                    text = stringResource(R.string.enter_new_title),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        )
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            horizontalArrangement = Arrangement.Center
        ) {
            Button(
                onClick = {
                    navController.popBackStack()
                    Log.i(ContentValues.TAG, "Game edit cancelled!")
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier.padding(end = 8.dp)
            ) {
                Text(stringResource(R.string.cancel))
            }
            Button(
                onClick = {
                    manager.updateGameTitle(index, newTitle)
                    navController.popBackStack()
                    Log.i(ContentValues.TAG, "Game edit confirmed!")
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(stringResource(R.string.save))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun AddGame(navController: NavHostController, manager: Manager, index: Int) {
    var title by remember { mutableStateOf("") }
    var releaseDate by remember { mutableStateOf("") }
    var multiplayer by remember { mutableStateOf(false) }
    var rating by remember { mutableDoubleStateOf(0.0) }
    var platforms by remember { mutableStateOf("") }
    var logo by remember { mutableStateOf("") }
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(R.string.addGame),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        navController.popBackStack()
                    } ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                },
                actions = {
                    IconButton(onClick = {
                        navController.navigate("settingsScreen")
                    }) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.mediumTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 90.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                TextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(stringResource(R.string.title)) },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )

                TextField(
                    value = releaseDate,
                    onValueChange = { releaseDate = it },
                    label = { Text(stringResource(R.string.releaseDate)) },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )

                Row(modifier = Modifier.align(Alignment.CenterHorizontally)) {
                    Text(
                        text = stringResource(R.string.multiplayer),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(top = 12.dp, end = 10.dp)
                    )
                    Switch(
                        checked = multiplayer,
                        onCheckedChange = { multiplayer = it }

                    )
                }

                TextField(
                    value = rating.toString(),
                    onValueChange = { rating = it.toDoubleOrNull() ?: 0.0 },
                    label = { Text(stringResource(R.string.rating)) },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )

                TextField(
                    value = platforms,
                    onValueChange = { platforms = it },
                    label = { Text(stringResource(R.string.platfroms)) },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )

                TextField(
                    value = logo,
                    onValueChange = { logo = it },
                    label = { Text("Logo URL") },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )

                Button(
                    onClick = {
                        val platformList = platforms.split(";").map { it.trim() }
                        val gameLogo =
                            logo.ifBlank { "https://developers.elementor.com/docs/assets/img/elementor-placeholder-image.png" }
                        val newGame = Game(
                            id = (manager.readAllGames().size + 1).toString(),
                            title = title,
                            developerId = index,
                            releaseDate = releaseDate,
                            multiplayer = multiplayer,
                            rating = rating.coerceIn(0.0, 5.0),
                            platforms = platformList,
                            logo = gameLogo
                        )
                        manager.createGame(newGame)
                        navController.popBackStack()
                    },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text(stringResource(R.string.addGame))
                }
            }
        }
    }
}