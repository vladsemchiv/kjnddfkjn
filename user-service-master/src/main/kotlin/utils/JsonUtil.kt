package utils

import java.io.File
import java.util.regex.Pattern

object JsonUtil {
    private val fileLock = Any()

    fun escape(s: String) = s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n")

    fun toJsonObject(vararg pairs: Pair<String, Any?>): String {
        return pairs.joinToString(",", "{", "}") { (k, v) ->
            val valStr = when (v) {
                is String -> "\"${escape(v)}\""
                is Number -> v.toString()
                null -> "null"
                else -> "\"$v\""
            }
            "\"$k\":$valStr"
        }
    }

    fun extractField(json: String, field: String): String {
        val regex = Pattern.compile("\"$field\"\\s*:\\s*\"([^\"]*)\"")
        return regex.matcher(json).takeIf { it.find() }?.group(1) ?: ""
    }

    fun extractIntField(json: String, field: String): Int {
        val regex = Pattern.compile("\"$field\"\\s*:\\s*(\\d+)")
        return regex.matcher(json).takeIf { it.find() }?.group(1)?.toIntOrNull() ?: 0
    }

    fun readLines(path: String): List<String> = synchronized(fileLock) {
        val f = File(path)
        if (!f.exists()) emptyList() else f.readLines().filter { it.isNotBlank() }
    }

    fun writeLines(path: String, lines: List<String>) = synchronized(fileLock) {
        File(path).writeText(lines.joinToString("\n", postfix = "\n"))
    }
}