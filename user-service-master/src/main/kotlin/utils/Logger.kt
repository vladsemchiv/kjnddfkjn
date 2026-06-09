package utils
import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

object Logger {
    private val logFile = File("server.log")
    private val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")
    private val lock = Any()

    fun log(method: String, path: String, user: String = "guest") {
        val time = LocalDateTime.now().format(formatter)
        val line = "$time | $method | $path | $user"
        synchronized(lock) {
            logFile.appendText("$line\n")
        }
    }
}