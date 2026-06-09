package server


import java.io.InputStream

class HttpParser(private val input: InputStream) {
    fun parse(): HttpRequest {
        val reader = java.io.BufferedReader(java.io.InputStreamReader(input))
        val requestLine = reader.readLine() ?: throw Exception("Empty request")
        val parts = requestLine.split(" ")
        if (parts.size < 2) throw Exception("Invalid request line")

        val method = parts[0]
        val path = parts[1].split("?")[0] // игнорируем query params

        val headers = mutableMapOf<String, String>()
        var line: String?
        while (reader.readLine().also { line = it } != null && line!!.isNotBlank()) {
            val split = line!!.split(": ", limit = 2)
            if (split.size == 2) headers[split[0]] = split[1]
        }

        val contentLength = headers["Content-Length"]?.toIntOrNull() ?: 0
        val body = if (contentLength > 0) {
            input.readNBytes(contentLength).decodeToString()
        } else ""

        return HttpRequest(method, path, headers, body)
    }
}