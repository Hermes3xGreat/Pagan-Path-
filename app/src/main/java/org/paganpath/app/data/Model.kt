package org.paganpath.app.data

import kotlinx.serialization.Serializable

@Serializable
data class Section(val title: String, val body: String)

@Serializable
data class Deity(
    val name: String,
    val altNames: String = "",
    val domain: String = "",
    val description: String = "",
    /** Optional art card, a path inside assets (e.g. "art/jupiter.webp"). */
    val art: String = "",
)

@Serializable
data class Ritual(
    val id: String,
    val title: String,
    val summary: String = "",
    val basis: String = "reconstructed",
    val basisNote: String = "",
    val materials: List<String> = emptyList(),
    val steps: List<String> = emptyList(),
    val script: String = "",
    val credit: String = "",
    /** Optional "why we do this" note for each step, same order as [steps]. */
    val why: List<String> = emptyList(),
)

@Serializable
data class Festival(
    val id: String,
    val name: String,
    val month: Int = 0,
    val day: Int = 0,
    val dateText: String = "",
    val description: String = "",
    val basis: String = "historical",
    /** For a one-off personal event: the year it happens in. 0 = every year. */
    val year: Int = 0,
)

/** The pseudo-tradition that holds the user's own calendar events. */
val PERSONAL = Tradition(id = "personal", name = "My calendar", subtitle = "Events you added", accent = "#E8C66A")

fun Festival.isPersonal(): Boolean = id.startsWith("user-")

@Serializable
data class SacredText(
    val id: String,
    val title: String,
    val kind: String = "hymn",
    val source: String = "",
    val translator: String = "",
    val license: String = "",
    val body: String = "",
    val note: String = "",
)

@Serializable
data class Tradition(
    val id: String,
    val name: String,
    val subtitle: String = "",
    val region: String = "",
    val accent: String = "#888888",
    val summary: String = "",
    val evidence: String = "",
    val history: List<Section> = emptyList(),
    val deities: List<Deity> = emptyList(),
    val rituals: List<Ritual> = emptyList(),
    val festivals: List<Festival> = emptyList(),
    val texts: List<SacredText> = emptyList(),
    val sources: List<String> = emptyList(),
)

@Serializable
data class Quote(val text: String, val source: String = "")

@Serializable
data class Teacher(
    val id: String,
    val name: String,
    val dates: String = "",
    val tradition: String = "",
    val school: String = "",
    val bio: String = "",
    val teachings: List<String> = emptyList(),
    val quotes: List<Quote> = emptyList(),
    val relatedRitualId: String = "",
)

@Serializable
data class QuizOption(
    val label: String,
    /** Experience points toward the rank. */
    val points: Int = 0,
    /** Points toward tradition ids. */
    val weights: Map<String, Int> = emptyMap(),
)

@Serializable
data class Level(val id: String, val name: String, val min: Int, val max: Int, val tip: String = "")

@Serializable
data class QuizQuestion(val id: String, val text: String, val options: List<QuizOption>)

@Serializable
data class Quiz(
    val intro: String = "",
    val questions: List<QuizQuestion> = emptyList(),
    val levels: List<Level> = emptyList(),
)

@Serializable
data class PathStep(val id: String, val title: String, val body: String = "", val action: String = "")

@Serializable
data class RankPath(val title: String, val intro: String = "", val steps: List<PathStep> = emptyList())

@Serializable
data class ReadingItem(val title: String, val detail: String = "", val textId: String = "", val url: String = "")

@Serializable
data class TraditionPlan(
    val firstRite: String = "",
    val weeklyRite: String = "",
    val intermediateRites: List<String> = emptyList(),
    val liturgies: List<String> = emptyList(),
    val teachers: List<String> = emptyList(),
    val beginnerReading: List<ReadingItem> = emptyList(),
    val readingPlan: List<ReadingItem> = emptyList(),
)

@Serializable
data class GuidePage(val id: String, val title: String, val body: String)

@Serializable
data class Onboarding(
    val paths: Map<String, RankPath> = emptyMap(),
    val tips: List<String> = emptyList(),
    val traditions: Map<String, TraditionPlan> = emptyMap(),
    val pages: List<GuidePage> = emptyList(),
)

@Serializable
data class GlossaryTerm(val term: String, val meaning: String)

@Serializable
data class Links(
    val siteName: String = "Plato Scroll",
    val texts: Map<String, String> = emptyMap(),
    val teachers: Map<String, String> = emptyMap(),
)

@Serializable
data class Intro(
    val title: String = "",
    val subtitle: String = "",
    val sections: List<Section> = emptyList(),
    val sources: List<String> = emptyList(),
)

@Serializable
data class Misconception(val myth: String, val truth: String)

/** A festival together with the tradition it belongs to. */
data class CalendarEntry(val festival: Festival, val tradition: Tradition)

/** A text together with the tradition it belongs to. */
data class TextEntry(val text: SacredText, val tradition: Tradition)

fun basisLabel(basis: String): String = when (basis) {
    "historical" -> "Historically attested"
    "reconstructed" -> "Modern reconstruction"
    "modern" -> "Modern practice"
    else -> basis.replaceFirstChar { it.uppercase() }
}

fun kindLabel(kind: String): String = when (kind) {
    "hymn" -> "Hymn"
    "prayer" -> "Prayer"
    "wisdom" -> "Wisdom"
    "liturgy" -> "Liturgy"
    else -> kind.replaceFirstChar { it.uppercase() }
}
