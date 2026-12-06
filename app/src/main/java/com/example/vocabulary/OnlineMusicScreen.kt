package com.example.vocabulary

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.webkit.*
import android.widget.Toast
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.vocabulary.ui.theme.ChengLatin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlin.math.min
import kotlin.math.max

internal data class SavedSong(val title: String,val url: String)
private val defaultSongs=listOf(
    SavedSong("I'm Here · 范丞丞", "https://www.youtube.com/watch?v=XrpKSZPfIkY"),
    SavedSong("Adam Fan · 范丞丞", "https://open.spotify.com/artist/1E4g32yGNzPxk7GOhJBulj"),
    SavedSong("范丞丞歌單 · St", "https://open.spotify.com/playlist/63nHLPX2z12YmSyNQqWuGB")
)
private class MusicCollection(context: Context) {
    private val prefs=context.getSharedPreferences("cheng_music",0)
    fun load(): List<SavedSong> = if(!prefs.contains("links")) defaultSongs else runCatching {
        val a=JSONArray(prefs.getString("links","[]"));(0 until a.length()).mapNotNull { i ->
            val o=a.getJSONObject(i);parseMusicLink(o.optString("url"))?.let {SavedSong(o.optString("title").ifBlank {it.platform},it.url)}
        }.distinctBy {it.url}
    }.getOrDefault(emptyList())
    fun save(songs: List<SavedSong>) {
        val a=JSONArray();songs.forEach {a.put(JSONObject().put("title",it.title).put("url",it.url))};prefs.edit().putString("links",a.toString()).apply()
    }
}
private fun openMusic(context: Context,url: String) {
    runCatching {context.startActivity(Intent(Intent.ACTION_VIEW,Uri.parse(url)))}.onFailure {Toast.makeText(context,"請先安裝瀏覽器或音樂 App。",Toast.LENGTH_LONG).show()}
}
private suspend fun fetchSongTitle(link: MusicLink): String? = withContext(Dispatchers.IO) {
    runCatching {
        val base=if(link.platform=="Spotify") "https://open.spotify.com/oembed?url=" else "https://www.youtube.com/oembed?format=json&url="
        val connection=URL(base+URLEncoder.encode(link.url,"UTF-8")).openConnection() as HttpURLConnection
        try {
            connection.connectTimeout=8000;connection.readTimeout=8000
            check(connection.responseCode==200)
            val bytes=connection.inputStream.use {it.readBytesLimited(128*1024)}
            JSONObject(String(bytes,Charsets.UTF_8)).optString("title").takeIf {it.isNotBlank()}
        } finally {connection.disconnect()}
    }.getOrNull()
}
private fun java.io.InputStream.readBytesLimited(limit: Int): ByteArray {
    val out=java.io.ByteArrayOutputStream();val buffer=ByteArray(4096)
    while(true) {val n=read(buffer);if(n<0) break;check(out.size()+n<=limit);out.write(buffer,0,n)}
    return out.toByteArray()
}

@Composable
internal fun OnlineMusicScreen(words: List<Word>,say: (String)->Unit,open: (Word)->Unit) {
    val context=LocalContext.current
    val collection=remember {MusicCollection(context)}
    var songs by remember {mutableStateOf(collection.load())}
    var selected by rememberSaveable {mutableStateOf<String?>(null)}
    var search by rememberSaveable {mutableStateOf("范丞丞 Adam Fan")}
    var adding by remember {mutableStateOf(false)}
    var editing by remember {mutableStateOf<SavedSong?>(null)}
    var local by rememberSaveable {mutableStateOf(false)}
    if(local) {
        Column {TextButton(onClick={local=false}) {Text("‹ 返回線上歌單",color=Ice)};Box(Modifier.weight(1f)) {MusicScreen(words,say,open)}}
        return
    }
    Box(Modifier.fillMaxSize()) {
        GothicBackdrop(Modifier.fillMaxSize())
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            GothicHeader("邊聽邊學單字","FIND YOUR RHYTHM")
            Row(Modifier.padding(horizontal=14.dp).height(145.dp),horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                Image(painterResource(R.drawable.fcc_photo_09),"范丞丞真人照片",Modifier.width(126.dp).fillMaxHeight().border(4.dp,Color.White).padding(4.dp),contentScale=ContentScale.Crop,alignment=Alignment.TopCenter)
                Column(Modifier.weight(1f).align(Alignment.CenterVertically)) {
                    Text("KEEP\nGOING",fontFamily=ChengLatin,fontSize=29.sp,lineHeight=30.sp,color=Color.White,fontWeight=FontWeight.Bold)
                    Text("范丞丞 · Adam Fan",color=Ice,fontSize=11.sp,modifier=Modifier.padding(top=10.dp))
                    Text("把喜歡，唱進每一天。",color=Color.LightGray,fontSize=10.sp,modifier=Modifier.padding(top=5.dp))
                }
            }
            Spacer(Modifier.height(14.dp))
            Column(Modifier.fillMaxWidth().background(Color(0xFFFCFCFC),RoundedCornerShape(topStart=18.dp,topEnd=18.dp)).padding(14.dp),verticalArrangement=Arrangement.spacedBy(9.dp)) {
                OutlinedTextField(search,{search=it},label={Text("歌名、歌手或歌單")},singleLine=true,modifier=Modifier.fillMaxWidth(),shape=RoundedCornerShape(10.dp))
                Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick={openMusic(context,musicSearchUrl("Spotify",search))},modifier=Modifier.weight(1f)) {Text("Spotify 搜尋",fontSize=11.sp)}
                    OutlinedButton(onClick={openMusic(context,musicSearchUrl("YouTube",search))},modifier=Modifier.weight(1f)) {Text("YouTube 搜尋",fontSize=11.sp)}
                }
                Row(verticalAlignment=Alignment.CenterVertically) {Text("我的線上歌單",fontSize=16.sp,fontWeight=FontWeight.Bold,modifier=Modifier.weight(1f));TextButton(onClick={editing=null;adding=true}) {Text("＋ 貼上連結",fontSize=12.sp)}}
                Text("搜尋後複製分享連結，即可加入歌曲或整份歌單。",fontSize=10.sp,color=Color.Gray)
                selected?.let {url -> parseMusicLink(url)?.let {link ->
                    Text(songs.find {it.url==url}?.title ?: link.platform,fontWeight=FontWeight.Bold,fontSize=14.sp)
                    OfficialMusicPlayer(link)
                    Row(horizontalArrangement=Arrangement.spacedBy(7.dp)) {
                        TextButton(onClick={openMusic(context,link.url)},modifier=Modifier.weight(1f)) {Text("在 ${link.platform} 開啟 ↗",fontSize=12.sp)}
                        TextButton(onClick={selected=null}) {Text("關閉播放器",fontSize=11.sp)}
                    }
                }}
                songs.forEachIndexed {i,song ->
                    val link=parseMusicLink(song.url) ?: return@forEachIndexed
                    Row(Modifier.fillMaxWidth().border(.5.dp,if(selected==song.url) Ice else Color(0xFFE0E2E3),RoundedCornerShape(8.dp)).clickable {selected=song.url}.padding(7.dp),verticalAlignment=Alignment.CenterVertically) {
                        Image(painterResource(chengPhotos[(i*3+2)%chengPhotos.size]),"",Modifier.size(48.dp,54.dp).clip(RoundedCornerShape(3.dp)),contentScale=ContentScale.Crop,alignment=Alignment.TopCenter)
                        Column(Modifier.weight(1f).padding(horizontal=10.dp)) {Text(song.title,fontSize=13.sp,fontWeight=FontWeight.Bold);Text("${link.platform} · ${if(link.kind=="playlist") "歌單" else if(link.kind=="artist") "歌手" else "歌曲／專輯"}",color=Color.Gray,fontSize=10.sp,modifier=Modifier.padding(top=4.dp))}
                        IconButton(onClick={selected=song.url}) {Glyph("play",color=Ice)}
                        TextButton(onClick={editing=song;adding=true},contentPadding=PaddingValues(0.dp),modifier=Modifier.width(32.dp)) {Text("⋮",fontSize=22.sp,color=Noir)}
                    }
                }
                if(songs.isEmpty()) Text("貼上 Spotify 或 YouTube 分享連結，建立自己的歌單。",fontSize=12.sp)
                Text("由官方播放器提供內容；完整播放、登入及地區限制依平台規則。",fontSize=10.sp,color=Color.Gray)
                TextButton(onClick={local=true}) {Text("播放手機裡的音樂檔案",fontSize=12.sp)}
                HorizontalDivider()
                Text("邊聽邊複習",fontWeight=FontWeight.Bold,fontSize=15.sp)
                if(words.isEmpty()) Text("先把喜歡的單字或片語加入單字庫。",fontSize=12.sp,color=Color.Gray)
                words.filter {it.starred || it.category=="追星相關"}.ifEmpty {words.take(5)}.take(20).forEach {w ->
                    Row(Modifier.fillMaxWidth().clickable {open(w)}.padding(vertical=4.dp),verticalAlignment=Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {Text(w.text,fontFamily=ChengLatin,color=Ice,fontSize=17.sp);Text(w.meaning,fontSize=11.sp,color=Color.Gray)}
                        IconTap("volume","",Ice) {say(w.text)}
                    }
                }
            }
            PhotoStrip(Modifier.fillMaxWidth())
        }
    }
    if(adding) SongEditor(editing,{adding=false},{saved ->
        songs=songs.filterNot {it.url==editing?.url || it.url==saved.url}+saved
        collection.save(songs);adding=false;selected=saved.url
    },{deleted -> songs=songs.filterNot {it.url==deleted.url};collection.save(songs);if(selected==deleted.url) selected=null;adding=false})
}

@Composable
private fun SongEditor(song: SavedSong?,dismiss: ()->Unit,save: (SavedSong)->Unit,delete: (SavedSong)->Unit) {
    var url by remember {mutableStateOf(song?.url.orEmpty())}
    var title by remember {mutableStateOf(song?.title.orEmpty())}
    var error by remember {mutableStateOf("")}
    var fetching by remember {mutableStateOf(false)}
    val scope=rememberCoroutineScope()
    AlertDialog(onDismissRequest=dismiss,title={Text(if(song==null) "加入歌曲／歌單" else "編輯歌曲")},text={Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(url,{url=it;error=""},label={Text("Spotify／YouTube 分享連結")},modifier=Modifier.fillMaxWidth(),minLines=2)
        OutlinedTextField(title,{title=it},label={Text("顯示名稱（可自訂）")},modifier=Modifier.fillMaxWidth())
        TextButton(enabled=!fetching,onClick={
            val link=parseMusicLink(url)
            if(link==null) error="請貼上完整的 Spotify 或 YouTube HTTPS 連結。" else {
                fetching=true;scope.launch {
                    val fetched=fetchSongTitle(link);fetching=false
                    if(fetched!=null) title=fetched else error="暫時讀不到名稱，可自行填寫後加入。"
                }
            }
        }) {Text(if(fetching) "讀取中…" else "從平台讀取名稱")}
        if(error.isNotEmpty()) Text(error,fontSize=11.sp,color=MaterialTheme.colorScheme.error)
        if(song!=null) TextButton(onClick={delete(song)}) {Text("從歌單移除",color=MaterialTheme.colorScheme.error)}
    }},confirmButton={TextButton(enabled=!fetching,onClick={val link=parseMusicLink(url);if(link==null) error="請貼上有效的 Spotify 或 YouTube 連結。" else save(SavedSong(title.trim().ifBlank {link.platform+" "+link.kind},link.url))}) {Text("儲存")}},dismissButton={TextButton(onClick=dismiss) {Text("取消")}})
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun OfficialMusicPlayer(link: MusicLink) {
    val context=LocalContext.current
    val lifecycle=LocalLifecycleOwner.current.lifecycle
    val view=LocalView.current
    var resumed by remember {mutableStateOf(lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))}
    var visible by remember {mutableStateOf(true)}
    var webError by remember(link.url) {mutableStateOf(false)}
    DisposableEffect(lifecycle) {
        val observer=LifecycleEventObserver {_,_ -> resumed=lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)}
        lifecycle.addObserver(observer);onDispose {lifecycle.removeObserver(observer)}
    }
    // Removing the WebView stops playback when scrolled away, backgrounded, or leaving this screen.
    Box(Modifier.fillMaxWidth().height(if(link.platform=="YouTube") 230.dp else 352.dp).onGloballyPositioned {coordinates ->
        val bounds=coordinates.boundsInWindow();visible=(min(bounds.bottom,view.height.toFloat())-max(bounds.top,0f))>bounds.height*.5f
    }.background(Noir)) {
        if(resumed && visible) key(link.url) {
            AndroidView(factory={
                WebView(context).apply {
                    setBackgroundColor(android.graphics.Color.BLACK)
                    settings.javaScriptEnabled=true;settings.domStorageEnabled=true
                    settings.allowFileAccess=false;settings.allowContentAccess=false
                    settings.mediaPlaybackRequiresUserGesture=true
                    webChromeClient=WebChromeClient()
                    webViewClient=object: WebViewClient() {
                        override fun shouldOverrideUrlLoading(view: WebView,request: WebResourceRequest): Boolean {
                            if(!request.isForMainFrame) return false
                            val target=request.url
                            if(target.scheme=="https" && target.host in listOf("www.youtube.com","youtube.com","open.spotify.com","accounts.spotify.com")) return false
                            if(target.scheme in listOf("https","spotify")) openMusic(context,target.toString())
                            return true
                        }
                        override fun onReceivedError(view: WebView,request: WebResourceRequest,error: WebResourceError) {if(request.isForMainFrame) webError=true}
                    }
                    loadUrl(link.embed,mapOf("Referer" to "https://com.example.vocabulary/"))
                }
            },modifier=Modifier.fillMaxSize(),onRelease={it.stopLoading();it.loadUrl("about:blank");it.onPause();it.removeAllViews();it.destroy()})
        } else Text("回到此處即可載入官方播放器",color=Color.White,fontSize=12.sp,modifier=Modifier.align(Alignment.Center))
    }
    if(webError) Text("播放器載入失敗，請檢查網路或使用下方官方開啟按鈕。",fontSize=11.sp,color=MaterialTheme.colorScheme.error)
}
