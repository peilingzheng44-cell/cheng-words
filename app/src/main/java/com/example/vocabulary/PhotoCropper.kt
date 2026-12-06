package com.example.vocabulary

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import java.io.IOException
import kotlin.math.*

data class PixelCrop(val left: Int,val top: Int,val right: Int,val bottom: Int) {
    fun width()=right-left
    fun height()=bottom-top
}
data class CropRegion(val left: Float=.04f,val top: Float=.04f,val right: Float=.96f,val bottom: Float=.96f) {
    fun pixels(width: Int,height: Int): PixelCrop {
        val l=(left.coerceIn(0f,.9999f)*width).toInt().coerceIn(0,width-1)
        val t=(top.coerceIn(0f,.9999f)*height).toInt().coerceIn(0,height-1)
        val r=ceil(right.coerceIn(0f,1f)*width).toInt().coerceIn(l+1,width)
        val b=ceil(bottom.coerceIn(0f,1f)*height).toInt().coerceIn(t+1,height)
        return PixelCrop(l,t,r,b)
    }
    fun moved(dx: Float,dy: Float): CropRegion {
        val x=dx.coerceIn(-left,1f-right);val y=dy.coerceIn(-top,1f-bottom)
        return CropRegion(left+x,top+y,right+x,bottom+y)
    }
    fun corner(index: Int,dx: Float,dy: Float): CropRegion {
        val l=if(index==0||index==3) (left+dx).coerceIn(0f,right-.03f) else left
        val r=if(index==1||index==2) (right+dx).coerceIn(left+.03f,1f) else right
        val t=if(index==0||index==1) (top+dy).coerceIn(0f,bottom-.03f) else top
        val b=if(index==2||index==3) (bottom+dy).coerceIn(top+.03f,1f) else bottom
        return CropRegion(l,t,r,b)
    }
}

internal fun decodePhoto(context: Context,uri: Uri): Bitmap {
    val bounds=BitmapFactory.Options().apply {inJustDecodeBounds=true}
    context.contentResolver.openInputStream(uri)?.use {BitmapFactory.decodeStream(it,null,bounds)} ?: throw IOException("無法讀取照片")
    require(bounds.outWidth>0&&bounds.outHeight>0) {"不支援這張照片的格式。"}
    var sample=1;while(max(bounds.outWidth,bounds.outHeight)/sample>4096) sample*=2
    val options=BitmapFactory.Options().apply {inSampleSize=sample;inPreferredConfig=Bitmap.Config.ARGB_8888}
    val bitmap=context.contentResolver.openInputStream(uri)?.use {BitmapFactory.decodeStream(it,null,options)} ?: throw IOException("無法解碼照片")
    val orientation=runCatching {context.contentResolver.openInputStream(uri)?.use {ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION,ExifInterface.ORIENTATION_NORMAL)}}.getOrNull()
    val matrix=Matrix()
    when(orientation) {
        ExifInterface.ORIENTATION_ROTATE_90->matrix.postRotate(90f)
        ExifInterface.ORIENTATION_ROTATE_180->matrix.postRotate(180f)
        ExifInterface.ORIENTATION_ROTATE_270->matrix.postRotate(270f)
        ExifInterface.ORIENTATION_FLIP_HORIZONTAL->matrix.postScale(-1f,1f)
        ExifInterface.ORIENTATION_FLIP_VERTICAL->matrix.postScale(1f,-1f)
        ExifInterface.ORIENTATION_TRANSPOSE->{matrix.postRotate(90f);matrix.postScale(-1f,1f)}
        ExifInterface.ORIENTATION_TRANSVERSE->{matrix.postRotate(270f);matrix.postScale(-1f,1f)}
    }
    return if(matrix.isIdentity) bitmap else Bitmap.createBitmap(bitmap,0,0,bitmap.width,bitmap.height,matrix,true).also {if(it!==bitmap) bitmap.recycle()}
}

@Composable
internal fun PhotoCropper(bitmap: Bitmap,busy: Boolean,cancel: ()->Unit,rotate: ()->Unit,recognize: (Bitmap)->Unit) {
    var left by rememberSaveable(bitmap.width,bitmap.height) {mutableFloatStateOf(.04f)}
    var top by rememberSaveable(bitmap.width,bitmap.height) {mutableFloatStateOf(.04f)}
    var right by rememberSaveable(bitmap.width,bitmap.height) {mutableFloatStateOf(.96f)}
    var bottom by rememberSaveable(bitmap.width,bitmap.height) {mutableFloatStateOf(.96f)}
    var size by remember {mutableStateOf(IntSize.Zero)}
    fun apply(region: CropRegion) {left=region.left;top=region.top;right=region.right;bottom=region.bottom}
    fun bounds(): Rect {
        val scale=min(size.width.toFloat()/bitmap.width,size.height.toFloat()/bitmap.height)
        val width=bitmap.width*scale;val height=bitmap.height*scale
        return Rect((size.width-width)/2,(size.height-height)/2,(size.width+width)/2,(size.height+height)/2)
    }
    Column(Modifier.fillMaxSize().background(Noir).padding(horizontal=14.dp)) {
        Text("先選取要擷取的範圍",color=Color.White,style=MaterialTheme.typography.titleLarge,modifier=Modifier.padding(top=12.dp,bottom=6.dp))
        Text("拖曳四個角調整框線；拖曳框內移動。框外內容不會送入辨識。",color=Color.LightGray,style=MaterialTheme.typography.bodySmall)
        Box(Modifier.weight(1f).fillMaxWidth().padding(vertical=12.dp).onSizeChanged {size=it}) {
            Image(bitmap.asImageBitmap(),"待裁切的照片",Modifier.fillMaxSize(),contentScale=ContentScale.Fit)
            Canvas(Modifier.fillMaxSize().pointerInput(bitmap,size,busy) {
                var handle=-2
                detectDragGestures(onDragStart={p->
                    if(!busy) {
                        val b=bounds();val corners=listOf(Offset(b.left+left*b.width,b.top+top*b.height),Offset(b.left+right*b.width,b.top+top*b.height),Offset(b.left+right*b.width,b.top+bottom*b.height),Offset(b.left+left*b.width,b.top+bottom*b.height))
                        handle=corners.indices.minByOrNull {(corners[it]-p).getDistance()}?.takeIf {(corners[it]-p).getDistance()<38.dp.toPx()} ?: -1
                    }
                },onDrag={change,delta->
                    change.consume()
                    if(!busy) {val b=bounds();if(b.width>0&&b.height>0) {val region=CropRegion(left,top,right,bottom);apply(if(handle<0) region.moved(delta.x/b.width,delta.y/b.height) else region.corner(handle,delta.x/b.width,delta.y/b.height))}}
                })
            }) {
                val b=bounds();if(b.width<=0||b.height<=0) return@Canvas
                val crop=Rect(b.left+left*b.width,b.top+top*b.height,b.left+right*b.width,b.top+bottom*b.height)
                val shade=Path().apply {fillType=PathFillType.EvenOdd;addRect(b);addRect(crop)}
                drawPath(shade,Color.Black.copy(alpha=.66f));drawRect(Ice,crop.topLeft,crop.size,style=Stroke(2.dp.toPx()))
                listOf(crop.topLeft,crop.topRight,crop.bottomRight,crop.bottomLeft).forEach {p->drawCircle(Color.White,7.dp.toPx(),p);drawCircle(Ice,7.dp.toPx(),p,style=Stroke(2.dp.toPx()))}
            }
        }
        if(busy) LinearProgressIndicator(Modifier.fillMaxWidth(),color=Ice)
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
            TextButton(onClick=cancel,enabled=!busy) {Text("重選照片",color=Color.White)}
            TextButton(onClick=rotate,enabled=!busy) {Text("旋轉 90°",color=Color.White)}
            TextButton(onClick={apply(CropRegion(0f,0f,1f,1f))},enabled=!busy) {Text("選取全圖",color=Color.White)}
        }
        Button(onClick={val r=CropRegion(left,top,right,bottom).pixels(bitmap.width,bitmap.height);recognize(Bitmap.createBitmap(bitmap,r.left,r.top,r.width(),r.height()))},enabled=!busy,modifier=Modifier.fillMaxWidth().padding(bottom=12.dp)) {Text(if(busy) "正在辨識選取範圍…" else "確認範圍並辨識")}
    }
}
