@file:Suppress("DEPRECATION")

package com.example.groeiproject

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.groeiproject.model.Manager
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NavBar(navController: NavHostController, title: String, onBack: (() -> Unit)? = null) {
    TopAppBar(
        title = { Text(title, color = MaterialTheme.colorScheme.onPrimary) },
        navigationIcon = {
            @Suppress("UNCHECKED_CAST")
            IconButton(onClick = onBack ?: {
                navController.popBackStack()
                Log.i("TopBar", "Back button pressed!")
            } as () -> Unit) {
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

@Composable
fun SettingsScreen(navController: NavHostController, sharedPreferences: SharedPreferences) {
    val context = LocalContext.current
    var selectedLanguage by remember {
        mutableStateOf(sharedPreferences.getString("language", "en") ?: "en")
    }
    var isDarkMode by remember { mutableStateOf(sharedPreferences.getBoolean("dark_mode", false)) }
    var save: String = stringResource(R.string.save)

    Column {
        NavBar(
            title = stringResource(R.string.settings),
            onBack = {
                navController.popBackStack()
            },
            navController = navController
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface)
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Text(
                    text = stringResource(R.string.language),
                    style = TextStyle(fontWeight = FontWeight.Bold, fontSize = 18.sp),
                    modifier = Modifier.padding(bottom = 8.dp),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.padding(end = 10.dp)) {
                        Text(
                            stringResource(R.string.english),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Column {
                        Switch(
                            checked = selectedLanguage != "en",
                            onCheckedChange = {
                                selectedLanguage = if (it) "nl" else "en"
                                sharedPreferences.edit().putString("language", selectedLanguage).apply()
                                updateLocale(context, selectedLanguage)
                            }
                        )
                    }
                    Box(modifier = Modifier.padding(start = 10.dp)) {
                        Text(
                            stringResource(R.string.dutch),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = stringResource(R.string.appearance),
                    style = TextStyle(fontWeight = FontWeight.Bold, fontSize = 18.sp),
                    modifier = Modifier.padding(bottom = 8.dp),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.padding(end = 10.dp)) {
                        Text(
                            stringResource(R.string.light_mode),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Column {
                        Switch(
                            checked = isDarkMode,
                            onCheckedChange = { newMode ->
                                isDarkMode = newMode
                                sharedPreferences.edit().putBoolean("dark_mode", isDarkMode).apply()
                                val intent = Intent(context, MainActivity::class.java)
                                context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK))
                            }
                        )
                    }
                    Box(modifier = Modifier.padding(start = 10.dp)) {
                        Text(
                            stringResource(R.string.dark_mode),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

fun updateLocale(context: Context, language: String) {
    val locale = Locale(language)
    Locale.setDefault(locale)
    val config = context.resources.configuration
    config.setLocale(locale)
    context.createConfigurationContext(config)
    context.resources.updateConfiguration(config, context.resources.displayMetrics)
}

@Composable
fun MainScreen(
    navController: NavHostController,
    manager: Manager,
    sharedPreferences: SharedPreferences
) {
    NavHost(navController, startDestination = "developerList") {
        composable("developerList") {
            DeveloperListScreen(navController, manager)
        }
        composable("developerDetails/{developerId}") { backStackEntry ->
            val developerId = backStackEntry.arguments?.getString("developerId")?.toIntOrNull()
            developerId?.let {
                DeveloperDetailsScreen(navController, it, manager)
            }
        }
        composable("editLocation/{developerId}") { backStackEntry ->
            val developerId = backStackEntry.arguments?.getString("developerId")?.toIntOrNull()
            if (developerId != null) {
                EditLocationScreen(navController, developerId, manager)
            }
        }
        composable("gamesList/{developerId}") { backStackEntry ->
            val developerId = backStackEntry.arguments?.getString("developerId")?.toIntOrNull()
            developerId?.let {
                GamesListScreen(
                    developerId = developerId,
                    onBack = { navController.popBackStack() },
                    manager = manager,
                    navController = navController
                )
            }
        }
        composable("editGameTitle/{index}") { backStackEntry ->
            val index = backStackEntry.arguments?.getString("index")?.toIntOrNull()
            index?.let {
                EditGameTitleScreen(
                    navController = navController,
                    manager = manager,
                    index = it
                )
            }
        }
        composable("settingsScreen") {
            SettingsScreen(navController, sharedPreferences)
        }
        composable("addGame/{index}") { backStackEntry ->
            val index = backStackEntry.arguments?.getString("index")?.toIntOrNull()
            index?.let {
                AddGame(
                    navController,
                    manager,
                    index)
            }
        }
    }
}