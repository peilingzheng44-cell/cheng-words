package com.example.vocabulary

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.vocabulary.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

internal val Noir = Color(0xFF080B0E)
internal val Ice = Color(0xFF63BDE2)
private val Silver = Color(0xFFE5E7E8)
private val Cobalt = Color(0xFF19506B)

@Composable
internal fun GothicBackdrop(modifier: Modifier=Modifier) {
    Box(modifier.background(Noir)) {
        Image(painterResource(R.drawable.gothic_texture),null,Modifier.fillMaxSize().alpha(.16f),contentScale=ContentScale.Crop,alignment=Alignment.TopCenter)
        Canvas(Modifier.fillMaxSize()) {
            val w=size.width; val h=size.height
            val links=(w/6.dp.toPx()).toInt()
            if(h>95.dp.toPx()) for(i in 0..links) {
                val x=i*6.dp.toPx()-5.dp.toPx()
                val y=5.dp.toPx()+kotlin.math.sin((x/w*Math.PI).toFloat())*14.dp.toPx()
                rotate(if(i%2==0) 24f else -18f,Offset(x,y)) {
                    drawOval(Color(0xFF9CA5AF),Offset(x,y),androidx.compose.ui.geometry.Size(9.dp.toPx(),5.dp.toPx()),style=Stroke(1.1.dp.toPx()))
                    drawOval(Color.White.copy(alpha=.6f),Offset(x+1.dp.toPx(),y+.5.dp.toPx()),androidx.compose.ui.geometry.Size(7.dp.toPx(),3.dp.toPx()),style=Stroke(.35.dp.toPx()))
                }
            }
            for(i in 0..9) {
                val y=h*.14f+i*12.dp.toPx()
                drawLine(Ice.copy(alpha=.24f),Offset(w,y),Offset(w-75.dp.toPx()+i*5.dp.toPx(),h*.05f),.45.dp.toPx())
                drawLine(Ice.copy(alpha=.16f),Offset(w,y),Offset(w-60.dp.toPx(),y+40.dp.toPx()),.4.dp.toPx())
            }
            listOf(Offset(w*.1f,h*.18f),Offset(w*.88f,h*.64f),Offset(w*.07f,h*.9f)).forEach { o ->
                drawLine(Color.White.copy(alpha=.8f),o-Offset(0f,8.dp.toPx()),o+Offset(0f,8.dp.toPx()),.6.dp.toPx())
                drawLine(Color.White.copy(alpha=.8f),o-Offset(4.dp.toPx(),0f),o+Offset(4.dp.toPx(),0f),.6.dp.toPx())
            }
        }
    }
}

@Composable
internal fun ChromeCharm(kind: String="star",modifier: Modifier=Modifier) {
    Canvas(modifier) {
        val w=size.width; val h=size.height
        val p=Path()
        when(kind) {
            "heart" -> {
                p.moveTo(w*.5f,h*.86f)
                p.cubicTo(w*.3f,h*.7f,w*.03f,h*.46f,w*.14f,h*.24f)
                p.cubicTo(w*.24f,h*.04f,w*.45f,h*.1f,w*.5f,h*.29f)
                p.cubicTo(w*.6f,h*.07f,w*.82f,h*.03f,w*.9f,h*.25f)
                p.cubicTo(w*.99f,h*.48f,w*.68f,h*.74f,w*.5f,h*.86f)
                p.close()
            }
            "cross" -> {
                p.moveTo(w*.43f,h*.02f);p.lineTo(w*.58f,h*.02f);p.lineTo(w*.61f,h*.28f)
                p.lineTo(w*.85f,h*.25f);p.lineTo(w*.88f,h*.42f);p.lineTo(w*.59f,h*.44f)
                p.lineTo(w*.6f,h*.96f);p.lineTo(w*.43f,h*.96f);p.lineTo(w*.44f,h*.44f)
                p.lineTo(w*.13f,h*.43f);p.lineTo(w*.13f,h*.26f);p.lineTo(w*.43f,h*.29f);p.close()
            }
            else -> {
                p.moveTo(w*.5f,0f);p.lineTo(w*.57f,h*.38f);p.lineTo(w*.87f,h*.12f)
                p.lineTo(w*.62f,h*.43f);p.lineTo(w,h*.5f);p.lineTo(w*.61f,h*.57f)
                p.lineTo(w*.88f,h*.88f);p.lineTo(w*.57f,h*.62f);p.lineTo(w*.5f,h)
                p.lineTo(w*.43f,h*.62f);p.lineTo(w*.12f,h*.88f);p.lineTo(w*.38f,h*.57f)
                p.lineTo(0f,h*.5f);p.lineTo(w*.38f,h*.43f);p.lineTo(w*.12f,h*.12f)
                p.lineTo(w*.43f,h*.38f);p.close()
            }
        }
        drawPath(p,Brush.linearGradient(listOf(Color.White,Color(0xFF5B6269),Color.White,Color(0xFF262D33),Color(0xFFDFECF5))))
        drawPath(p,Color.White.copy(alpha=.95f),style=Stroke(1.2.dp.toPx()))
        if(kind=="heart") {
            val inner=Path();inner.moveTo(w*.5f,h*.74f);inner.cubicTo(w*.27f,h*.5f,w*.15f,h*.31f,w*.3f,h*.22f)
            drawPath(inner,Color.White.copy(alpha=.8f),style=Stroke(1.6.dp.toPx()))
        } else drawLine(Color.White,Offset(w*.5f,h*.12f),Offset(w*.5f,h*.84f),.8.dp.toPx())
    }
}

@Composable
internal fun GothicHeader(title: String,subtitle: String="CHENG WORDS",back: (() -> Unit)?=null) {
    Box(Modifier.fillMaxWidth().height(100.dp)) {
        GothicBackdrop(Modifier.fillMaxSize())
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Noir.copy(alpha=.2f),Noir.copy(alpha=.35f)))))
        ChromeCharm("cross",Modifier.align(Alignment.TopEnd).padding(end=9.dp).size(37.dp,67.dp).rotate(16f))
        if(back!=null) IconTap("back","",Color.White,back)
        Column(Modifier.align(Alignment.Center).padding(top=8.dp),horizontalAlignment=Alignment.CenterHorizontally) {
            Text("✦ $title ✦",fontSize=25.sp,fontWeight=FontWeight.Bold,color=Color.White,letterSpacing=2.sp)
            Text(subtitle,color=Color.White.copy(alpha=.8f),fontFamily=ChengLatin,fontSize=9.sp,letterSpacing=2.sp,modifier=Modifier.padding(top=7.dp))
        }
    }
}

@Composable
internal fun FrostButton(text: String,modifier: Modifier=Modifier,onClick: ()->Unit) {
    Row(modifier.height(43.dp).clip(RoundedCornerShape(10.dp)).background(Brush.verticalGradient(listOf(Color(0xFF91D8F2),Color(0xFF55B3DD)))).border(.7.dp,Color(0xFFB9E8FA),RoundedCornerShape(10.dp)).clickable(onClick=onClick).padding(horizontal=14.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.Center) {
        Text("✧",fontSize=22.sp,color=Color.White)
        Text(text,Modifier.weight(1f),fontSize=14.sp,fontWeight=FontWeight.Medium,color=Color.White,textAlign=TextAlign.Center,letterSpacing=1.sp)
        Text("✧",fontSize=22.sp,color=Color.White)
    }
}

@Composable
internal fun ChengNavigation(page: String,navigate: (String)->Unit) {
    Row(Modifier.fillMaxWidth().background(Color.White).navigationBarsPadding().padding(top=8.dp,bottom=7.dp),horizontalArrangement=Arrangement.SpaceAround) {
        listOf(Triple("home","home","首頁"),Triple("library","book","單字庫"),Triple("quiz","star","挑戰"),Triple("profile","user","我的")).forEach { (id,icon,label) ->
            Column(Modifier.weight(1f).clickable {navigate(id)}.padding(vertical=4.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(3.dp)) {
                Glyph(icon,Modifier.size(22.dp),if(page==id) Ice else Noir)
                Text(label,color=if(page==id) Ice else Noir,fontSize=9.sp,fontWeight=if(page==id) FontWeight.Bold else FontWeight.Normal)
            }
        }
    }
}

@Composable
internal fun GothicHome(words: List<Word>,reviewed: Int,navigate: (String)->Unit,open: (Word)->Unit) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val scale=(maxHeight.value/630f).coerceIn(.72f,1.1f)
        GothicBackdrop(Modifier.fillMaxSize())
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal=9.dp)) {
            Box(Modifier.fillMaxWidth().height((83*scale).dp)) {
                Column(Modifier.align(Alignment.Center).padding(top=5.dp),horizontalAlignment=Alignment.CenterHorizontally) {
                    Text("✦",fontSize=13.sp,color=Silver,lineHeight=13.sp)
                    Text("CHENG WORDS",fontFamily=ChengGothic,fontSize=(31*scale).sp,color=Color.White,letterSpacing=.2.sp,lineHeight=(35*scale).sp)
                    Text("承 光 單 字 簿",color=Color.White,fontSize=(10*scale).sp,lineHeight=(13*scale).sp,letterSpacing=3.sp)
                }
                Text("FCC",Modifier.align(Alignment.CenterStart).padding(start=12.dp),fontFamily=ChengLatin,color=Color.White,fontSize=8.sp)
                Text("0616",Modifier.align(Alignment.CenterEnd).padding(end=14.dp),fontFamily=ChengLatin,color=Color.White,fontSize=8.sp)
                ChromeCharm("star",Modifier.align(Alignment.BottomStart).size(30.dp))
            }
            BannerCarousel(Modifier.fillMaxWidth().height((195*scale).dp))
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Color(0xFFFCFCFB)).padding(horizontal=14.dp,vertical=(8*scale).dp).clickable {words.firstOrNull()?.let(open) ?: navigate("library")}) {
                Row(verticalAlignment=Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("今日學習進度",fontSize=(12*scale).sp,fontWeight=FontWeight.Bold,color=Noir)
                        Row(verticalAlignment=Alignment.Bottom) {
                            Text("%02d".format(reviewed),fontFamily=ChengLatin,fontWeight=FontWeight.Bold,fontSize=(31*scale).sp,lineHeight=(40*scale).sp)
                            Text(" / 20",fontFamily=ChengLatin,fontSize=(23*scale).sp,modifier=Modifier.padding(bottom=2.dp))
                        }
                        LinearProgressIndicator(progress={(reviewed/20f).coerceIn(0f,1f)},Modifier.fillMaxWidth(.93f).height(5.dp).clip(RoundedCornerShape(5.dp)),color=Ice,trackColor=Color(0xFFE4E7E9),drawStopIndicator={})
                    }
                    Column(Modifier.width((108*scale).dp),horizontalAlignment=Alignment.End) {
                        Text(SimpleDateFormat("yyyy.MM.dd",Locale.US).format(Date()),fontFamily=ChengLatin,fontSize=(8*scale).sp,color=Color.Gray)
                        Text("持續喜歡\n會成為更勇敢的自己",fontSize=(8.5f*scale).sp,lineHeight=(13*scale).sp,modifier=Modifier.padding(top=8.dp))
                        ChromeCharm("heart",Modifier.padding(top=3.dp).size((20*scale).dp))
                    }
                }
                HorizontalDivider(Modifier.padding(top=(10*scale).dp,bottom=(7*scale).dp),color=Color(0xFFE4E5E5))
                Row(Modifier.fillMaxWidth()) {
                    listOf(Triple("${words.size}","累積單字","book"),Triple("${words.count {it.starred}}","已收藏","star"),Triple("${words.count {it.mastered}}","掌握天數","spark")).forEachIndexed { i,(count,label,_) ->
                        Row(Modifier.weight(1f),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.Center) {
                            if(i!=0) Box(Modifier.width(.5.dp).height((29*scale).dp).background(Color.LightGray))
                            ChromeCharm("star",Modifier.padding(horizontal=5.dp).size((15*scale).dp))
                            Column(Modifier.weight(1f),horizontalAlignment=Alignment.CenterHorizontally) {Text(count,fontFamily=ChengLatin,fontWeight=FontWeight.Bold,fontSize=(18*scale).sp,lineHeight=(20*scale).sp);Text(if(i==2) "已掌握" else label,fontSize=(8*scale).sp,lineHeight=(12*scale).sp)}
                        }
                    }
                }
            }
            Spacer(Modifier.height((8*scale).dp))
            HomeRibbon("追光單字","用喜歡的句子記憶","追星相關 · 靈感收藏",true,Modifier.height((59*scale).dp)) {navigate("music")}
            Spacer(Modifier.height((7*scale).dp))
            HomeRibbon("學期核心","小小單字，堅定的進步","複習重要單字",false,Modifier.height((59*scale).dp)) {navigate("categories")}
            Spacer(Modifier.height((7*scale).dp))
            FrostButton(if(words.isEmpty()) "新增內容，開始學習 →" else "開始學習 →",Modifier.fillMaxWidth()) {words.firstOrNull()?.let(open) ?: navigate("library")}
            Row(Modifier.fillMaxWidth().padding(top=2.dp,bottom=3.dp),horizontalArrangement=Arrangement.Center) {
                Text("拍照掃描",Modifier.clickable {navigate("scan")}.padding(horizontal=10.dp,vertical=5.dp),color=Color.White,fontSize=9.sp)
                Text("✧",color=Ice,fontSize=10.sp,modifier=Modifier.padding(top=4.dp))
                Text("單字測驗",Modifier.clickable {navigate("quiz")}.padding(horizontal=10.dp,vertical=5.dp),color=Color.White,fontSize=9.sp)
            }
        }
    }
}

@Composable
private fun HomeRibbon(title: String,subtitle: String,caption: String,dark: Boolean,modifier: Modifier,onClick: ()->Unit) {
    Box(modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(if(dark) Noir else Color.White).clickable(onClick=onClick)) {
        if(dark) GothicBackdrop(Modifier.fillMaxSize()) else Image(painterResource(R.drawable.gothic_paper),null,Modifier.fillMaxSize(),contentScale=ContentScale.Crop)
        Image(painterResource(if(dark) R.drawable.fcc_photo_07 else R.drawable.fcc_photo_12),null,Modifier.align(Alignment.CenterEnd).fillMaxHeight().width(78.dp).alpha(if(dark) .45f else .65f),contentScale=ContentScale.Crop,alignment=Alignment.TopCenter)
        Row(Modifier.fillMaxSize().padding(5.dp),verticalAlignment=Alignment.CenterVertically) {
            if(dark) Image(painterResource(R.drawable.fcc_photo_03),"真人照片",Modifier.fillMaxHeight().width(66.dp).clip(RoundedCornerShape(5.dp)),contentScale=ContentScale.Crop,alignment=Alignment.TopCenter)
            else ChromeCharm("star",Modifier.size(48.dp))
            Column(Modifier.weight(1f).padding(start=9.dp)) {
                Text(title,color=if(dark) Color.White else Noir,fontWeight=FontWeight.Bold,fontSize=16.sp,letterSpacing=2.sp)
                Text(subtitle,color=if(dark) Color.White else Noir,fontSize=8.sp,lineHeight=12.sp,modifier=Modifier.padding(top=2.dp))
                Text(caption,color=if(dark) Color.LightGray else Color.Gray,fontSize=7.sp,lineHeight=10.sp)
            }
            Box(Modifier.padding(horizontal=6.dp).size(26.dp).border(1.dp,if(dark) Color.White else Noir,RoundedCornerShape(30.dp)).background(if(dark) Color.Transparent else Noir,RoundedCornerShape(30.dp)),contentAlignment=Alignment.Center) {Glyph("play",Modifier.size(13.dp),Color.White)}
        }
    }
}

@Composable
internal fun GothicLibrary(words: List<Word>,query: String,onQuery: (String)->Unit,filter: String,onFilter: (String)->Unit,open: (Word)->Unit,update: (Word)->Unit,add: ()->Unit,categories: ()->Unit,edit: (Word)->Unit,transfer: ()->Unit,scan: ()->Unit) {
    var menu by remember {mutableStateOf(false)}
    Box(Modifier.fillMaxSize()) {
        GothicBackdrop(Modifier.fillMaxSize())
        Column(Modifier.fillMaxSize()) {
            GothicHeader("我的單字庫")
            Column(Modifier.weight(1f).padding(horizontal=8.dp).clip(RoundedCornerShape(topStart=18.dp,topEnd=18.dp)).background(Color(0xFFFCFCFC)).padding(horizontal=12.dp)) {
                Row(Modifier.fillMaxWidth().padding(top=14.dp,bottom=9.dp),verticalAlignment=Alignment.CenterVertically) {
                    OutlinedTextField(query,onQuery,Modifier.weight(1f).height(46.dp),singleLine=true,placeholder={Text("搜尋單字",fontSize=11.sp)},leadingIcon={Glyph("search",Modifier.size(16.dp),Color.Gray)},shape=RoundedCornerShape(8.dp),colors=OutlinedTextFieldDefaults.colors(unfocusedBorderColor=Color.Transparent,focusedBorderColor=Ice,unfocusedContainerColor=Color(0xFFF0F0F0),focusedContainerColor=Color(0xFFF0F0F0)))
                    Box {IconTap("sliders","",Noir) {menu=true};DropdownMenu(menu,{menu=false}) {DropdownMenuItem(text={Text("Excel 匯入／匯出")},onClick={menu=false;transfer()});DropdownMenuItem(text={Text("拍照選取範圍")},onClick={menu=false;scan()});listOf("全部","不熟悉","已掌握","星號標記").forEach { item -> DropdownMenuItem(text={Text(item)},onClick={onFilter(item);menu=false}) };DropdownMenuItem(text={Text("單字分類")},onClick={menu=false;categories()})} }
                }
                Row(horizontalArrangement=Arrangement.spacedBy(7.dp),modifier=Modifier.padding(bottom=9.dp)) {
                    listOf("全部" to "全部","追光單字" to "追星相關","已收藏" to "星號標記").forEach {(label,value) ->
                        Text(label,Modifier.clip(RoundedCornerShape(20.dp)).background(if(filter==value) Ice else Color(0xFFF0F0F0)).clickable {onFilter(value)}.padding(horizontal=16.dp,vertical=6.dp),fontSize=10.sp,color=if(filter==value) Color.White else Noir)
                    }
                }
                if(filter !in listOf("全部","追星相關","星號標記")) TextButton(onClick={onFilter("全部")}) {Text("$filter ×",fontSize=10.sp)}
                val visible=words.filter { w -> (filter=="全部" || filter=="不熟悉"&&!w.mastered || filter=="已掌握"&&w.mastered || filter=="星號標記"&&w.starred || filter==w.category) && (w.text.contains(query,true)||w.meaning.contains(query)||w.note.contains(query)) }
                LazyColumn(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(6.dp),contentPadding=PaddingValues(bottom=7.dp)) {
                    if(visible.isEmpty()) item {Column(Modifier.padding(vertical=22.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {Text(if(words.isEmpty()) "尚無內容：新增單字、長片語或完整句子。" else "尚無符合的內容",fontSize=14.sp,color=Color.Gray);OutlinedButton(onClick=transfer) {Text("Excel 匯入／匯出")};OutlinedButton(onClick=scan) {Text("拍照選取範圍")}}}
                    itemsIndexed(visible,key={_,w->w.id}) { i,w -> GothicWordRow(w,i,{open(w)},{update(w.copy(starred=!w.starred))},{edit(w)}) }
                }
                FrostButton("＋ 新增單字／片語",Modifier.fillMaxWidth().padding(bottom=8.dp),add)
            }
        }
    }
}

@Composable
private fun GothicWordRow(w: Word,index: Int,open: ()->Unit,star: ()->Unit,edit: ()->Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min=87.dp).clip(RoundedCornerShape(8.dp)).border(.5.dp,Color(0xFFECEDEE),RoundedCornerShape(8.dp)).clickable(onClick=open).padding(5.dp),verticalAlignment=Alignment.CenterVertically) {
        Box(Modifier.size(68.dp,73.dp).clip(RoundedCornerShape(7.dp))) {
            Image(painterResource(R.drawable.gothic_texture),null,Modifier.fillMaxSize(),contentScale=ContentScale.Crop,alignment=if(index%2==0) Alignment.TopEnd else Alignment.BottomStart)
            ChromeCharm(when(index%3) {1->"heart";2->"cross";else->"star"},Modifier.align(Alignment.Center).size(52.dp).rotate(if(index%2==0) -12f else 10f))
        }
        Column(Modifier.weight(1f).padding(start=10.dp)) {
            Text(w.text,fontFamily=ChengLatin,fontWeight=FontWeight.Bold,fontSize=if(w.text.length>35) 16.sp else 20.sp,color=Noir)
            if(w.phonetic.isNotBlank()) Text(w.phonetic,fontFamily=ChengChinese,fontSize=9.sp,color=Color(0xFF60646A),maxLines=1)
            Row(Modifier.padding(top=4.dp),verticalAlignment=Alignment.CenterVertically) {
                Text(w.type,Modifier.clip(RoundedCornerShape(6.dp)).background(Color(0xFFECF7FB)).padding(horizontal=4.dp),color=Ice,fontSize=9.sp)
                Text(" ${w.meaning}",fontSize=10.sp,color=Color(0xFF52575D),maxLines=1)
            }
        }
        IconButton(onClick=star,modifier=Modifier.size(33.dp)) {
            Text(if(w.starred) "★" else "☆",fontFamily=ChengChinese,fontSize=24.sp,color=if(w.starred) Ice else Color.Gray,modifier=Modifier.semantics {contentDescription="星號標記"})
        }
        IconButton(onClick=edit,modifier=Modifier.size(25.dp).semantics {contentDescription="編輯或刪除 ${w.text}"}) {Text("⋮",fontSize=20.sp,color=Noir)}
    }
}

@Composable
internal fun GothicWordDetail(w: Word,index: Int,total: Int,close: ()->Unit,update: (Word)->Unit,say: (String)->Unit,next: (Int)->Unit,edit: ()->Unit) {
    var flipped by rememberSaveable(w.text) {mutableStateOf(false)}
    var notes by remember {mutableStateOf(false)}
    var editMeaning by remember {mutableStateOf(false)}
    var draftNote by remember(w.text,w.note) {mutableStateOf(w.note)}
    var draftMeaning by remember(w.text,w.meaning) {mutableStateOf(w.meaning)}
    Box(Modifier.fillMaxSize().background(Color.White)) {
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f).fillMaxWidth()) {
                GothicBackdrop(Modifier.fillMaxSize())
                Column(Modifier.fillMaxSize().padding(horizontal=13.dp)) {
                    Box(Modifier.fillMaxWidth().height(103.dp)) {
                        IconButton(onClick=close,modifier=Modifier.align(Alignment.CenterStart)) {Glyph("back",color=Color.White)}
                        Column(Modifier.align(Alignment.Center),horizontalAlignment=Alignment.CenterHorizontally) {
                            Text("♛",fontSize=21.sp,color=Silver,lineHeight=23.sp)
                            Text("✦ 今日單字 ✦",color=Color.White,fontSize=27.sp,fontWeight=FontWeight.Bold,letterSpacing=2.sp)
                            Text("${(index+1).toString().padStart(2,'0')} / $total",color=Color.White,fontFamily=ChengLatin,fontSize=12.sp,modifier=Modifier.padding(top=4.dp))
                        }
                        IconButton(onClick=edit,modifier=Modifier.align(Alignment.CenterEnd).semantics {contentDescription="編輯或刪除內容"}) {Glyph("sliders",Modifier.size(20.dp),Color.White)}
                    }
                    Box(Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(7.dp)).border(1.dp,Ice.copy(alpha=.8f),RoundedCornerShape(7.dp))) {
                        Image(painterResource(R.drawable.gothic_paper),null,Modifier.fillMaxSize(),contentScale=ContentScale.FillBounds)
                        Column(Modifier.fillMaxSize().padding(horizontal=29.dp).verticalScroll(rememberScrollState()),horizontalAlignment=Alignment.CenterHorizontally) {
                            Row(Modifier.fillMaxWidth().padding(top=20.dp),verticalAlignment=Alignment.CenterVertically) {
                                Text("CHENG WORDS",fontFamily=ChengLatin,fontSize=6.sp,letterSpacing=1.sp,modifier=Modifier.weight(1f))
                                ChromeCharm("star",Modifier.size(22.dp))
                                Text("0616",fontFamily=ChengLatin,fontSize=6.sp,letterSpacing=1.sp,modifier=Modifier.weight(1f),textAlign=TextAlign.End)
                            }
                            Spacer(Modifier.height(39.dp))
                            AnimatedContent(flipped,label="gothic-flashcard") { back ->
                                Text(if(back) w.meaning.ifBlank {"尚未新增釋義"} else w.text,fontFamily=if(back) ChengChinese else ChengLatin,fontWeight=FontWeight.Bold,fontSize=if(back) 26.sp else if(w.text.length>100) 22.sp else if(w.text.length>40) 26.sp else if(w.text.length>11) 32.sp else 39.sp,textAlign=TextAlign.Center,modifier=Modifier.fillMaxWidth().clickable {flipped=!flipped},color=Color.Black,lineHeight=if(w.text.length>40) 38.sp else 49.sp)
                            }
                            Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.Center) {
                                Text(w.phonetic,fontFamily=ChengChinese,fontSize=12.sp,color=Color(0xFF373C40))
                                IconButton(onClick={say(w.text)},modifier=Modifier.size(32.dp)) {Glyph("volume",Modifier.size(16.dp),Ice)}
                            }
                            Text("${w.type}  ${w.meaning.ifBlank {"新增釋義"}}",Modifier.padding(top=9.dp).clip(RoundedCornerShape(25.dp)).background(Brush.horizontalGradient(listOf(Color(0xFF6AC5E8),Color(0xFF54B6DD)))).clickable {editMeaning=true}.padding(horizontal=22.dp,vertical=9.dp),fontSize=12.sp,color=Color.White,textAlign=TextAlign.Center)
                            Row(Modifier.padding(top=18.dp,bottom=14.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)) {Box(Modifier.width(45.dp).height(.6.dp).background(Color(0xFF9FA2A6)));ChromeCharm("star",Modifier.size(17.dp));Box(Modifier.width(45.dp).height(.6.dp).background(Color(0xFF9FA2A6)))}
                            Text(w.example.ifBlank {"Keep going. Keep growing."},fontFamily=ChengChinese,fontSize=15.sp,lineHeight=24.sp,textAlign=TextAlign.Center,color=Noir)
                            if(w.translation.isNotBlank()) Text(w.translation,fontSize=11.sp,textAlign=TextAlign.Center,color=Color(0xFF63676B),modifier=Modifier.padding(top=8.dp))
                            Row(Modifier.fillMaxWidth().padding(top=20.dp),verticalAlignment=Alignment.CenterVertically) {
                                IconButton(onClick={update(w.copy(starred=!w.starred))}) {ChromeCharm("heart",Modifier.size(25.dp).semantics {contentDescription="星號標記"})}
                                Text(if(w.starred) "已收藏" else "收藏單字",fontSize=9.sp,color=Color.Gray)
                                Spacer(Modifier.weight(1f))
                                TextButton(onClick={notes=true}) {Text("筆記",fontSize=10.sp,color=Cobalt)}
                            }
                            Row(Modifier.fillMaxWidth().padding(top=9.dp,bottom=22.dp),verticalAlignment=Alignment.Bottom) {
                                Text("FOR A BRIGHTER\nVERSION OF MYSELF.\nFCC 0616",fontFamily=ChengLatin,fontSize=6.sp,lineHeight=9.sp,letterSpacing=.7.sp,modifier=Modifier.weight(1f))
                                Text("Keep\nGoing",fontFamily=ChengScript,fontSize=36.sp,lineHeight=27.sp,color=Ice,modifier=Modifier.rotate(-12f).padding(end=6.dp))
                            }
                        }
                    }
                    Row(Modifier.fillMaxWidth().height(35.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween) {
                        Text("‹ 上一個",Modifier.clickable {next(-1)}.padding(5.dp),fontSize=10.sp,color=Color.White)
                        Text("✦ 點一下翻面 ✦",Modifier.clickable {flipped=!flipped}.semantics {contentDescription="輕觸卡片翻面  ↻"},fontSize=10.sp,color=Color.White)
                        Text("下一個 ›",Modifier.clickable {next(1)}.padding(5.dp),fontSize=10.sp,color=Color.White)
                    }
                }
            }
            Row(Modifier.fillMaxWidth().background(Color.White).navigationBarsPadding().padding(horizontal=16.dp,vertical=14.dp),horizontalArrangement=Arrangement.spacedBy(9.dp)) {
                OutlinedButton(onClick={update(w.copy(mastered=false));next(1)},modifier=Modifier.weight(1f).height(49.dp),shape=RoundedCornerShape(11.dp),border=BorderStroke(1.dp,Noir),colors=ButtonDefaults.outlinedButtonColors(contentColor=Noir)) {Text("↻  再複習",fontSize=15.sp)}
                FrostButton(if(w.mastered) "✓ 已記住" else "✓ 記住了",Modifier.weight(1f).heightIn(min=49.dp)) {update(w.copy(mastered=true));next(1)}
            }
        }
    }
    if(notes) AlertDialog(onDismissRequest={notes=false},title={Text("${w.text} · 筆記")},text={OutlinedTextField(draftNote,{draftNote=it},label={Text("寫下你的記憶連結…")},minLines=4)},confirmButton={TextButton(onClick={update(w.copy(note=draftNote));notes=false}) {Text("儲存筆記")}},dismissButton={TextButton(onClick={notes=false}) {Text("取消")}})
    if(editMeaning) AlertDialog(onDismissRequest={editMeaning=false},title={Text("編輯釋義")},text={OutlinedTextField(draftMeaning,{draftMeaning=it},label={Text("中文釋義")},minLines=2)},confirmButton={TextButton(onClick={update(w.copy(meaning=draftMeaning.trim()));editMeaning=false},enabled=draftMeaning.isNotBlank()) {Text("儲存")}},dismissButton={TextButton(onClick={editMeaning=false}) {Text("取消")}})
}
