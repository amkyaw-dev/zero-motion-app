package com.motion.core.storage

import com.motion.core.model.Project
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

/**
 * JSON codec for [Project] documents.
 */
object ProjectSerializer {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        explicitNulls = false
        prettyPrint = false
    }

    fun toJson(project: Project): String = json.encodeToString(Project.serializer(), project)

    fun fromJson(text: String): Project = json.decodeFromString(Project.serializer(), text)

    fun tryFromJson(text: String): Project? = runCatching {
        json.decodeFromString(Project.serializer(), text)
    }.getOrElse { null }
}