package com.example.bottomnav

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.bottomnav.screens.HomeScreen
import com.example.bottomnav.screens.NotificationScreen
import com.example.bottomnav.screens.ProfileScreen
import com.example.bottomnav.screens.SettingsScreen
import com.example.bottomnav.screens.UbicationScreen
import android.provider.MediaStore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import org.w3c.dom.Text
import androidx.compose.runtime.saveable.rememberSaveable


data class NavItem(
    val title: String,
    val icon: ImageVector
)

@Composable
fun MainScreen() {
    val context = LocalContext.current

    val navItems = listOf(
        NavItem(stringResource(R.string.home_screen), Icons.Default.Home),
        NavItem(stringResource(R.string.notification_screen), Icons.Default.Notifications),
        NavItem(stringResource(R.string.settings_screen), Icons.Default.Settings),
        NavItem(stringResource(R.string.profile_screen), Icons.Default.Person),
        NavItem(stringResource(R.string.ubication_screen), Icons.Default.LocationOn)
    )

    var selectedIndex by rememberSaveable { mutableStateOf(0) }
    var fabExpanded by rememberSaveable { mutableStateOf(false) }

    // Ubication screen (index 4) hides bottom nav
    val showBottomBar = selectedIndex != 4

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            AnimatedVisibility(
                visible = showBottomBar,
                enter = slideInVertically(initialOffsetY = { it }),
                exit = slideOutVertically(targetOffsetY = { it })
            ) {
                NavigationBar {
                    navItems.forEachIndexed { index, item ->
                        NavigationBarItem(
                            selected = selectedIndex == index,
                            onClick = { selectedIndex = index },
                            icon = {
                                Icon(imageVector = item.icon, contentDescription = item.title)
                            },
                            label = { Text(text = item.title) }
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            Column(horizontalAlignment = Alignment.End) {
                // Mini FAB actions (expanded)
                AnimatedVisibility(visible = fabExpanded) {
                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Action 1: Share
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                stringResource(R.string.fab_share),
                                style = MaterialTheme.typography.labelLarge
                            )
                            SmallFloatingActionButton(onClick = {
                                fabExpanded = false
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, "Check out this awesome app!")
                                    putExtra(Intent.EXTRA_SUBJECT, "BottomNav App")
                                }
                                context.startActivity(
                                    Intent.createChooser(shareIntent, "Share via")
                                )
                            }) {
                                Icon(Icons.Default.Share, contentDescription = "Share")
                            }
                        }

                        // Action 2: Change language (opens language settings)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                stringResource(R.string.fab_language),
                                style = MaterialTheme.typography.labelLarge
                            )
                            SmallFloatingActionButton(onClick = {
                                fabExpanded = false
                                val intent = Intent(Intent.ACTION_VIEW).apply {
                                    data = Uri.parse("https://translate.google.com")
                                }
                                context.startActivity(intent)
                            }) {
                                Icon(Icons.Default.Language, contentDescription = "Language")
                            }
                        }

                        // Action 3: Camera
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                stringResource(R.string.fab_camera),
                                style = MaterialTheme.typography.labelLarge
                            )
                            SmallFloatingActionButton(onClick = {
                                fabExpanded = false
                                val cameraIntent =
                                    Intent(MediaStore.ACTION_IMAGE_CAPTURE)
                                context.startActivity(cameraIntent)
                            }) {
                                Icon(Icons.Default.CameraAlt, contentDescription = "Camera")
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                    }
                }

                // Main FAB
                FloatingActionButton(onClick = { fabExpanded = !fabExpanded }) {
                    Icon(
                        imageVector = if (fabExpanded) Icons.Default.Close else Icons.Default.Add,
                        contentDescription = "FAB"
                    )
                }
            }
        }
    ) { innerPadding ->
        ContentScreen(
            modifier = Modifier.padding(innerPadding),
            selectedIndex = selectedIndex,
            onBack = { selectedIndex = 0 }  // regresa al Home
        )
    }
}

@Composable
fun ContentScreen(modifier: Modifier = Modifier, selectedIndex: Int, onBack: () -> Unit) {
    when (selectedIndex) {
        0 -> HomeScreen(modifier)
        1 -> NotificationScreen(modifier)
        2 -> SettingsScreen(modifier)
        3 -> ProfileScreen(modifier)
        4 -> UbicationScreen(modifier, onBack = onBack)
    }
}

