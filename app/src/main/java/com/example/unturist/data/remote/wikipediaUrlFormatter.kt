
package com.example.unturist.data.remote

fun normalizeWikimediaUrl(rawUrl: String, width: Int = 640): String {
    val httpsUrl = rawUrl.replace("http://", "https://")
    if (!httpsUrl.contains("upload.wikimedia.org")) return httpsUrl

    val cleanBase = if (httpsUrl.contains("/thumb/")) {
        httpsUrl.substringBeforeLast("/")
    } else {
        httpsUrl
    }
    val fileName = cleanBase.substringAfterLast("/")
    return "https://commons.wikimedia.org/wiki/Special:FilePath/$fileName?width=$width"
}
