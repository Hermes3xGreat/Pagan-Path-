package org.paganpath.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import org.paganpath.app.data.ContentRepository
import org.paganpath.app.data.Prefs
import org.paganpath.app.ui.screens.AboutScreen
import org.paganpath.app.ui.screens.CalendarScreen
import org.paganpath.app.ui.screens.FestivalScreen
import org.paganpath.app.ui.screens.HomeScreen
import org.paganpath.app.ui.screens.IntroScreen
import org.paganpath.app.ui.screens.MisconceptionsScreen
import org.paganpath.app.ui.screens.OnboardingScreen
import org.paganpath.app.ui.screens.RitualScreen
import org.paganpath.app.ui.screens.TeacherScreen
import org.paganpath.app.ui.screens.TeachersScreen
import org.paganpath.app.ui.screens.TextScreen
import org.paganpath.app.ui.screens.TextsScreen
import org.paganpath.app.ui.screens.TraditionScreen

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val TABS = listOf(
    Tab("home", "Home", Icons.Filled.Home),
    Tab("calendar", "Calendar", Icons.Filled.CalendarMonth),
    Tab("texts", "Texts", Icons.AutoMirrored.Filled.MenuBook),
    Tab("teachers", "Teachers", Icons.Filled.School),
    Tab("about", "About", Icons.Filled.Info),
)

@Composable
fun PaganPathApp(repo: ContentRepository, prefs: Prefs) {
    var onboarded by remember { mutableStateOf(prefs.onboarded) }
    var ranking by remember { mutableStateOf(prefs.ranking) }
    var introSeen by remember { mutableStateOf(prefs.introSeen) }

    if (!onboarded) {
        OnboardingScreen(repo) { newRanking, experience ->
            // An unanswered quiz (skip) stores no ranking, so Home shows every tradition equally.
            val keep = if (experience == -1 && newRanking == repo.traditions.map { it.id }) emptyList() else newRanking
            prefs.ranking = keep
            prefs.experience = experience
            prefs.onboarded = true
            ranking = keep
            onboarded = true
        }
        return
    }

    if (!introSeen) {
        val seenRepo = repo
        var showMyths by remember { mutableStateOf(false) }
        if (showMyths) {
            MisconceptionsScreen(seenRepo.misconceptions) { showMyths = false }
        } else {
            IntroScreen(
                intro = seenRepo.intro,
                onBack = null,
                onMisconceptions = { showMyths = true },
                onContinue = {
                    prefs.introSeen = true
                    introSeen = true
                },
            )
        }
        return
    }

    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val retake = {
        prefs.onboarded = false
        onboarded = false
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (TABS.any { it.route == currentRoute }) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    TABS.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = { nav.navigateTab(tab.route) },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) },
                        )
                    }
                }
            }
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            NavHost(nav, startDestination = "home") {
                composable("home") {
                    HomeScreen(
                        repo = repo,
                        ranking = ranking,
                        onTradition = { nav.navigate("tradition/$it") },
                        onFestival = { nav.navigate("festival/$it") },
                        onRetakeQuiz = retake,
                        onTeachers = { nav.navigateTab("teachers") },
                        onTexts = { nav.navigateTab("texts") },
                        onIntro = { nav.navigate("intro") },
                        onMisconceptions = { nav.navigate("myths") },
                    )
                }
                composable("calendar") { CalendarScreen(repo) { nav.navigate("festival/$it") } }
                composable("texts") { TextsScreen(repo) { nav.navigate("text/$it") } }
                composable("teachers") { TeachersScreen(repo) { nav.navigate("teacher/$it") } }
                composable("about") {
                    AboutScreen(
                        onRetakeQuiz = retake,
                        onIntro = { nav.navigate("intro") },
                        onMisconceptions = { nav.navigate("myths") },
                    )
                }
                composable("intro") {
                    IntroScreen(repo.intro, onBack = { nav.popBackStack() }, onMisconceptions = { nav.navigate("myths") })
                }
                composable("myths") { MisconceptionsScreen(repo.misconceptions) { nav.popBackStack() } }

                composable("tradition/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) { entry ->
                    val t = repo.tradition(entry.arguments?.getString("id").orEmpty())
                    if (t != null) {
                        TraditionScreen(
                            tradition = t,
                            onBack = { nav.popBackStack() },
                            onRitual = { nav.navigate("ritual/$it") },
                            onText = { nav.navigate("text/$it") },
                            onFestival = { nav.navigate("festival/$it") },
                        )
                    }
                }
                composable("ritual/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) { entry ->
                    repo.ritual(entry.arguments?.getString("id").orEmpty())?.let { (r, t) ->
                        RitualScreen(r, t) { nav.popBackStack() }
                    }
                }
                composable("text/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) { entry ->
                    repo.text(entry.arguments?.getString("id").orEmpty())?.let {
                        TextScreen(it, repo.links) { nav.popBackStack() }
                    }
                }
                composable("festival/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) { entry ->
                    val id = entry.arguments?.getString("id").orEmpty()
                    repo.allFestivals.firstOrNull { it.festival.id == id }?.let {
                        FestivalScreen(it, onBack = { nav.popBackStack() }, onTradition = { tid -> nav.navigate("tradition/$tid") })
                    }
                }
                composable("teacher/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) { entry ->
                    repo.teacher(entry.arguments?.getString("id").orEmpty())?.let { t ->
                        TeacherScreen(
                            teacher = t,
                            tradition = repo.tradition(t.tradition),
                            links = repo.links,
                            onBack = { nav.popBackStack() },
                            onRitual = { nav.navigate("ritual/$it") },
                        )
                    }
                }
            }
        }
    }
}

private fun NavHostController.navigateTab(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
