package com.example.groeiproject

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.rememberNavController
import com.example.groeiproject.data.DeveloperApiService
import com.example.groeiproject.data.GameApiService
import com.example.groeiproject.model.Manager
import com.example.groeiproject.ui.theme.GroeiprojectTheme
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            App()
        }
    }
}

@Composable
fun App() {
    val retrofit = Retrofit.Builder()
        .baseUrl("http://10.0.2.2:3000/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val devApiService = retrofit.create(DeveloperApiService::class.java)
    val gameApiService = retrofit.create(GameApiService::class.java)

    val navController = rememberNavController()
    val context = LocalContext.current
    val sharedPreferences = androidx.preference.PreferenceManager.getDefaultSharedPreferences(context)
    val selectedLanguage = sharedPreferences.getString("language", "en") ?: "en"
    updateLocale(context, selectedLanguage)
    val appearance = sharedPreferences.getBoolean("dark_mode", true)
    GroeiprojectTheme(
        content = {
            MainScreen(
                navController,
                Manager(devApiService, gameApiService),
                sharedPreferences
            )
        },
        darkMode = appearance
    )

}




@Preview(showBackground = true)
@Composable
fun AppPreview() {
    // Preview content
}