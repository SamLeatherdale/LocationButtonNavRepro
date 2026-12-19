package com.example.locationbuttonnavrepro

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.locationbutton.compose.LocationButton
import androidx.core.locationbutton.compose.LocationButtonTextType
import androidx.core.view.WindowCompat
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

private const val TAG = "LocationButtonRepro"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.enableEdgeToEdge(window)

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .safeDrawingPadding(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    ReproApp()
                }
            }
        }
    }
}

@Composable
private fun ReproApp() {
    val navController = rememberNavController()

    // Uses NavHost's default transitions with no workaround.
    NavHost(
        navController = navController,
        startDestination = "home",
    ) {
        composable("home") {
            HomeScreen(onOpenPicker = { navController.navigate("picker") })
        }
        composable("picker") {
            PickerScreen(onPopBack = { navController.popBackStack() })
        }
    }
}

@Composable
private fun HomeScreen(onOpenPicker: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "LocationButton NavHost Repro",
            style = MaterialTheme.typography.headlineSmall,
        )
        Text(
            text = "Open the second screen, then tap Back / Pop back. The FilledIconButton fades out with the screen, while LocationButton stays at 100% opacity on top until the transition finishes.",
            style = MaterialTheme.typography.bodyMedium,
        )
        Button(onClick = onOpenPicker) {
            Text(text = "Open second screen")
        }
    }
}

@Composable
private fun PickerScreen(onPopBack: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LocationButton(
                    modifier = Modifier.size(48.dp),
                    backgroundColor = MaterialTheme.colorScheme.primary,
                    iconTint = MaterialTheme.colorScheme.onPrimary,
                    textType = LocationButtonTextType.None,
                    cornerRadius = 24.dp,
                    pressedCornerRadius = 16.dp,
                    clickablePadding = PaddingValues(4.dp),
                    onError = { error -> Log.e(TAG, "onError", error) },
                    onPermissionResult = { isGranted ->
                        Log.i(TAG, "onPermissionResult: isGranted=$isGranted")
                    },
                )
                FilledIconButton(onClick = { Log.i(TAG, "Comparison button clicked") }) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Comparison button",
                    )
                }
            }
            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = onPopBack,
            ) {
                Text(text = "Pop back")
            }
            Text(
                text = "Expected: LocationButton and FilledIconButton fade out together.\nActual (API 37): FilledIconButton fades out normally while LocationButton stays opaque on top until NavHost's exit transition finishes.",
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}
