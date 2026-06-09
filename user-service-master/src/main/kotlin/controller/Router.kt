package controller


import server.HttpRequest
import server.HttpResponse
import service.AuthService
import service.MessageService
import utils.JsonUtil

object Router {
    fun handle(req: HttpRequest): HttpResponse {
        return when {
            req.path == "/register" && req.method == "POST" -> register(req.body)
            req.path == "/login" && req.method == "POST" -> login(req.body)
            req.path == "/messages" && req.method == "GET" -> getAllMessages(req.headers["Authorization"])
            req.path == "/messages" && req.method == "POST" -> createMessage(req.headers["Authorization"], req.body)
            req.path.startsWith("/messages/") && req.method == "DELETE" -> deleteMessage(req.path, req.headers["Authorization"])
            else -> HttpResponse(404, "Not Found", body = JsonUtil.toJsonObject("error" to "Not Found"))
        }
    }

    private fun register(body: String): HttpResponse {
        val username = JsonUtil.extractField(body, "username")
        val password = JsonUtil.extractField(body, "password")
        if (username.isEmpty() || password.isEmpty()) return HttpResponse(400, "Bad Request")
        val res = AuthService.register(username, password)
        return if (res == "ok") HttpResponse(201, "Created", body = JsonUtil.toJsonObject("status" to "success"))
        else HttpResponse(409, "Conflict", body = JsonUtil.toJsonObject("error" to "User exists"))
    }

    private fun login(body: String): HttpResponse {
        val username = JsonUtil.extractField(body, "username")
        val password = JsonUtil.extractField(body, "password")
        val token = AuthService.login(username, password)
        return if (token != null) HttpResponse(200, "OK", body = JsonUtil.toJsonObject("token" to token))
        else HttpResponse(401, "Unauthorized", body = JsonUtil.toJsonObject("error" to "Invalid credentials"))
    }

    private fun extractToken(authHeader: String?): String? {
        return authHeader?.takeIf { it.startsWith("Bearer ") }?.substringAfter("Bearer ")
    }

    private fun getAllMessages(auth: String?): HttpResponse {
        val messages = MessageService.getAll()
        val jsonArr = "[${messages.joinToString(",") { JsonUtil.toJsonObject(
            "id" to it.id, "author" to it.author, "text" to it.text, "createdAt" to it.createdAt)}}]"
        return HttpResponse(200, "OK", mapOf("Content-Type" to "application/json"), jsonArr)
    }

    private fun createMessage(auth: String?, body: String): HttpResponse {
        val username = AuthService.validateToken(extractToken(auth) ?: return HttpResponse(401, "Unauthorized")) ?: return HttpResponse(401, "Unauthorized")
        val text = JsonUtil.extractField(body, "text")
        if (text.isEmpty()) return HttpResponse(400, "Bad Request")
        val msg = MessageService.create(username, text)
        return HttpResponse(201, "Created", body = JsonUtil.toJsonObject(
            "id" to msg.id, "author" to msg.author, "text" to msg.text, "createdAt" to msg.createdAt))
    }

    private fun deleteMessage(path: String, auth: String?): HttpResponse {
        val username = AuthService.validateToken(extractToken(auth) ?: return HttpResponse(401, "Unauthorized")) ?: return HttpResponse(401, "Unauthorized")
        val id = path.substringAfterLast("/").toIntOrNull() ?: return HttpResponse(400, "Bad Request")
        val deleted = MessageService.delete(id, username)
        return if (deleted) HttpResponse(200, "OK", body = JsonUtil.toJsonObject("status" to "deleted"))
        else HttpResponse(403, "Forbidden", body = JsonUtil.toJsonObject("error" to "Not author or not found"))
    }
}