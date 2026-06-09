package repository



import data.Message
import utils.JsonUtil

object MessageRepository {
    private const val FILE = "messages.json"
    var nextId = 1
        private set

    init {
        val lines = JsonUtil.readLines(FILE)
        if (lines.isNotEmpty()) nextId = lines.maxOf { JsonUtil.extractIntField(it, "id") } + 1
    }

    fun save(message: Message) {
        val lines = JsonUtil.readLines(FILE).toMutableList()
        lines.add(JsonUtil.toJsonObject(
            "id" to message.id,
            "author" to message.author,
            "text" to message.text,
            "createdAt" to message.createdAt
        ))
        JsonUtil.writeLines(FILE, lines)
        nextId++
    }

    fun findAll(): List<Message> = JsonUtil.readLines(FILE).map { line ->
        Message(
            id = JsonUtil.extractIntField(line, "id"),
            author = JsonUtil.extractField(line, "author"),
            text = JsonUtil.extractField(line, "text"),
            createdAt = JsonUtil.extractField(line, "createdAt")
        )
    }

    fun deleteByIdAndAuthor(id: Int, author: String): Boolean {
        val lines = JsonUtil.readLines(FILE).toMutableList()
        val removed = lines.removeIf { line ->
            JsonUtil.extractIntField(line, "id") == id && JsonUtil.extractField(line, "author") == author
        }
        if (removed) JsonUtil.writeLines(FILE, lines)
        return removed
    }
}