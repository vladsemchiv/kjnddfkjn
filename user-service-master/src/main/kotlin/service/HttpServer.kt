package service

import controller.Router
import server.HttpParser
import service.AuthService
import utils.Logger
import java.net.ServerSocket
import java.util.concurrent.Executors

object HttpServer {
    private const val PORT = 8080
    private val pool = Executors.newFixedThreadPool(10)

    fun start() {
        ServerSocket(PORT).use { server ->
            println("✅ Сервер запущен на порту $PORT")
            while (true) {
                val client = server.accept()
                pool.submit {
                    try {
                        handleClient(client)
                    } catch (e: Exception) {
                        println("⚠️ Ошибка обработки: ${e.message}")
                    } finally {
                        client.close()
                    }
                }
            }
        }
    }

    private fun handleClient(client: java.net.Socket) {
        val parser = HttpParser(client.getInputStream())
        val request = parser.parse()

        // Извлекаем пользователя из токена
        val authUser = extractUserFromAuth(request.headers["Authorization"])

        // Логируем запрос
        Logger.log(request.method, request.path, authUser)

        // Маршрутизация
        val response = Router.handle(request)

        // Отправка ответа
        val out = client.getOutputStream()
        out.write(response.toBytes())
        out.flush()
    }

    private fun extractUserFromAuth(authHeader: String?): String {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return "guest"
        }
        val token = authHeader.substringAfter("Bearer ")
        return AuthService.validateToken(token) ?: "guest"
    }
}