package repository


import data.User
import utils.JsonUtil

object UserRepository {
    private const val FILE = "users.json"

    fun exists(username: String): Boolean =
        JsonUtil.readLines(FILE).any { JsonUtil.extractField(it, "username") == username }

    fun save(user: User) {
        val lines = JsonUtil.readLines(FILE).toMutableList()
        lines.add(JsonUtil.toJsonObject("username" to user.username, "password" to user.password))
        JsonUtil.writeLines(FILE, lines)
    }
}