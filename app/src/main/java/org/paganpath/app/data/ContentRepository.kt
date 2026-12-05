package org.paganpath.app.data

import android.content.Context
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

/** Loads the bundled JSON content from assets/content once and keeps it in memory. */
class ContentRepository(context: Context) {
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }
    private val assets = context.applicationContext.assets

    private fun read(name: String): String =
        assets.open("content/$name").bufferedReader(Charsets.UTF_8).use { it.readText() }

    val traditions: List<Tradition> = TRADITION_FILES.map { json.decodeFromString(Tradition.serializer(), read("$it.json")) }

    val teachers: List<Teacher> = json.decodeFromString(ListSerializer(Teacher.serializer()), read("teachers.json"))

    val quiz: Quiz = json.decodeFromString(Quiz.serializer(), read("quiz.json"))

    val intro: Intro = json.decodeFromString(Intro.serializer(), read("intro.json"))

    val misconceptions: List<Misconception> =
        json.decodeFromString(ListSerializer(Misconception.serializer()), read("misconceptions.json"))

    val onboarding: Onboarding = json.decodeFromString(Onboarding.serializer(), read("onboarding.json"))

    val glossary: List<GlossaryTerm> =
        json.decodeFromString(ListSerializer(GlossaryTerm.serializer()), read("glossary.json"))

    fun page(id: String): GuidePage? = onboarding.pages.firstOrNull { it.id == id }

    fun level(id: String): Level? = quiz.levels.firstOrNull { it.id == id }

    val links: Links = json.decodeFromString(Links.serializer(), read("links.json"))

    fun tradition(id: String): Tradition? = traditions.firstOrNull { it.id == id }

    fun teacher(id: String): Teacher? = teachers.firstOrNull { it.id == id }

    fun ritual(id: String): Pair<Ritual, Tradition>? {
        for (t in traditions) t.rituals.firstOrNull { it.id == id }?.let { return it to t }
        return null
    }

    fun text(id: String): TextEntry? {
        for (t in traditions) t.texts.firstOrNull { it.id == id }?.let { return TextEntry(it, t) }
        return null
    }

    val allTexts: List<TextEntry> by lazy { traditions.flatMap { t -> t.texts.map { TextEntry(it, t) } } }

    val allFestivals: List<CalendarEntry> by lazy {
        traditions.flatMap { t -> t.festivals.map { CalendarEntry(it, t) } }
    }

    companion object {
        val TRADITION_FILES = listOf("norse", "celtic", "hellenic", "slavic", "roman", "egyptian")
    }
}
