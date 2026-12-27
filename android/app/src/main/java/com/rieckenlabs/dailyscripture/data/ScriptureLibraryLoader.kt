package com.rieckenlabs.dailyscripture.data

import android.content.Context
import kotlinx.serialization.json.Json

object ScriptureLibraryLoader {
    private val json = Json { ignoreUnknownKeys = true }

    fun load(context: Context): ScriptureLibrary {
        val raw = context.assets.open("scripture_library.json").bufferedReader().use { it.readText() }
        return parse(raw)
    }

    fun parse(raw: String): ScriptureLibrary = json.decodeFromString(ScriptureLibrary.serializer(), raw)
}
