package com.example.vocabulary

import java.net.URI
import java.net.URLDecoder
import java.net.URLEncoder

internal data class MusicLink(val platform: String,val kind: String,val key: String) {
    val url: String get()=if(platform=="Spotify") "https://open.spotify.com/$kind/$key" else if(kind=="playlist") "https://www.youtube.com/playlist?list=$key" else "https://www.youtube.com/watch?v=$key"
    val embed: String get()=if(platform=="Spotify") "https://open.spotify.com/embed/$kind/$key?theme=0" else if(kind=="playlist") "https://www.youtube.com/embed/videoseries?list=$key&playsinline=1" else "https://www.youtube.com/embed/$key?playsinline=1"
}

internal fun parseMusicLink(raw: String): MusicLink? = runCatching {
    val uri=URI(raw.trim())
    if(uri.scheme!="https" || uri.userInfo!=null || uri.port!=-1) return null
    val host=uri.host?.lowercase() ?: return null
    val path=uri.path.orEmpty().split('/').filter {it.isNotEmpty()}
    val query=uri.rawQuery.orEmpty().split('&').associate { part ->
        val pair=part.split('=',limit=2)
        URLDecoder.decode(pair[0],"UTF-8") to URLDecoder.decode(pair.getOrElse(1){""},"UTF-8")
    }
    if(host=="open.spotify.com") {
        val parts=path.dropWhile {it.startsWith("intl-") || it=="embed"}
        if(parts.size!=2 || parts[0] !in listOf("track","album","artist","playlist") || !parts[1].matches(Regex("[A-Za-z0-9]{22}"))) return null
        MusicLink("Spotify",parts[0],parts[1])
    } else if(host in listOf("youtube.com","www.youtube.com","m.youtube.com","youtu.be")) {
        val id=when {
            host=="youtu.be" -> path.singleOrNull()
            path.firstOrNull() in listOf("embed","shorts","live") -> path.getOrNull(1)
            path==listOf("watch") -> query["v"]
            else -> null
        }
        if(id!=null && id.matches(Regex("[A-Za-z0-9_-]{11}"))) MusicLink("YouTube","video",id)
        else query["list"]?.takeIf { path==listOf("playlist") && it.matches(Regex("[A-Za-z0-9_-]{10,100}")) }?.let { MusicLink("YouTube","playlist",it) }
    } else null
}.getOrNull()

internal fun musicSearchUrl(platform: String,query: String): String {
    val encoded=URLEncoder.encode(query.trim().ifBlank {"范丞丞 Adam Fan"},"UTF-8").replace("+","%20")
    return if(platform=="Spotify") "https://open.spotify.com/search/$encoded" else "https://www.youtube.com/results?search_query=$encoded"
}
