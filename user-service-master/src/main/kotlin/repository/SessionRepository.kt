package repository

import data.Session
import utils.JsonUtil

object SessionRepository {
    private const val FILE = "sessions.json"

    fun save(session: Session) {
        val lines = JsonUtil.readLines(FILE).toMutableList()
        lines.add(JsonUtil.toJsonObject("username" to session.username, "token" to session.token))
        JsonUtil.writeLines(FILE, lines)
    }

    fun findByToken(token: String): Session? =
        JsonUtil.readLines(FILE).mapNotNull { line ->
            val t = JsonUtil.extractField(line, "token")
            if (t == token) Session(JsonUtil.extractField(line, "username"), t) else null
        }.firstOrNull()
}