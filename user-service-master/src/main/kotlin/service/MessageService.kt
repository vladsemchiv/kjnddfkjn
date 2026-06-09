package service



import data.Message
import repository.MessageRepository
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

object MessageService {
    private val fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")

    fun create(author: String, text: String): Message {
        val msg = Message(MessageRepository.nextId, author, text, LocalDateTime.now().format(fmt))
        MessageRepository.save(msg)
        return msg
    }

    fun getAll(): List<Message> = MessageRepository.findAll()

    fun delete(id: Int, author: String): Boolean = MessageRepository.deleteByIdAndAuthor(id, author)
}