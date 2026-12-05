package org.paganpath.app.ui.screens

import org.paganpath.app.data.ContentRepository
import org.paganpath.app.data.PathStep
import org.paganpath.app.data.ReadingItem
import org.paganpath.app.data.TraditionPlan

/** Where tapping a path step leads: an in-app route (tabs are plain tab routes). */
data class StepTarget(val route: String, val isTab: Boolean = false)

val TAB_ROUTES = setOf("home", "calendar", "texts", "teachers", "about")

fun stepTitle(step: PathStep, repo: ContentRepository, traditionId: String?): String {
    val name = traditionId?.let { repo.tradition(it)?.name } ?: "the traditions"
    return step.title.replace("{tradition}", name)
}

fun stepBody(step: PathStep, repo: ContentRepository, traditionId: String?): String {
    val name = traditionId?.let { repo.tradition(it)?.name } ?: "each tradition"
    return step.body.replace("{tradition}", name)
}

fun resolveStep(step: PathStep, repo: ContentRepository, traditionId: String?, festivals: List<org.paganpath.app.data.CalendarEntry> = repo.allFestivals): StepTarget {
    val plan: TraditionPlan? = traditionId?.let { repo.onboarding.traditions[it] }
    val a = step.action
    return when {
        a == "intro" -> StepTarget("intro")
        a == "myths" -> StepTarget("myths")
        a == "glossary" -> StepTarget("glossary")
        a == "calendar" -> StepTarget("calendar", isTab = true)
        a == "tradition" -> if (traditionId != null) StepTarget("tradition/$traditionId") else StepTarget("plan/traditions")
        a.startsWith("page:") -> StepTarget("page/" + a.removePrefix("page:"))
        a.startsWith("list:") -> StepTarget("plan/" + a.removePrefix("list:"))
        a == "firstRite" -> plan?.firstRite?.takeIf { it.isNotBlank() }?.let { StepTarget("ritual/$it") } ?: StepTarget("plan/firstRites")
        a == "weeklyRite" -> plan?.weeklyRite?.takeIf { it.isNotBlank() }?.let { StepTarget("ritual/$it") } ?: StepTarget("plan/firstRites")
        a == "nextFestival" -> {
            val pool = festivals.filter { traditionId == null || it.tradition.id == traditionId }
            upcoming(pool, 1).firstOrNull()?.let { StepTarget("festival/${it.first.festival.id}") }
                ?: StepTarget("calendar", isTab = true)
        }
        else -> StepTarget("home", isTab = true)
    }
}

/** One row on a plan list page. Exactly one of the targets is usually set. */
data class PlanRow(
    val title: String,
    val subtitle: String = "",
    val route: String? = null,
    val url: String? = null,
    val accent: String? = null,
)

fun planTitle(kind: String): String = when (kind) {
    "beginnerReading" -> "Beginner reading"
    "readingPlan" -> "Reading plan"
    "intermediateRites" -> "Intermediate rites"
    "liturgies" -> "Full liturgies"
    "teachers" -> "Teachers to study"
    "firstRites" -> "First rites"
    "traditions" -> "Choose a tradition"
    else -> kind
}

fun planRows(kind: String, repo: ContentRepository, traditionId: String?): List<PlanRow> {
    val ids = if (traditionId != null) listOf(traditionId) else repo.traditions.map { it.id }
    val multi = ids.size > 1
    fun reading(items: List<ReadingItem>, tid: String): List<PlanRow> = items.map { r ->
        val t = repo.tradition(tid)
        PlanRow(
            title = r.title,
            subtitle = listOfNotNull(r.detail.ifBlank { null }, if (multi) t?.name else null).joinToString(" · "),
            route = r.textId.takeIf { it.isNotBlank() && repo.text(it) != null }?.let { "text/$it" },
            url = r.url.ifBlank { null },
            accent = t?.accent,
        )
    }
    fun rituals(list: List<String>): List<PlanRow> = list.distinct().mapNotNull { id ->
        repo.ritual(id)?.let { (r, t) -> PlanRow(r.title, "${t.name} · ${r.summary}", route = "ritual/$id", accent = t.accent) }
    }
    return when (kind) {
        "traditions" -> repo.traditions.map { PlanRow(it.name, it.subtitle, route = "tradition/${it.id}", accent = it.accent) }
        "beginnerReading" -> ids.flatMap { tid -> reading(repo.onboarding.traditions[tid]?.beginnerReading.orEmpty(), tid) }
        "readingPlan" -> ids.flatMap { tid -> reading(repo.onboarding.traditions[tid]?.readingPlan.orEmpty(), tid) }
        "intermediateRites" -> rituals(ids.flatMap { repo.onboarding.traditions[it]?.intermediateRites.orEmpty() })
        "liturgies" -> rituals(ids.flatMap { repo.onboarding.traditions[it]?.liturgies.orEmpty() })
        "firstRites" -> rituals(ids.mapNotNull { repo.onboarding.traditions[it]?.firstRite })
        "teachers" -> {
            val teacherIds = ids.flatMap { repo.onboarding.traditions[it]?.teachers.orEmpty() }.distinct()
            val list = if (teacherIds.isEmpty()) repo.teachers.map { it.id } else teacherIds
            list.mapNotNull { id ->
                repo.teacher(id)?.let { t ->
                    PlanRow(t.name, "${t.dates} · ${t.school}", route = "teacher/$id", accent = repo.tradition(t.tradition)?.accent)
                }
            }
        }
        else -> emptyList()
    }
}
