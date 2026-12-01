package com.yo.heartcards

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yo.heartcards.data.ContentRepository
import com.yo.heartcards.data.LocalStorage
import com.yo.heartcards.model.*
import com.yo.heartcards.ui.screens.*
import com.yo.heartcards.ui.theme.*
import kotlinx.coroutines.launch

sealed class AppRoute {
    data object MainTabs : AppRoute()
    data object AddDetails : AppRoute()
    data object Customize : AppRoute()
    data object InteractivePlayer : AppRoute()
    data object History : AppRoute()
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            YOHeartTheme {
                YOAppRoot()
            }
        }
    }
}

@Composable
fun YOAppRoot() {
    val context = LocalContext.current
    val storage = remember { LocalStorage(context) }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    var currentRoute by remember { mutableStateOf<AppRoute>(AppRoute.MainTabs) }
    var selectedTab by remember { mutableIntStateOf(0) }
    var studioPrefill by remember { mutableStateOf<String?>(null) }

    var draftCard by remember {
        mutableStateOf(
            CardData(letterText = ContentRepository.templates.first().defaultLetter)
        )
    }
    var savedCards by remember { mutableStateOf(storage.getSavedCards()) }
    var favoriteIds by remember { mutableStateOf(storage.getFavoriteIds()) }
    var reminders by remember { mutableStateOf(storage.getReminders()) }

    BackHandler(enabled = currentRoute != AppRoute.MainTabs) {
        currentRoute = when (currentRoute) {
            AppRoute.InteractivePlayer -> AppRoute.Customize
            AppRoute.Customize -> AppRoute.AddDetails
            AppRoute.AddDetails, AppRoute.History -> AppRoute.MainTabs
            AppRoute.MainTabs -> AppRoute.MainTabs
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = currentRoute == AppRoute.MainTabs,
        drawerContent = {
            ModalDrawerSheet {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("YO ❤️", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = YoPinkPrimary)
                    Text("100% Free Romantic & Birthday Studio", fontSize = 12.sp, color = Color.Gray)
                }
                HorizontalDivider()
                NavigationDrawerItem(label = { Text("Home (13+ Templates)") }, selected = selectedTab == 0, onClick = {
                    selectedTab = 0; currentRoute = AppRoute.MainTabs; scope.launch { drawerState.close() }
                })
                NavigationDrawerItem(label = { Text("Poetry & Card Studio") }, selected = selectedTab == 1, onClick = {
                    selectedTab = 1; currentRoute = AppRoute.MainTabs; scope.launch { drawerState.close() }
                })
                NavigationDrawerItem(label = { Text("My Saved Cards (${savedCards.size})") }, selected = false, onClick = {
                    currentRoute = AppRoute.History; scope.launch { drawerState.close() }
                })
                NavigationDrawerItem(label = { Text("Music & Custom Songs") }, selected = selectedTab == 2, onClick = {
                    selectedTab = 2; currentRoute = AppRoute.MainTabs; scope.launch { drawerState.close() }
                })
                NavigationDrawerItem(label = { Text("Special Day Reminders") }, selected = selectedTab == 3, onClick = {
                    selectedTab = 3; currentRoute = AppRoute.MainTabs; scope.launch { drawerState.close() }
                })
            }
        }
    ) {
        when (currentRoute) {
            AppRoute.MainTabs -> {
                Scaffold(
                    bottomBar = {
                        NavigationBar(containerColor = Color.White) {
                            NavigationBarItem(
                                selected = selectedTab == 0,
                                onClick = { selectedTab = 0 },
                                icon = { Icon(Icons.Default.Home, null) },
                                label = { Text("Home") },
                                colors = NavigationBarItemDefaults.colors(selectedIconColor = YoPinkPrimary, indicatorColor = YoLightPinkPill)
                            )
                            NavigationBarItem(
                                selected = selectedTab == 1,
                                onClick = { selectedTab = 1 },
                                icon = { Icon(Icons.Default.AutoAwesome, null) },
                                label = { Text("Studio") },
                                colors = NavigationBarItemDefaults.colors(selectedIconColor = YoPinkPrimary, indicatorColor = YoLightPinkPill)
                            )
                            NavigationBarItem(
                                selected = selectedTab == 2,
                                onClick = { selectedTab = 2 },
                                icon = { Icon(Icons.Default.MusicNote, null) },
                                label = { Text("Music") },
                                colors = NavigationBarItemDefaults.colors(selectedIconColor = YoPinkPrimary, indicatorColor = YoLightPinkPill)
                            )
                            NavigationBarItem(
                                selected = selectedTab == 3,
                                onClick = { selectedTab = 3 },
                                icon = { Icon(Icons.Default.CalendarMonth, null) },
                                label = { Text("Reminders") },
                                colors = NavigationBarItemDefaults.colors(selectedIconColor = YoPinkPrimary, indicatorColor = YoLightPinkPill)
                            )
                        }
                    }
                ) { padding ->
                    Box(modifier = Modifier.padding(padding)) {
                        when (selectedTab) {
                            0 -> HomeScreen(
                                favoriteIds = favoriteIds,
                                onToggleFavorite = { favoriteIds = storage.toggleFavorite(it) },
                                onOpenMenu = { scope.launch { drawerState.open() } },
                                onOpenHistory = { currentRoute = AppRoute.History },
                                onStartCreate = { type, tpl ->
                                    draftCard = CardData(
                                        experienceType = type,
                                        themeStyle = tpl?.defaultTheme ?: CardThemeStyle.CUTE_AND_SWEET,
                                        letterText = tpl?.defaultLetter ?: ContentRepository.templates.first().defaultLetter
                                    )
                                    currentRoute = AppRoute.AddDetails
                                },
                                onOpenStudioWithWish = { wishText ->
                                    studioPrefill = wishText
                                    selectedTab = 1
                                }
                            )
                            1 -> WishesAndCardStudioScreen(
                                initialText = studioPrefill,
                                favoriteIds = favoriteIds,
                                onToggleFavorite = { favoriteIds = storage.toggleFavorite(it) }
                            )
                            2 -> MusicTabScreen()
                            3 -> RemindersTabScreen(
                                reminders = reminders,
                                onAddReminder = { item ->
                                    reminders = reminders + item
                                    storage.saveReminders(reminders)
                                },
                                onDeleteReminder = { id ->
                                    reminders = reminders.filterNot { it.id == id }
                                    storage.saveReminders(reminders)
                                }
                            )
                        }
                    }
                }
            }
            AppRoute.AddDetails -> AddDetailsScreen(
                draft = draftCard,
                onUpdateDraft = { draftCard = it },
                onBack = { currentRoute = AppRoute.MainTabs },
                onNext = { currentRoute = AppRoute.Customize }
            )
            AppRoute.Customize -> CustomizeScreen(
                draft = draftCard,
                onUpdateDraft = { draftCard = it },
                onBack = { currentRoute = AppRoute.AddDetails },
                onPreview = { currentRoute = AppRoute.InteractivePlayer }
            )
            AppRoute.InteractivePlayer -> InteractivePlayerScreen(
                card = draftCard,
                onUpdateTheme = { draftCard = draftCard.copy(themeStyle = it) },
                onSaveToHistory = { card ->
                    storage.saveCard(card)
                    savedCards = storage.getSavedCards()
                },
                onBack = { currentRoute = AppRoute.Customize }
            )
            AppRoute.History -> SavedHistoryScreen(
                savedCards = savedCards,
                onPlayCard = { card ->
                    draftCard = card
                    currentRoute = AppRoute.InteractivePlayer
                },
                onDeleteCard = { id ->
                    storage.deleteCard(id)
                    savedCards = storage.getSavedCards()
                },
                onBack = { currentRoute = AppRoute.MainTabs }
            )
        }
    }
}
