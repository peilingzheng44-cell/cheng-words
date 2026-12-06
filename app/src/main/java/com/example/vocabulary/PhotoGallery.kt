package com.example.vocabulary

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.vocabulary.ui.theme.*
import kotlinx.coroutines.delay

internal val chengPhotos = listOf(
    R.drawable.fcc_photo_01, R.drawable.fcc_photo_02, R.drawable.fcc_photo_03,
    R.drawable.fcc_photo_04, R.drawable.fcc_photo_05, R.drawable.fcc_photo_06,
    R.drawable.fcc_photo_07, R.drawable.fcc_photo_08, R.drawable.fcc_photo_09,
    R.drawable.fcc_photo_10, R.drawable.fcc_photo_11, R.drawable.fcc_photo_12,
    R.drawable.fcc_photo_13
)
internal val slideIntervals = listOf(3,5,10,15,30)
internal fun validSlideSeconds(value: Int) = value.takeIf { it in slideIntervals } ?: 5

@Composable
internal fun rememberPhotoSettings(): PhotoSettings {
    val context=LocalContext.current
    val prefs=remember {context.getSharedPreferences("cheng_appearance",0)}
    return remember {
        PhotoSettings(prefs.getBoolean("auto",true),validSlideSeconds(prefs.getInt("seconds",5))) {auto,seconds ->
            prefs.edit().putBoolean("auto",auto).putInt("seconds",seconds).apply()
        }
    }
}

@Stable
internal class PhotoSettings(auto: Boolean,seconds: Int,private val save: (Boolean,Int)->Unit) {
    var auto by mutableStateOf(auto); private set
    var seconds by mutableIntStateOf(seconds); private set
    fun update(enabled: Boolean=auto,interval: Int=seconds) {
        auto=enabled;seconds=validSlideSeconds(interval);save(auto,seconds)
    }
}

@Composable
internal fun BannerCarousel(modifier: Modifier=Modifier,settings: PhotoSettings=rememberPhotoSettings()) {
    val pager=rememberPagerState(pageCount={chengPhotos.size})
    val owner=LocalLifecycleOwner.current
    var resumed by remember {mutableStateOf(owner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))}
    var preferences by remember {mutableStateOf(false)}
    DisposableEffect(owner) {
        val observer=LifecycleEventObserver {_,_ -> resumed=owner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)}
        owner.lifecycle.addObserver(observer)
        onDispose {owner.lifecycle.removeObserver(observer)}
    }
    // Restart the timer after a manual swipe. Never advance while the app is in the background.
    LaunchedEffect(settings.auto,settings.seconds,resumed,pager.settledPage,pager.isScrollInProgress,preferences) {
        if(settings.auto && resumed && !pager.isScrollInProgress && !preferences) {
            delay(settings.seconds*1000L)
            pager.animateScrollToPage((pager.settledPage+1)%chengPhotos.size)
        }
    }
    Box(modifier.clip(RoundedCornerShape(3.dp))) {
        HorizontalPager(pager,Modifier.fillMaxSize()) { index ->
            Box(Modifier.fillMaxSize().background(Color(0xFFD8EDF7))) {
                Image(painterResource(R.drawable.gothic_paper),null,Modifier.fillMaxSize(),contentScale=ContentScale.Crop)
                Image(painterResource(chengPhotos[index]),"范丞丞真人照片 ${index+1}／${chengPhotos.size}",Modifier.align(Alignment.CenterEnd).fillMaxHeight().fillMaxWidth(.78f),contentScale=ContentScale.Crop,alignment=Alignment.TopCenter)
                Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(0f to Color(0xFFF3F5F1).copy(alpha=.35f),.18f to Color(0xFFD5E8F3).copy(alpha=.65f),.34f to Color(0xFFCCDDEA).copy(alpha=.85f),.52f to Color.Transparent)))
                // The narrow distressed paper margin keeps the photograph and lettering as a collage.
                Image(painterResource(R.drawable.gothic_paper),null,Modifier.fillMaxHeight().width(9.dp),contentScale=ContentScale.FillBounds)
                Column(Modifier.padding(start=13.dp,top=13.dp).rotate(-8f)) {
                    Text("CHENG\nWORDS",fontFamily=ChengGothic,fontSize=9.sp,lineHeight=9.sp,color=Noir)
                    Text("為喜歡的\n自己努力",fontFamily=ChengChinese,fontWeight=FontWeight.Bold,fontSize=26.sp,lineHeight=33.sp,color=Color(0xFF165373),modifier=Modifier.padding(top=10.dp))
                    Text("FCC  ♛  0616",fontFamily=ChengLatin,fontSize=12.sp,color=Noir,modifier=Modifier.padding(top=7.dp))
                }
                ChromeCharm("cross",Modifier.align(Alignment.CenterEnd).padding(end=4.dp).size(22.dp,52.dp).rotate(12f))
            }
        }
        Row(Modifier.align(Alignment.BottomStart).padding(8.dp),horizontalArrangement=Arrangement.spacedBy(3.dp)) {
            repeat(chengPhotos.size) { i -> Box(Modifier.size(if(i==pager.settledPage) 6.dp else 3.dp).align(Alignment.CenterVertically).clip(RoundedCornerShape(10.dp)).background(if(i==pager.settledPage) Ice else Color.White.copy(alpha=.7f))) }
        }
        TextButton(onClick={preferences=true},modifier=Modifier.align(Alignment.BottomEnd).height(30.dp),contentPadding=PaddingValues(horizontal=8.dp,vertical=0.dp)) {
            Text("${pager.settledPage+1} / ${chengPhotos.size}  ⚙",fontSize=9.sp,color=Color.White,modifier=Modifier.background(Noir.copy(alpha=.65f),RoundedCornerShape(5.dp)).padding(4.dp))
        }
    }
    if(preferences) PhotoSettingsDialog(settings) {preferences=false}
}

@Composable
internal fun PhotoSettingsDialog(settings: PhotoSettings,dismiss: ()->Unit) {
    AlertDialog(onDismissRequest=dismiss,title={Text("首頁照片輪播")},text={
        Column {
            Row(verticalAlignment=Alignment.CenterVertically) {Text("定時更換照片",Modifier.weight(1f));Switch(settings.auto,{settings.update(enabled=it)})}
            Text("切換間隔",modifier=Modifier.padding(top=12.dp),fontSize=13.sp)
            Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(4.dp)) {slideIntervals.forEach { seconds ->
                FilterChip(settings.seconds==seconds,{settings.update(interval=seconds)},label={Text("${seconds}秒",fontSize=11.sp)})
            }}
            Text("收錄 ${chengPhotos.size} 張照片，可左右滑動。離開首頁或切到背景時暫停輪播。",fontSize=12.sp,modifier=Modifier.padding(top=12.dp))
        }
    },confirmButton={TextButton(onClick=dismiss) {Text("完成")}})
}

@Composable
internal fun PhotoStrip(modifier: Modifier=Modifier) {
    var selected by rememberSaveable {mutableStateOf<Int?>(null)}
    LazyRow(modifier,horizontalArrangement=Arrangement.spacedBy(10.dp),contentPadding=PaddingValues(horizontal=14.dp,vertical=8.dp)) {
        itemsIndexed(chengPhotos) {i,photo ->
            Column(Modifier.rotate(if(i%2==0) -3f else 3f).background(Color.White).clickable {selected=i}.padding(4.dp),horizontalAlignment=Alignment.CenterHorizontally) {
                Image(painterResource(photo),"開啟照片 ${i+1}",Modifier.size(79.dp,94.dp),contentScale=ContentScale.Crop,alignment=Alignment.TopCenter)
                Text("FCC · ${(i+1).toString().padStart(2,'0')}",fontFamily=ChengLatin,fontSize=7.sp,color=Noir,modifier=Modifier.padding(top=4.dp,bottom=2.dp))
            }
        }
    }
    selected?.let {start ->
        Dialog(onDismissRequest={selected=null}) {
            val pager=rememberPagerState(initialPage=start,pageCount={chengPhotos.size})
            Column(Modifier.fillMaxWidth().background(Noir)) {
                HorizontalPager(pager,Modifier.fillMaxWidth().heightIn(max=500.dp).aspectRatio(.75f)) {i -> Image(painterResource(chengPhotos[i]),"照片 ${i+1}",Modifier.fillMaxSize(),contentScale=ContentScale.Fit)}
                TextButton(onClick={selected=null},modifier=Modifier.align(Alignment.CenterHorizontally)) {Text("${pager.currentPage+1} / ${chengPhotos.size}    關閉",color=Color.White)}
            }
        }
    }
}
