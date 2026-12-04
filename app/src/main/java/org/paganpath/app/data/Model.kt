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
)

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
data class QuizOption(val label: String, val weights: Map<String, Int> = emptyMap())

@Serializable
data class QuizQuestion(val id: String, val text: String, val options: List<QuizOption>)

@Serializable
data class Quiz(val intro: String = "", val questions: List<QuizQuestion> = emptyList())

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
