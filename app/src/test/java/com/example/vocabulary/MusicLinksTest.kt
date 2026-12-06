package com.example.vocabulary

import org.junit.Assert.*
import org.junit.Test

class MusicLinksTest {
    @Test fun normalizesOfficialShareLinksWithoutTracking() {
        val short=parseMusicLink("https://youtu.be/XrpKSZPfIkY?si=tracking")!!
        assertEquals("https://www.youtube.com/watch?v=XrpKSZPfIkY",short.url)
        assertEquals(short,parseMusicLink("https://m.youtube.com/watch?v=XrpKSZPfIkY&list=other"))
        val spotify=parseMusicLink("https://open.spotify.com/intl-tw/track/0Lr4kGOYn9l83EjuK6cZFQ?si=123")!!
        assertEquals("track",spotify.kind)
        assertEquals("https://open.spotify.com/embed/track/0Lr4kGOYn9l83EjuK6cZFQ?theme=0",spotify.embed)
    }
    @Test fun acceptsPlaylistsAndArtistsAndKeepsVideoPreferred() {
        assertEquals("playlist",parseMusicLink("https://open.spotify.com/playlist/63nHLPX2z12YmSyNQqWuGB")!!.kind)
        assertEquals("artist",parseMusicLink("https://open.spotify.com/artist/1E4g32yGNzPxk7GOhJBulj")!!.kind)
        assertEquals("playlist",parseMusicLink("https://www.youtube.com/playlist?list=PL1234567890ab")!!.kind)
        assertEquals("video",parseMusicLink("https://www.youtube.com/watch?v=XrpKSZPfIkY&list=PL1234567890ab")!!.kind)
    }
    @Test fun rejectsSpoofedHostsUnsafeSchemesAndMalformedIds() {
        listOf("javascript:alert(1)","http://youtu.be/XrpKSZPfIkY","https://youtube.com.evil.com/watch?v=XrpKSZPfIkY","https://youtube.com@evil.com/watch?v=XrpKSZPfIkY","https://www.youtube.com:8080/watch?v=XrpKSZPfIkY","https://open.spotify.com/track/nope","https://youtu.be/wrong","https://www.youtube.com/watch?v=%22%3E%3Cscript%3E").forEach {assertNull(it,parseMusicLink(it))}
    }
    @Test fun searchEncodesInputAsData() {
        assertEquals("https://www.youtube.com/results?search_query=Adam%20Fan%20%26%20NEXT",musicSearchUrl("YouTube","Adam Fan & NEXT"))
        assertTrue(musicSearchUrl("Spotify","").startsWith("https://open.spotify.com/search/"))
    }
}
