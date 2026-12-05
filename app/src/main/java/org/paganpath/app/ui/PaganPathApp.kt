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
import androidx.compose.material3.Surface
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
import org.paganpath.app.data.CalendarEntry
import org.paganpath.app.data.PERSONAL
import org.paganpath.app.ui.theme.PaganPathTheme
import org.paganpath.app.ui.screens.AboutScreen
import org.paganpath.app.ui.screens.CalendarScreen
import org.paganpath.app.ui.screens.FestivalScreen
import org.paganpath.app.ui.screens.GlossaryScreen
import org.paganpath.app.ui.screens.GuidePageScreen
import org.paganpath.app.ui.screens.PlanListScreen
import org.paganpath.app.ui.screens.StepTarget
import org.paganpath.app.ui.screens.TAB_ROUTES
import org.paganpath.app.ui.screens.planRows
import org.paganpath.app.ui.screens.planTitle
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
    var ranking by remember { mutableStateOf(prefs.ranking) }
    // The chosen tradition sets the colours of the whole app.
    PaganPathTheme(traditionId = ranking.firstOrNull()) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            AppBody(repo, prefs, ranking) { newRanking ->
                prefs.ranking = newRanking
                ranking = newRanking
            }
        }
    }
}

@Composable
private fun AppBody(repo: ContentRepository, prefs: Prefs, ranking: List<String>, setRanking: (List<String>) -> Unit) {
    var onboarded by remember { mutableStateOf(prefs.onboarded) }
    var introSeen by remember { mutableStateOf(prefs.introSeen) }
    var rank by remember { mutableStateOf(prefs.rank) }
    var doneSteps by remember { mutableStateOf(prefs.doneSteps) }
    var pathHidden by remember { mutableStateOf(prefs.pathHidden) }
    var userEvents by remember { mutableStateOf(prefs.userEvents) }
    var hiddenIds by remember { mutableStateOf(prefs.hiddenFestivals) }
    // The user's calendar: built-in festivals they haven't hidden, plus their own events.
    val calendar = remember(userEvents, hiddenIds) {
        repo.allFestivals.filter { it.festival.id !in hiddenIds } + userEvents.map { CalendarEntry(it, PERSONAL) }
    }
    val hiddenEntries = remember(hiddenIds) { repo.allFestivals.filter { it.festival.id in hiddenIds } }

    if (!onboarded) {
        OnboardingScreen(repo) { newRanking, newRank ->
            // A skipped quiz stores no ranking, so Home shows every tradition equally.
            setRanking(newRanking)
            prefs.rank = newRank
            if (prefs.onboardedAt == 0L) prefs.onboardedAt = System.currentTimeMillis()
            prefs.onboarded = true
            rank = newRank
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
    val traditionId = ranking.firstOrNull()
    val go: (StepTarget) -> Unit = { t -> if (t.isTab) nav.navigateTab(t.route) else nav.navigate(t.route) }
    val openRoute: (String) -> Unit = { r -> go(StepTarget(r, r in TAB_ROUTES)) }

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
                        onFestival = { id -> if (id.startsWith("user-")) nav.navigateTab("calendar") else nav.navigate("festival/$id") },
                        onRetakeQuiz = retake,
                        onTeachers = { nav.navigateTab("teachers") },
                        onTexts = { nav.navigateTab("texts") },
                        onIntro = { nav.navigate("intro") },
                        onMisconceptions = { nav.navigate("myths") },
                        rank = rank,
                        doneSteps = doneSteps,
                        onToggleStep = { id ->
                            val next = if (id in doneSteps) doneSteps - id else doneSteps + id
                            prefs.doneSteps = next
                            doneSteps = next
                        },
                        pathHidden = pathHidden,
                        onTogglePath = {
                            prefs.pathHidden = !pathHidden
                            pathHidden = !pathHidden
                        },
                        onboardedAt = prefs.onboardedAt,
                        onStep = go,
                        festivals = calendar,
                    )
                }
                composable("calendar") {
                    CalendarScreen(
                        repo = repo,
                        onFestival = { nav.navigate("festival/$it") },
                        allEntries = calendar,
                        hiddenEntries = hiddenEntries,
                        onSaveEvent = { ev ->
                            val next = userEvents.filter { it.id != ev.id } + ev
                            prefs.userEvents = next
                            userEvents = next
                        },
                        onDeleteEvent = { id ->
                            val next = userEvents.filter { it.id != id }
                            prefs.userEvents = next
                            userEvents = next
                        },
                        onRestore = { id ->
                            val next = hiddenIds - id
                            prefs.hiddenFestivals = next
                            hiddenIds = next
                        },
                    )
                }
                composable("texts") { TextsScreen(repo) { nav.navigate("text/$it") } }
                composable("teachers") { TeachersScreen(repo) { nav.navigate("teacher/$it") } }
                composable("about") {
                    AboutScreen(
                        levels = repo.quiz.levels,
                        traditions = repo.traditions,
                        traditionId = traditionId,
                        onTradition = { id ->
                            setRanking(if (id == null) emptyList() else listOf(id) + ranking.filter { it != id })
                        },
                        rank = rank,
                        onRank = {
                            prefs.rank = it
                            rank = it
                        },
                        onRetakeQuiz = retake,
                        onIntro = { nav.navigate("intro") },
                        onMisconceptions = { nav.navigate("myths") },
                    )
                }
                composable("intro") {
                    IntroScreen(repo.intro, onBack = { nav.popBackStack() }, onMisconceptions = { nav.navigate("myths") })
                }
                composable("myths") { MisconceptionsScreen(repo.misconceptions) { nav.popBackStack() } }
                composable("glossary") { GlossaryScreen(repo.glossary) { nav.popBackStack() } }
                composable("page/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) { entry ->
                    repo.page(entry.arguments?.getString("id").orEmpty())?.let { GuidePageScreen(it) { nav.popBackStack() } }
                }
                composable("plan/{kind}", arguments = listOf(navArgument("kind") { type = NavType.StringType })) { entry ->
                    val kind = entry.arguments?.getString("kind").orEmpty()
                    PlanListScreen(
                        title = planTitle(kind),
                        rows = planRows(kind, repo, traditionId),
                        onBack = { nav.popBackStack() },
                        onRoute = openRoute,
                    )
                }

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
                        RitualScreen(r, t, showWhyByDefault = rank == "seeker") { nav.popBackStack() }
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
                        FestivalScreen(
                            it,
                            onBack = { nav.popBackStack() },
                            onTradition = { tid -> nav.navigate("tradition/$tid") },
                            onHide = {
                                val next = hiddenIds + id
                                prefs.hiddenFestivals = next
                                hiddenIds = next
                                nav.popBackStack()
                            },
                        )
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
