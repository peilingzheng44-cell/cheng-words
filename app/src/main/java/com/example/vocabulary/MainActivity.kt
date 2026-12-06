package com.example.vocabulary

import android.graphics.Bitmap
import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.SystemBarStyle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import com.example.vocabulary.ui.theme.VocabularyTheme
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.util.Locale
import kotlinx.coroutines.delay

private val Ink = Color(0xFF15171B)
private val Blue = Color(0xFF48A9DF)
private val Muted = Color(0xFF8B9099)
private val Paper = Color(0xFFF8F9FA)
private val Line = Color(0xFFE9EBEE)
private val Serif = com.example.vocabulary.ui.theme.ChengLatin

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(android.graphics.Color.WHITE, android.graphics.Color.WHITE)
        )
        setContent { VocabularyTheme { VocabularyApp() } }
    }
}

@Composable
internal fun Glyph(name: String, modifier: Modifier = Modifier, color: Color = Ink) {
    Canvas(modifier.size(24.dp).semantics { contentDescription = when(name) { "star" -> "星號標記"; "volume" -> "播放發音"; "back" -> "返回"; "plus" -> "新增單字"; "play" -> "播放"; "pause" -> "暫停"; else -> name } }) {
        val s = size.width / 24f
        fun line(x: Float, y: Float, a: Float, b: Float) = drawLine(color, androidx.compose.ui.geometry.Offset(x*s,y*s), androidx.compose.ui.geometry.Offset(a*s,b*s), 1.6f*s, StrokeCap.Round)
        fun path(vararg points: Float) {
            val p = Path(); p.moveTo(points[0]*s,points[1]*s)
            for(i in 2 until points.size step 2) p.lineTo(points[i]*s,points[i+1]*s)
            drawPath(p,color,style=Stroke(1.6f*s,cap=StrokeCap.Round,join=StrokeJoin.Round))
        }
        fun circle(x: Float,y: Float,r: Float) = drawCircle(color,r*s,androidx.compose.ui.geometry.Offset(x*s,y*s),style=Stroke(1.6f*s))
        when(name) {
            "home" -> { path(3f,11f,12f,3f,21f,11f); path(5f,10f,5f,21f,10f,21f,10f,15f,14f,15f,14f,21f,19f,21f,19f,10f) }
            "book" -> { path(12f,5f,12f,21f); path(12f,6f,8f,4f,3f,4f,3f,18f,8f,18f,12f,21f,16f,18f,21f,18f,21f,4f,16f,4f,12f,6f) }
            "star" -> path(12f,2f,15f,8f,22f,9f,17f,14f,18f,21f,12f,18f,6f,21f,7f,14f,2f,9f,9f,8f,12f,2f)
            "music" -> { path(9f,17f,9f,5f,20f,3f,20f,15f); line(9f,9f,20f,7f); circle(6f,18f,3f); circle(17f,16f,3f) }
            "user" -> { circle(12f,7f,4f); path(4f,22f,4f,19f,7f,15f,17f,15f,20f,19f,20f,22f) }
            "camera" -> { path(3f,7f,7f,7f,9f,4f,15f,4f,17f,7f,21f,7f,21f,20f,3f,20f,3f,7f); circle(12f,13f,4f) }
            "folder" -> path(2f,6f,9f,6f,12f,9f,22f,9f,20f,21f,2f,21f,2f,6f)
            "headphones" -> { path(3f,17f,3f,10f,5f,5f,10f,2f,14f,2f,19f,5f,21f,10f,21f,17f); path(3f,12f,7f,12f,7f,21f,3f,21f,3f,12f); path(21f,12f,17f,12f,17f,21f,21f,21f,21f,12f) }
            "search" -> { circle(10f,10f,7f); line(15f,15f,21f,21f) }
            "back" -> path(15f,4f,7f,12f,15f,20f)
            "next" -> path(9f,5f,16f,12f,9f,19f)
            "volume" -> { path(3f,9f,7f,9f,12f,4f,12f,20f,7f,15f,3f,15f,3f,9f); path(16f,8f,18f,12f,16f,16f); path(19f,4f,22f,12f,19f,20f) }
            "plus" -> { line(12f,4f,12f,20f); line(4f,12f,20f,12f) }
            "check" -> path(4f,12f,10f,18f,21f,5f)
            "play" -> path(8f,4f,20f,12f,8f,20f,8f,4f)
            "pause" -> { line(8f,5f,8f,19f); line(16f,5f,16f,19f) }
            "close" -> { line(5f,5f,19f,19f); line(19f,5f,5f,19f) }
            "sliders" -> { line(3f,6f,21f,6f); line(3f,12f,21f,12f); line(3f,18f,21f,18f); circle(8f,6f,2f); circle(16f,12f,2f); circle(10f,18f,2f) }
            else -> { path(12f,1f,14f,10f,23f,12f,14f,14f,12f,23f,10f,14f,1f,12f,10f,10f,12f,1f) }
        }
    }
}

@Composable
internal fun IconTap(name: String, label: String, color: Color = Ink, onClick: () -> Unit) {
    IconButton(onClick = onClick) { Column(horizontalAlignment=Alignment.CenterHorizontally) { Glyph(name,color=color); if(label.isNotEmpty()) Text(label,fontSize=9.sp,color=color) } }
}

@Composable
private fun PaperCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.clip(RoundedCornerShape(20.dp)).background(Color.White).border(1.dp, Line, RoundedCornerShape(20.dp)).padding(18.dp), content=content)
}

@Composable
private fun BlueButton(text: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    Button(onClick,modifier.height(50.dp), enabled=enabled,shape=RoundedCornerShape(14.dp),colors=ButtonDefaults.buttonColors(containerColor=Blue)) { Text(text,fontWeight=FontWeight.SemiBold); Spacer(Modifier.width(8.dp)); Glyph("next",Modifier.size(16.dp),Color.White) }
}

@Composable
private fun Header(title: String, subtitle: String = "", back: (() -> Unit)? = null) {
    GothicHeader(title,subtitle,back)
}
@Composable
private fun VocabularyApp() {
    val context=LocalContext.current
    val store=remember { WordStore(context) }
    var words by remember { mutableStateOf(store.load()) }
    var reviewed by remember { mutableStateOf(store.reviewed()) }
    var page by rememberSaveable { mutableStateOf("home") }
    var detail by rememberSaveable { mutableStateOf<String?>(null) }
    var filter by rememberSaveable { mutableStateOf("全部") }
    var query by rememberSaveable { mutableStateOf("") }
    var quizMode by rememberSaveable { mutableStateOf<String?>(null) }
    var editorOpen by remember { mutableStateOf(false) }
    var editingWord by remember { mutableStateOf<Word?>(null) }
    var ttsReady by remember { mutableStateOf(false) }
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    DisposableEffect(context) {
        tts=TextToSpeech(context) { status -> if(status==TextToSpeech.SUCCESS) { tts?.language=Locale.US; ttsReady=true } }
        onDispose { tts?.stop(); tts?.shutdown() }
    }
    fun say(text: String) { if(ttsReady) tts?.speak(text,TextToSpeech.QUEUE_FLUSH,null,"word") else Toast.makeText(context,"語音引擎尚未就緒，請確認已安裝英文語音。",Toast.LENGTH_SHORT).show() }
    fun update(word: Word) { words=words.map { if(it.id==word.id) word else it }; store.save(words) }
    fun open(word: Word) { detail=word.id; reviewed=store.review(word.id) }
    fun go(next: String) { detail=null; quizMode=null; if(next=="marked") {filter="星號標記";query="";page="library"} else page=next }
    BackHandler(detail!=null || page!="home" || quizMode!=null) { when { detail!=null -> detail=null; quizMode!=null -> quizMode=null; else -> go("home") } }
    Scaffold(containerColor=Noir,contentWindowInsets=WindowInsets(0,0,0,0),bottomBar={
        if(detail==null && page!="scan" && page!="excel" && quizMode==null) ChengNavigation(page) {go(it)}
    }) { insets ->
        Box(Modifier.fillMaxSize().padding(insets).statusBarsPadding()) {
            when {
                detail!=null -> words.find { it.id==detail || it.text==detail }?.let { w -> GothicWordDetail(w,words.indexOf(w),words.size,{detail=null},{update(it)},{say(it)},{ step -> open(words[(words.indexOf(w)+step+words.size)%words.size])},{editingWord=w;editorOpen=true}) }
                quizMode!=null -> QuizScreen(quizPool(words,quizMode!!),quizMode!!,{quizMode=null},{say(it)},{reviewed=store.review(it)})
                page=="home" -> HomeScreen(words,reviewed.size,{go(it)},{open(it)},{say(it)})
                page=="library" -> GothicLibrary(words,query,{query=it},filter,{filter=it},{open(it)},{update(it)},{editingWord=null;editorOpen=true},{go("categories")},{editingWord=it;editorOpen=true},{go("excel")},{go("scan")})
                page=="categories" -> Categories(words,{go("home")}) {filter=it; query="";go("library")}
                page=="quiz" -> if(words.isEmpty()) EmptyVocabularyScreen({go("library")},{go("excel")}) else QuizMenu { mode -> val minimum=if(mode in listOf("英文選中文","中文選英文","混合挑戰")) 2 else 1; if(quizPool(words,mode).size>=minimum) quizMode=mode else Toast.makeText(context,if(minimum==2) "選擇題需要至少 2 筆含中文釋義的內容，請先編輯或匯入。" else "請先加入含中文釋義的內容；聽寫模式也可練習尚無釋義的片語。",Toast.LENGTH_LONG).show() }
                page=="scan" || page=="excel" -> ImportScreen(words,page=="scan",{go("home")}) { imported -> words=imported;store.save(words);filter="全部";query="";go("library") }
                page=="music" -> OnlineMusicScreen(words,{say(it)},{open(it)})
                page=="profile" -> ProfileScreen(words,reviewed.size,{go("library")},{go("quiz")})
            }
        }
    }
    LaunchedEffect(detail,words) {if(detail!=null&&words.none {it.id==detail||it.text==detail}) detail=null}
    if(editorOpen) WordEditor(words,editingWord,{editorOpen=false},{saved ->
        words=if(words.any {it.id==saved.id}) words.map {if(it.id==saved.id) saved else it} else words+saved
        store.save(words);editorOpen=false
    },{deleted -> words=words.filterNot {it.id==deleted.id};store.save(words);store.forget(deleted.id);reviewed=store.reviewed();if(detail==deleted.id||detail==deleted.text) detail=null;editorOpen=false})
}

@Composable
private fun HomeScreen(words: List<Word>, reviewed: Int, navigate: (String)->Unit, open: (Word)->Unit, say: (String)->Unit) {
    GothicHome(words,reviewed,navigate,open)
}
@Composable
private fun HeroArt(modifier: Modifier=Modifier, photo: Int=R.drawable.fcc_home, homeBanner: Boolean=true) {
    // Display the supplied photographs directly; the source images are unmodified.
    Box(modifier.background(Ink)) {
        Image(
            painterResource(photo), "真人照片",
            Modifier.align(Alignment.CenterEnd).fillMaxHeight().fillMaxWidth(if(homeBanner) .82f else 1f),
            contentScale=ContentScale.Crop, alignment=Alignment.TopCenter
        )
    }
}

@Composable
private fun WordRow(w: Word, open: ()->Unit, star: ()->Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color.White).border(1.dp,Line,RoundedCornerShape(16.dp)).clickable(onClick=open).padding(12.dp),verticalAlignment=Alignment.CenterVertically) {
        Box(Modifier.size(63.dp).clip(RoundedCornerShape(10.dp)).background(Brush.linearGradient(listOf(Color(0xFF17212D),Color(0xFF4B7188),Ink))),contentAlignment=Alignment.Center) {Glyph(if(w.starred) "spark" else "book",Modifier.size(33.dp),Color(0xFFB7DDF4))}
        Column(Modifier.weight(1f).padding(start=14.dp)) {Text(w.text,fontSize=22.sp,fontWeight=FontWeight.Bold,fontFamily=Serif);Text(w.phonetic,fontSize=10.sp,color=Muted,modifier=Modifier.padding(top=3.dp));Text("${w.type}  ${w.meaning}",fontSize=11.sp,color=Color(0xFF6B7280),modifier=Modifier.padding(top=5.dp)) }
        IconTap("star","",if(w.starred) Blue else Color(0xFFBEC2C8),star)
    }
}

@Composable
private fun Categories(words: List<Word>,back: ()->Unit,select: (String)->Unit) {
    val groups=(listOf("全部","不熟悉","學校考試","旅遊","生活","商業經濟","追星相關","自訂分類")+words.map {it.category}).distinct()
    Column {Header("單字分類","A PLACE FOR EVERY WORD",back);Column(Modifier.fillMaxSize().clip(RoundedCornerShape(topStart=28.dp,topEnd=28.dp)).background(Paper).verticalScroll(rememberScrollState()).padding(20.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
        Text("用喜歡的方式，整理你的世界。",color=Muted,fontSize=12.sp,modifier=Modifier.padding(vertical=8.dp))
        groups.chunked(2).forEach { row -> Row(horizontalArrangement=Arrangement.spacedBy(12.dp)) {row.forEach { g -> PaperCard(Modifier.weight(1f).height(142.dp).clickable {select(g)}) {Glyph(when(g) {"不熟悉"->"star";"追星相關"->"spark";else->"folder"},Modifier.size(32.dp),Blue);Spacer(Modifier.weight(1f));Text(if(g=="全部") "所有單字" else g,fontWeight=FontWeight.SemiBold,fontSize=14.sp);Text("${words.count {g=="全部" || g=="不熟悉" && !it.mastered || it.category==g}} words",fontSize=11.sp,color=Muted,modifier=Modifier.padding(top=4.dp)) } } } }
    } }
}

@Composable
private fun QuizMenu(start: (String)->Unit) {
    Column { Header("單字 Quiz","LITTLE CHALLENGES, BIG PROGRESS")
        Column(Modifier.fillMaxSize().clip(RoundedCornerShape(topStart=28.dp,topEnd=28.dp)).background(Paper).verticalScroll(rememberScrollState()).padding(22.dp),verticalArrangement=Arrangement.spacedBy(13.dp)) {
            Text("選擇你的練習模式",fontSize=19.sp,fontWeight=FontWeight.Bold,modifier=Modifier.padding(vertical=10.dp))
            listOf(Triple("book","英文選中文","看見單字，找到它的意思"),Triple("book","中文選英文","從意思，想起那個單字"),Triple("headphones","聽寫測驗","仔細聆聽，拼出每個字母"),Triple("star","拼字練習","將中文意思化為英文"),Triple("spark","混合挑戰","選擇與拼字交錯出題")).forEachIndexed {i,(icon,title,subtitle) ->
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Color.White).border(1.dp,Line,RoundedCornerShape(18.dp)).clickable {start(title)}.padding(20.dp),verticalAlignment=Alignment.CenterVertically) {Box(Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFFEFF6FB)),contentAlignment=Alignment.Center) {Glyph(icon,color=Blue)};Column(Modifier.weight(1f).padding(start=14.dp)) {Text(title,fontSize=16.sp,fontWeight=FontWeight.SemiBold);Text(subtitle,fontSize=10.sp,color=Muted,modifier=Modifier.padding(top=6.dp))};Text("0${i+1}",fontSize=13.sp,fontFamily=Serif,color=Muted);Glyph("next",Modifier.size(16.dp),Muted) }
            }
            Text("每次 10 題 · 跟著自己的節奏就好",Modifier.fillMaxWidth().padding(top=15.dp),textAlign=TextAlign.Center,fontSize=11.sp,color=Muted)
        }
    }
}

@Composable
private fun QuizScreen(words: List<Word>,mode: String,back: ()->Unit,say: (String)->Unit,review: (String)->Unit) {
    val questionIds=rememberSaveable {words.shuffled().take(10).map {it.id}}
    val questions=questionIds.mapNotNull {id -> words.find {it.id==id}}
    var index by rememberSaveable {mutableIntStateOf(0)}
    var score by rememberSaveable {mutableIntStateOf(0)}
    var selected by rememberSaveable {mutableStateOf<String?>(null)}
    var typed by rememberSaveable {mutableStateOf("")}
    var checked by rememberSaveable {mutableStateOf(false)}
    val done=index>=questions.size
    Column {Header(mode,if(done) "CHALLENGE COMPLETE" else "${index+1} / ${questions.size}",back)
        Column(Modifier.fillMaxSize().clip(RoundedCornerShape(topStart=28.dp,topEnd=28.dp)).background(Paper).verticalScroll(rememberScrollState()).padding(24.dp),verticalArrangement=Arrangement.spacedBy(20.dp)) {
            LinearProgressIndicator(progress={if(done) 1f else index.toFloat()/questions.size},modifier=Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(4.dp)),color=Blue,trackColor=Line)
            if(done) {Spacer(Modifier.height(25.dp));Glyph("spark",Modifier.size(64.dp).align(Alignment.CenterHorizontally),Blue);Text("每一步，都算數。",Modifier.fillMaxWidth(),fontSize=28.sp,fontFamily=Serif,textAlign=TextAlign.Center);Text("$score / ${questions.size}",Modifier.fillMaxWidth(),fontSize=54.sp,fontFamily=Serif,fontWeight=FontWeight.Bold,textAlign=TextAlign.Center,color=Blue);Text("已將這次練習加入今日學習進度",fontSize=13.sp,color=Muted);BlueButton("完成練習",Modifier.fillMaxWidth(),onClick=back)}
            else {
                val w=questions[index]
                val writing=mode=="聽寫測驗" || mode=="拼字練習" || mode=="混合挑戰" && index%2==1
                val reverse=mode=="中文選英文"
                val options=remember(w.text) {(words.filter {it.text!=w.text}.shuffled().take(3)+w).shuffled()}
                Text(if(writing) "寫下你心中的答案" else "選擇正確的答案",fontSize=11.sp,color=Muted,letterSpacing=1.sp)
                PaperCard(Modifier.fillMaxWidth()) {Text(if(mode=="聽寫測驗") "Listen carefully." else if(reverse||writing) w.meaning else w.text,Modifier.fillMaxWidth().padding(vertical=25.dp),fontSize=30.sp,fontFamily=Serif,fontWeight=FontWeight.Bold,textAlign=TextAlign.Center);if(mode=="聽寫測驗" || !writing&&!reverse) TextButton(onClick={say(w.text)},modifier=Modifier.align(Alignment.CenterHorizontally)) {Glyph("volume",color=Blue);Text(" 播放發音")} }
                if(writing) OutlinedTextField(typed,{if(!checked) typed=it},Modifier.fillMaxWidth(),enabled=!checked,label={Text("輸入英文單字")},singleLine=true,keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Ascii),shape=RoundedCornerShape(14.dp))
                else options.forEachIndexed {i,option -> val chosen=selected==option.text;val correct=checked&&option.text==w.text
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(if(chosen||correct) Color(0xFFE8F4FC) else Color.White).border(1.dp,if(chosen||correct) Blue else Line,RoundedCornerShape(14.dp)).clickable(enabled=!checked) {selected=option.text}.padding(18.dp),verticalAlignment=Alignment.CenterVertically) {Text(('A'+i).toString(),color=if(chosen||correct) Blue else Muted,fontSize=14.sp);Text(if(reverse) option.text else option.meaning,Modifier.padding(start=16.dp),fontSize=14.sp,fontFamily=if(reverse) Serif else FontFamily.Default)}
                }
                if(checked) PaperCard(Modifier.fillMaxWidth()) {val right=if(writing) phraseKey(typed)==phraseKey(w.text) else selected==w.text;Text(if(right) "答對了，繼續閃耀！" else "再記一次，就更靠近了。",color=if(right) Blue else Ink,fontWeight=FontWeight.Bold);Text("${w.text} · ${w.meaning}",fontSize=14.sp,modifier=Modifier.padding(top=9.dp));Text(w.example,fontFamily=Serif,fontSize=14.sp,color=Muted,modifier=Modifier.padding(top=8.dp))}
                BlueButton(if(checked) {if(index==questions.lastIndex) "查看成績" else "下一題"} else "確認答案",Modifier.fillMaxWidth(),enabled=checked||if(writing) typed.isNotBlank() else selected!=null) {
                    if(checked) {index++;selected=null;typed="";checked=false} else {checked=true;if(if(writing) phraseKey(typed)==phraseKey(w.text) else selected==w.text) score++;review(w.id)}
                }
            }
        }
    }
}

@Composable
internal fun MusicScreen(words: List<Word>,say: (String)->Unit,open: (Word)->Unit) {
    val context=LocalContext.current
    var player by remember {mutableStateOf<MediaPlayer?>(null)}
    var playing by remember {mutableStateOf(false)}
    var title by remember {mutableStateOf("YOUR OWN SOUNDTRACK")}
    var error by remember {mutableStateOf("")}
    var position by remember {mutableIntStateOf(0)}
    var duration by remember {mutableIntStateOf(0)}
    LaunchedEffect(player,playing) {
        while(playing) { position=runCatching {player?.currentPosition ?: 0}.getOrDefault(0);delay(300) }
    }
    val picker=rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? -> if(uri!=null) {
        runCatching {
            val p=MediaPlayer().apply {setDataSource(context,uri);prepare();setOnCompletionListener {playing=false};setOnErrorListener {_,_,_->error="音訊播放失敗，請選擇其他檔案。";playing=false;true} }
            player?.release();player=p;duration=p.duration;position=0
            title=runCatching { context.contentResolver.query(uri,arrayOf(android.provider.OpenableColumns.DISPLAY_NAME),null,null,null)?.use { cursor -> if(cursor.moveToFirst()) cursor.getString(0) else null } }.getOrNull() ?: "我的學習歌單"
            error="";playing=false
        }.onFailure {error="無法開啟音訊，請選擇支援的音樂檔案。"}
    } }
    DisposableEffect(Unit) {onDispose {player?.release()} }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Header("邊聽邊學單字","LET THE WORDS FIND THEIR RHYTHM")
        Box(Modifier.padding(horizontal=45.dp).fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(20.dp))) {HeroArt(Modifier.fillMaxSize(),R.drawable.fcc_music,false);Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent,Ink.copy(alpha=.7f)))));Text("KEEP\nGOING.",Modifier.align(Alignment.BottomStart).padding(22.dp),color=Color.White,fontSize=34.sp,fontFamily=Serif,fontWeight=FontWeight.Bold,lineHeight=35.sp)}
        Text(title,Modifier.fillMaxWidth().padding(top=22.dp),textAlign=TextAlign.Center,fontSize=15.sp,fontFamily=Serif,color=Color.White,letterSpacing=1.3.sp)
        Text("讓每一次喜歡，都有新的收穫",Modifier.fillMaxWidth().padding(top=7.dp),textAlign=TextAlign.Center,fontSize=10.sp,color=Muted)
        if(player!=null) Column(Modifier.padding(horizontal=30.dp)) {
            Slider(value=position.toFloat().coerceIn(0f,duration.coerceAtLeast(1).toFloat()),onValueChange={position=it.toInt();player?.seekTo(position)},valueRange=0f..duration.coerceAtLeast(1).toFloat(),colors=SliderDefaults.colors(thumbColor=Blue,activeTrackColor=Blue))
            Row(Modifier.fillMaxWidth()) {Text("%02d:%02d".format(position/60000,position/1000%60),color=Muted,fontSize=10.sp,modifier=Modifier.weight(1f));Text("%02d:%02d".format(duration/60000,duration/1000%60),color=Muted,fontSize=10.sp)}
        }
        Row(Modifier.fillMaxWidth().padding(12.dp),horizontalArrangement=Arrangement.Center,verticalAlignment=Alignment.CenterVertically) {
            TextButton(onClick={picker.launch("audio/*")}) {Text("匯入音樂",color=Color.White,fontSize=12.sp)}
            FilledIconButton(onClick={val p=player;if(p==null) picker.launch("audio/*") else runCatching {if(playing) p.pause() else p.start();playing=!playing}.onFailure {playing=false;error="播放失敗，請重新匯入音訊。"}},modifier=Modifier.padding(horizontal=20.dp).size(56.dp),colors=IconButtonDefaults.filledIconButtonColors(containerColor=Color.White)) {Glyph(if(playing) "pause" else "play",color=Ink)}
            TextButton(onClick={player?.seekTo(0);position=0}) {Text("重新播放",color=Color.White,fontSize=12.sp)}
        }
        if(error.isNotEmpty()) Text(error,color=Color(0xFFFFBBBB),fontSize=11.sp,modifier=Modifier.padding(horizontal=22.dp))
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(topStart=26.dp,topEnd=26.dp)).background(Paper).padding(22.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
            Text("今日靈感單字",fontSize=17.sp,fontWeight=FontWeight.Bold)
            Text("搭配自己的音樂複習；點擊喇叭聆聽單字。",fontSize=11.sp,color=Muted)
            words.filter {it.category=="追星相關" || it.text=="dream" || it.text=="brave"}.forEach {w->Row(Modifier.fillMaxWidth().clickable {open(w)}.padding(vertical=10.dp),verticalAlignment=Alignment.CenterVertically) {Text(w.text,fontFamily=Serif,fontSize=20.sp,color=Blue,modifier=Modifier.weight(1f));Text(w.meaning.substringBefore("；"),fontSize=12.sp,color=Muted);IconTap("volume","",Blue) {say(w.text)}} }
        }
    }
}

@Composable
private fun ProfileScreen(words: List<Word>,reviewed: Int,library: ()->Unit,quiz: ()->Unit) {
    val photos=rememberPhotoSettings()
    var photoSettings by remember {mutableStateOf(false)}
    if(photoSettings) PhotoSettingsDialog(photos) {photoSettings=false}
    Column {Header("我的學習旅程","MAKE ROOM FOR YOUR NEXT CHAPTER")
        Column(Modifier.fillMaxSize().clip(RoundedCornerShape(topStart=28.dp,topEnd=28.dp)).background(Paper).verticalScroll(rememberScrollState()).padding(24.dp),verticalArrangement=Arrangement.spacedBy(22.dp)) {
            PhotoStrip(Modifier.fillMaxWidth());Image(painterResource(R.drawable.fcc_photo_09),"真人照片",Modifier.size(112.dp).align(Alignment.CenterHorizontally).clip(RoundedCornerShape(28.dp)),contentScale=ContentScale.Crop,alignment=Alignment.TopCenter);Text("Keep growing,\nat your own pace.",Modifier.fillMaxWidth(),fontSize=30.sp,fontFamily=Serif,fontStyle=FontStyle.Italic,textAlign=TextAlign.Center,lineHeight=38.sp)
            PaperCard(Modifier.fillMaxWidth()) {listOf("收集的單字" to "${words.size}","已掌握" to "${words.count {it.mastered}}","星號標記" to "${words.count {it.starred}}","今日複習" to "$reviewed / 20","記憶筆記" to "${words.count {it.note.isNotBlank()}}").forEach {(label,value) -> Row(Modifier.fillMaxWidth().padding(vertical=12.dp)) {Text(label,Modifier.weight(1f),fontSize=14.sp,color=Muted);Text(value,fontSize=19.sp,fontFamily=Serif,fontWeight=FontWeight.Bold)} } }
            BlueButton("繼續學習",Modifier.fillMaxWidth(),onClick=library);OutlinedButton(onClick=quiz,modifier=Modifier.fillMaxWidth(),shape=RoundedCornerShape(14.dp)) {Text("挑戰今天的自己")}
            OutlinedButton(onClick={photoSettings=true},modifier=Modifier.fillMaxWidth()) {Text("首頁照片輪播 · ${photos.seconds} 秒 · ${if(photos.auto) "開啟" else "暫停"}")}
            Text("CHENG WORDS / VOL. 01\n所有學習紀錄儲存在此裝置",Modifier.fillMaxWidth(),fontSize=10.sp,color=Muted,textAlign=TextAlign.Center,lineHeight=20.sp)
        }
    }
}

@Composable
private fun EmptyState(title: String,subtitle: String) {Column(Modifier.fillMaxWidth().padding(vertical=45.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(14.dp)) {Glyph("book",Modifier.size(40.dp),Blue);Text(title,fontWeight=FontWeight.Bold);Text(subtitle,color=Muted,fontSize=12.sp)} }

@Preview(name = "CHENG WORDS · 首頁", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun HomePreview() {
    VocabularyTheme {
        Surface(color = Ink) { HomeScreen(starterWords, 8, {}, {}, {}) }
    }
}



fun quizPool(words: List<Word>,mode: String)=if(mode=="聽寫測驗") words else words.filter {it.meaning.isNotBlank()}

@Composable
private fun EmptyVocabularyScreen(library: ()->Unit,excel: ()->Unit) {
    Column(Modifier.fillMaxSize()) {
        GothicHeader("開始你的單字庫")
        Column(Modifier.fillMaxSize().background(Paper).padding(24.dp),verticalArrangement=Arrangement.spacedBy(18.dp)) {
            Text("還沒有可練習的內容",fontSize=22.sp,fontWeight=FontWeight.Bold)
            Text("起始單字已移除。先新增你要背的單字、長片語或完整句子，也能拍照選取範圍後透過 Excel 匯入。",fontSize=14.sp)
            Button(onClick=library,modifier=Modifier.fillMaxWidth()) {Text("新增單字／片語")}
            OutlinedButton(onClick=excel,modifier=Modifier.fillMaxWidth()) {Text("照片與 Excel 匯入")}
        }
    }
}
