package com.bassemfetsi.jgrade.domain

import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject

enum class ThemeMode { SYSTEM, LIGHT, DARK }

data class AppSettings(
    val theme: ThemeMode = ThemeMode.SYSTEM,
    val passingGrade: Double = 10.0,
    val lastSemesterId: String = "si.s1",
)

data class BackupData(
    val grades: Map<String, Grades>,
    val overrides: Map<String, SubjectOverride>,
    val settings: AppSettings,
    val language: String,
)

class BackupException(message: String) : Exception(message)

/** Reads and writes the JSON backup. [decode] validates the whole file before returning. */
object BackupCodec {
    private const val FORMAT = "jgrade-backup"
    private const val VERSION = 1

    fun encode(data: BackupData): String = buildJsonObject {
        put("format", FORMAT)
        put("version", VERSION)
        put("language", data.language)
        putJsonObject("settings") {
            put("theme", data.settings.theme.name)
            put("passingGrade", data.settings.passingGrade)
            put("lastSemesterId", data.settings.lastSemesterId)
        }
        putJsonObject("grades") {
            data.grades.toSortedMap().forEach { (id, g) ->
                putJsonObject(id) { g.forEach { (c, v) -> put(c.name, v) } }
            }
        }
        putJsonObject("overrides") {
            data.overrides.toSortedMap().forEach { (id, o) ->
                putJsonObject(id) {
                    o.customName?.let { put("name", it) }
                    o.unit?.let { put("unit", it.name) }
                    o.assessment?.let { a ->
                        putJsonObject("weights") { a.weights.forEach { (c, w) -> put(c.name, w) } }
                    }
                }
            }
        }
    }.toString()

    fun decode(text: String): BackupData = try {
        val root = Json.parseToJsonElement(text).jsonObject
        check(root.string("format") == FORMAT) { "not a J-Grade backup" }
        check(root.string("version")?.toIntOrNull() == VERSION) { "unsupported backup version" }
        val s = root.obj("settings")
        val passing = s.string("passingGrade")!!.toDouble()
        check(GradeEngine.isValidGrade(passing)) { "invalid passing grade" }
        val settings = AppSettings(
            ThemeMode.valueOf(s.string("theme")!!),
            passing,
            s.string("lastSemesterId")!!.also { check(Curriculum.semester(it) != null) },
        )
        val grades = root.obj("grades").entries.associate { (id, element) ->
            checkSubject(id)
            id to element.jsonObject.entries.associate { (c, v) ->
                val mark = v.jsonPrimitive.content.toDouble()
                check(GradeEngine.isValidGrade(mark)) { "grade out of range for $id" }
                Component.valueOf(c) to mark
            }
        }
        val overrides = root.obj("overrides").entries.associate { (id, element) ->
            checkSubject(id)
            val o = element.jsonObject
            id to SubjectOverride(
                o.string("name"),
                o.string("unit")?.let(TeachingUnit::valueOf),
                (o["weights"] as? JsonObject)?.let { w ->
                    Assessment(w.entries.associate { (c, v) -> Component.valueOf(c) to v.jsonPrimitive.content.toInt() })
                },
            )
        }
        val language = root.string("language")?.takeIf { it == "ar" } ?: "fr"
        BackupData(grades, overrides, settings, language)
    } catch (e: BackupException) {
        throw e
    } catch (e: Exception) {
        // Parsing, casting and validation errors all mean the file is unusable.
        throw BackupException(e.message ?: "invalid file")
    }

    private fun checkSubject(id: String) = check(id in Curriculum.subjects) { "unknown subject $id" }
    private fun JsonObject.obj(key: String) = getValue(key).jsonObject
    private fun JsonObject.string(key: String): String? =
        (this[key] as? JsonPrimitive)?.takeIf { it !is JsonNull }?.contentOrNull
}
