package server

data class HttpResponse(
    val statusCode: Int,
    val statusMessage: String,
    val headers: Map<String, String> = emptyMap(),
    val body: String = ""
) {
    fun toBytes(): ByteArray {
        val headerStr = "HTTP/1.1 $statusCode $statusMessage\r\n" +
                headers.map { "${it.key}: ${it.value}" }.joinToString("\r\n") +
                "\r\n\r\n$body"
        return headerStr.encodeToByteArray()
    }
}