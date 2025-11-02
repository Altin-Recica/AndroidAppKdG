package com.example.groeiproject

import android.content.ContentValues
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeveloperListScreen(navController: NavHostController, manager: Manager) {
    val developers = manager.readAllDevelopers()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.developers))},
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
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.surface)
                .fillMaxSize()
        ) {
            LazyColumn {
                items(developers) { developer ->
                    DeveloperCard(developer) {
                        navController.navigate("developerDetails/${developer.id}")
                    }
                }
            }
        }
        (IconButton(onClick = {
            navController.navigate("settingsScreen")
        }) {
            Icon(
                Icons.Default.Settings,
                contentDescription = "Settings",
                tint = MaterialTheme.colorScheme.onPrimary
            )
        })
    }
}


@OptIn(ExperimentalCoilApi::class)
@Composable
fun DeveloperCard(developer: Developer, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable { onClick() },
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
                painter = rememberImagePainter(developer.logo),
                contentDescription = stringResource(R.string.location_edit),
                modifier = Modifier.size(50.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(developer.name, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = MaterialTheme.colorScheme.onSurface)
                Text(developer.location, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}
@Composable
fun ArtSpace(
    developer: Developer,
    games: List<Game>,
    onEditLocationClick: () -> Unit,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
    onGamesClick: () -> Unit,
    navController: NavHostController
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {
        NavBar(title = developer.name, navController = navController)
        DeveloperLogo(developer = developer)
        DeveloperDetails(
            developer = developer,
            games = games,
            onEditLocationClick = onEditLocationClick
        )
        NavigationButtons(
            onGamesClick = onGamesClick,
            onPreviousClick = onPreviousClick,
            onNextClick = onNextClick
        )
    }
}

@Composable
fun DeveloperDetailsScreen(navController: NavHostController, developerId: Int, manager: Manager) {
    var showGamesList by remember { mutableStateOf(false) }
    val developers = manager.readAllDevelopers()
    val developerIds = developers.map { it.id }
    val currentIndex = remember { mutableIntStateOf(developerIds.indexOf(developerId)) }

    if (showGamesList) {
        GamesListScreen(
            developerId,
            onBack = { showGamesList = false },
            manager = manager,
            navController = navController
        )
    } else {
        ArtSpace(
            developer = developers[currentIndex.intValue],
            games = manager.readAllGames().filter { it.developerId == currentIndex.intValue + 1 },
            onEditLocationClick = {
                navController.navigate("editLocation/${currentIndex.intValue + 1}")
                Log.i(ContentValues.TAG, "Edit location button pressed!")
            },
            onNextClick = {
                if (currentIndex.intValue < developers.size - 1) {
                    currentIndex.intValue++
                }
            },
            onPreviousClick = {
                if (currentIndex.intValue > 0) {
                    currentIndex.intValue--
                }
            },
            onGamesClick = {
                navController.navigate("gamesList/${currentIndex.intValue + 1}")
                Log.i(ContentValues.TAG, "Games button pressed!")
            },
            navController = navController
        )
    }
}

@OptIn(ExperimentalCoilApi::class)
@Composable
fun DeveloperLogo(developer: Developer) {
    Box(
        modifier = Modifier
            .padding(top = 10.dp, bottom = 60.dp)
            .clip(RoundedCornerShape(40.dp))
            .background(MaterialTheme.colorScheme.primaryContainer)
    ) {
        Image(
            painter = rememberImagePainter(developer.logo),
            contentDescription = "Developer Logo",
            modifier = Modifier
                .size(300.dp)
                .background(MaterialTheme.colorScheme.primaryContainer)
                .padding(20.dp)
                .border(2.dp, MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(10.dp))
        )
    }
}

@Composable
fun DeveloperDetails(
    developer: Developer,
    games: List<Game>,
    onEditLocationClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(30.dp))
            .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(30.dp))
            .padding(10.dp)
    ) {
        Column {
            Text(
                text = "${stringResource(R.string.dev_name)} ${developer.name}",
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 4.dp),
                fontSize = 25.sp,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "${stringResource(R.string.dev_founded)} ${developer.founded}",
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 4.dp),
                fontSize = 25.sp,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "${stringResource(R.string.dev_founder)} ${developer.founder}",
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 4.dp),
                fontSize = 25.sp,
                color = MaterialTheme.colorScheme.onBackground
            )
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${stringResource(R.string.dev_location)} ${developer.location}",
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 4.dp),
                    fontSize = 25.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "  [${stringResource(R.string.location_edit)}]",
                    style = TextStyle(
                        fontWeight = FontWeight.Bold,
                        color = Color.Blue,
                        fontSize = 20.sp
                    ),
                    modifier = Modifier
                        .padding(bottom = 5.dp)
                        .clickable { onEditLocationClick() }
                )
            }
            Text(
                "${stringResource(R.string.dev_amount_of_games)} ${games.size}",
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 4.dp),
                fontSize = 25.sp,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
    }
}

@Composable
fun EditLocationScreen(
    navController: NavHostController,
    developerId: Int,
    manager: Manager
) {
    var newLocation by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.new_location),
            fontSize = 30.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(16.dp))
        TextField(
            value = newLocation,
            onValueChange = { newLocation = it },
            textStyle = TextStyle(color = MaterialTheme.colorScheme.onSurface),
            label = {
                Text(
                    text = stringResource(R.string.enter_new_location),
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
                    Log.i(ContentValues.TAG, "Edit location cancel button pressed!")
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
                    manager.updateDeveloperLocation(developerId, newLocation)
                    navController.navigate("developerDetails/$developerId") {
                        popUpTo("developerDetails/$developerId") { inclusive = true }
                    }
                    Log.i(ContentValues.TAG, "Edit location confirm button pressed!")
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


@Composable
fun NavigationButtons(
    onGamesClick: () -> Unit,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit
) {
    Box(
        modifier = Modifier.padding(top = 50.dp, bottom = 10.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.Center
        ) {
            Button(
                onClick = onPreviousClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .padding(end = 16.dp)
            ) {
                Text(
                    stringResource(R.string.previous),
                    style = TextStyle(fontWeight = FontWeight.Bold),
                    fontSize = 40.sp
                )
            }
            Button(
                onClick = onNextClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier.padding(end = 16.dp)
            ) {
                Text(
                    stringResource(R.string.next),
                    style = TextStyle(fontWeight = FontWeight.Bold),
                    fontSize = 40.sp
                )
            }
        }
    }
    Button(
        onClick = onGamesClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ),
        modifier = Modifier.padding(top = 10.dp, bottom = 10.dp)
    ) {
        Text(
            stringResource(R.string.games),
            style = TextStyle(fontWeight = FontWeight.Bold),
            fontSize = 40.sp
        )
    }
}