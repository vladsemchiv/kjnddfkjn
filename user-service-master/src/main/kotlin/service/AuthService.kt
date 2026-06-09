package service


import data.Session
import data.User
import repository.SessionRepository
import repository.UserRepository
import utils.JsonUtil
import java.util.UUID

object AuthService {
    fun register(username: String, password: String): String {
        if (UserRepository.exists(username)) return "error"
        UserRepository.save(User(username, password))
        return "ok"
    }

    fun login(username: String, password: String): String? {
        val users = utils.JsonUtil.readLines("users.json")
        val user = users.find {
            JsonUtil.extractField(it, "username") == username &&
                    JsonUtil.extractField(it, "password") == password
        }
        return if (user != null) {
            val token = UUID.randomUUID().toString()
            SessionRepository.save(Session(username, token))
            token
        } else null
    }

    fun validateToken(token: String): String? = SessionRepository.findByToken(token)?.username
}