package com.example.vocabulary

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Matrix
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.chinese.ChineseTextRecognizerOptions
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun parseRecognizedLines(text: String): List<Word> = text.lineSequence().map {it.trim()}.filter {it.isNotBlank()}.mapNotNull {line->
    val columns=line.split(Regex("\\t|[|｜]"),limit=2)
    if(columns.size==2) {
        if(columns[0].isBlank()) null else Word(columns[0].trim(),meaning=columns[1].trim())
    } else {
        val firstChinese=line.indexOfFirst {it.code in 0x3400..0x9FFF}
        if(firstChinese>0&&line.substring(0,firstChinese).any {it in 'a'..'z'||it in 'A'..'Z'}) Word(line.substring(0,firstChinese).trim().trimEnd('：',':','—','-'),meaning=line.substring(firstChinese).trim())
        else if(line.any {it in 'a'..'z'||it in 'A'..'Z'}) Word(line) else null
    }
}.toList()

@Composable
internal fun ImportScreen(existing: List<Word>,scan: Boolean,back: ()->Unit,applyWords: (List<Word>)->Unit) {
    val context=LocalContext.current
    val scope=rememberCoroutineScope()
    var sourceUri by rememberSaveable {mutableStateOf<String?>(null)}
    var cameraUri by rememberSaveable {mutableStateOf<String?>(null)}
    var bitmap by remember {mutableStateOf<Bitmap?>(null)}
    var cropping by rememberSaveable {mutableStateOf(false)}
    var rawText by remember {mutableStateOf("")}
    var candidates by remember {mutableStateOf<List<Word>>(emptyList())}
    var selected by remember {mutableStateOf<Set<String>>(emptySet())}
    var preview by rememberSaveable {mutableStateOf(false)}
    var busy by remember {mutableStateOf(false)}
    var error by remember {mutableStateOf("")}
    var notice by remember {mutableStateOf("")}
    var mixed by rememberSaveable {mutableStateOf(true)}
    var replace by rememberSaveable {mutableStateOf(false)}
    var pendingExportPath by rememberSaveable {mutableStateOf<String?>(null)}
    var exportedUri by rememberSaveable {mutableStateOf<String?>(null)}
    val draftToken=rememberSaveable {java.util.UUID.randomUUID().toString()}
    val draftFile=remember(draftToken) {File(File(context.cacheDir,"import-drafts").apply {mkdirs()},"$draftToken.json")}
    var draftReady by remember {mutableStateOf(false)}
    val latin=remember {TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)}
    val chinese=remember {TextRecognition.getClient(ChineseTextRecognizerOptions.Builder().build())}
    DisposableEffect(Unit) {onDispose {latin.close();chinese.close()} }
    fun showRows(rows: List<Word>) {val ids=mutableSetOf<String>();candidates=rows.map {if(ids.add(it.id)) it else it.copy(id=java.util.UUID.randomUUID().toString())};selected=candidates.map {it.id}.toSet();preview=true;error="";notice=""}
    LaunchedEffect(sourceUri) {
        val uri=sourceUri ?: return@LaunchedEffect
        busy=true;error=""
        try {bitmap=withContext(Dispatchers.IO) {decodePhoto(context,Uri.parse(uri))}}
        catch(e: Exception) {error=e.message ?: "無法讀取照片。";cropping=false}
        finally {busy=false}
    }
    LaunchedEffect(draftToken) {
        val draft=withContext(Dispatchers.IO) {runCatching {if(draftFile.exists()) org.json.JSONObject(draftFile.readText()) else null}.getOrNull()}
        if(draft!=null) {
            rawText=draft.optString("rawText");candidates=runCatching {decodeWords(draft.optJSONArray("rows")?.toString() ?: "[]")}.getOrDefault(emptyList())
            val ids=draft.optJSONArray("selected");selected=if(ids==null) emptySet() else (0 until ids.length()).map {ids.getString(it)}.toSet()
            preview=draft.optBoolean("preview")
        } else if(preview) {preview=false;notice="暫存表格已清除；可重新讀入剛儲存的 Excel。"}
        draftReady=true
    }
    LaunchedEffect(rawText,candidates,selected,preview,draftReady) {
        if(draftReady) {
            delay(200)
            val text=rawText;val rows=candidates;val ids=selected;val isPreview=preview
            try {
                withContext(Dispatchers.IO) {
                    val draft=org.json.JSONObject().put("rawText",text).put("rows",org.json.JSONArray(encodeWords(rows))).put("selected",org.json.JSONArray(ids.toList())).put("preview",isPreview)
                    val temp=File(draftFile.parentFile,"${draftFile.name}.tmp");temp.writeText(draft.toString());if(!temp.renameTo(draftFile)) {draftFile.writeText(draft.toString());temp.delete()}
                }
            } catch(e: Exception) {if(e is kotlinx.coroutines.CancellationException) throw e;notice="校對內容目前無法暫存，建議先匯出 Excel。"}
        }
    }
    val pickPhoto=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) {uri->if(uri!=null) {
        runCatching {context.contentResolver.takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION)}
        if(sourceUri!=uri.toString()) {bitmap=null;sourceUri=uri.toString()};cropping=true;preview=false
    }}
    val takePhoto=rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) {success->if(success&&cameraUri!=null) {sourceUri=cameraUri;cropping=true;preview=false} else if(!success) notice="已取消拍照；可重新拍攝或選擇相簿照片。"}
    val importExcel=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) {uri->if(uri!=null) scope.launch {
        busy=true;error="";notice=""
        try {
            val rows=withContext(Dispatchers.IO) {context.contentResolver.openInputStream(uri)?.use {XlsxCodec.read(it)} ?: kotlin.error("無法開啟 Excel。")}
            showRows(rows);notice=if(rows.isEmpty()) "這份 Excel 只有欄名或沒有可匯入的內容。" else "已讀取 ${rows.size} 筆，請校對後按「匯入 App」。"
        } catch(e: Exception) {error=e.message ?: "Excel 讀取失敗，請確認是 .xlsx 格式。"}
        finally {busy=false}
    }}
    val exportExcel=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument(XlsxCodec.MIME)) {uri->if(uri!=null) scope.launch {
        busy=true;error=""
        try {
            val path=pendingExportPath ?: kotlin.error("待匯出的暫存檔已清除，請重新匯出。")
            withContext(Dispatchers.IO) {context.contentResolver.openOutputStream(uri)?.use {out->File(path).inputStream().use {it.copyTo(out)}} ?: kotlin.error("無法寫入 Excel。")}
            exportedUri=uri.toString();notice="已儲存 Excel。可先用 Excel 校對，再用「選取 Excel 匯入」讀回 App。"
            File(path).delete();pendingExportPath=null
        } catch(e: Exception) {error=e.message ?: "匯出失敗，請重新選擇儲存位置。"}
        finally {busy=false}
    }}
    fun export(rows: List<Word>) {scope.launch {
        busy=true;error=""
        try {
            val snapshot=rows.toList()
            val file=withContext(Dispatchers.IO) {val folder=File(context.cacheDir,"pending-exports").apply {mkdirs()};File.createTempFile("words-",".xlsx",folder).also {f->f.outputStream().use {XlsxCodec.write(it,snapshot)}}}
            pendingExportPath=file.absolutePath
            exportExcel.launch("CHENG-WORDS-${SimpleDateFormat("yyyyMMdd-HHmm",Locale.US).format(Date())}.xlsx")
        } catch(e: Exception) {error=e.message ?: "無法準備 Excel。"}
        finally {busy=false}
    }}
    fun camera() {
        runCatching {
            val folder=File(context.cacheDir,"captures").apply {mkdirs()}
            // Only previous temporary captures belonging to this app are cleaned up.
            folder.listFiles()?.filter {System.currentTimeMillis()-it.lastModified()>24*60*60*1000L}?.forEach {it.delete()}
            val file=File.createTempFile("capture-",".jpg",folder)
            val uri=FileProvider.getUriForFile(context,"${context.packageName}.capture",file)
            cameraUri=uri.toString();takePhoto.launch(uri)
        }.onFailure {error="無法開啟相機，請改用相簿選擇照片。"}
    }
    BackHandler(cropping) {if(!busy) cropping=false}
    Column(Modifier.fillMaxSize().background(Noir).navigationBarsPadding().imePadding()) {
        GothicHeader(if(scan) "選取照片抓字" else "Excel 匯入／匯出","PHOTO → REVIEW → EXCEL → APP",back)
        if(cropping&&bitmap!=null) {
            PhotoCropper(bitmap!!,busy,{cropping=false},{bitmap=Bitmap.createBitmap(bitmap!!,0,0,bitmap!!.width,bitmap!!.height,Matrix().apply {postRotate(90f)},true)}) {crop->
                busy=true;error=""
                (if(mixed) chinese else latin).process(InputImage.fromBitmap(crop,0)).addOnSuccessListener {result->
                    rawText=arrangeOcrLines(result.textBlocks.flatMap {it.lines}.mapNotNull {line->line.boundingBox?.let {r->OcrLine(line.text,r.left,r.top,r.right,r.bottom)}})
                    cropping=false;preview=false
                    if(rawText.isBlank()) error="選取範圍內沒有辨識到文字，請放大拍攝、旋轉照片或重新框選。"
                }.addOnFailureListener {error="辨識失敗，請重新選取範圍。"}.addOnCompleteListener {busy=false}
            }
        } else Column(Modifier.fillMaxSize().background(Color(0xFFF8FAFB)).padding(horizontal=16.dp)) {
            if(busy) LinearProgressIndicator(Modifier.fillMaxWidth().padding(top=8.dp),color=Ice)
            if(error.isNotEmpty()) Text(error,color=MaterialTheme.colorScheme.error,fontSize=12.sp,modifier=Modifier.padding(vertical=8.dp))
            if(notice.isNotEmpty()) Text(notice,color=Color(0xFF19506B),fontSize=12.sp,modifier=Modifier.padding(vertical=8.dp))
            if(!preview) Column(Modifier.weight(1f).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)) {
                Text("① 先排除照片中不要的內容",style=MaterialTheme.typography.titleMedium,modifier=Modifier.padding(top=14.dp))
                Text("拍照或選擇照片 → 拖曳框線選取 → 只辨識框內文字。",fontSize=12.sp)
                Row(horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick={camera()},enabled=!busy,modifier=Modifier.weight(1f)) {Text("完整照片拍攝")}
                    OutlinedButton(onClick={pickPhoto.launch(arrayOf("image/*"))},enabled=!busy,modifier=Modifier.weight(1f)) {Text("從相簿選取")}
                }
                if(bitmap!=null) TextButton(onClick={cropping=true},enabled=!busy) {Text("回到照片調整範圍")}
                Row(verticalAlignment=Alignment.CenterVertically) {Switch(mixed,{mixed=it},enabled=!busy);Text(if(mixed) "中英混合辨識" else "純英文辨識",fontSize=12.sp,modifier=Modifier.padding(start=8.dp))}
                Text("② 校對辨識結果，保留完整片語",style=MaterialTheme.typography.titleMedium)
                OutlinedTextField(rawText,{rawText=it},Modifier.fillMaxWidth(),label={Text("每行一筆英文／片語")},placeholder={Text("look forward to ｜ 期待\nmake up your mind ｜ 下定決心")},minLines=5)
                Text("每行會保留為一筆，不再拆成單字。中文可用「｜」或 Tab 分隔；也可稍後在表格或 Excel 補上。辨識不會自動翻譯。",fontSize=11.sp,color=Color.Gray)
                Button(onClick={showRows(parseRecognizedLines(rawText));if(candidates.isEmpty()) error="沒有找到含英文的內容，請先校對文字。"},enabled=rawText.isNotBlank()&&!busy,modifier=Modifier.fillMaxWidth()) {Text("整理為 Excel 表格")}
                HorizontalDivider()
                Text("③ Excel 校對後再匯入",style=MaterialTheme.typography.titleMedium)
                Text("讀取 Excel 的第一張工作表。第一列請用「英文／片語」與「中文釋義」欄名；使用空白範本最方便。保留 ID 欄，可在改名後更新原項目。",fontSize=11.sp,color=Color.Gray)
                OutlinedButton(onClick={importExcel.launch(arrayOf(XlsxCodec.MIME,"application/octet-stream"))},enabled=!busy,modifier=Modifier.fillMaxWidth()) {Text("選取 Excel 匯入（.xlsx）")}
                Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick={export(existing)},enabled=!busy,modifier=Modifier.weight(1f)) {Text("匯出全部 ${existing.size} 筆")}
                    TextButton(onClick={export(emptyList())},enabled=!busy,modifier=Modifier.weight(1f)) {Text("下載空白範本")}
                }
                Spacer(Modifier.height(10.dp))
            } else {
                Row(Modifier.fillMaxWidth().padding(top=9.dp),verticalAlignment=Alignment.CenterVertically) {
                    Text("校對表格 · ${candidates.size} 筆",Modifier.weight(1f),style=MaterialTheme.typography.titleMedium)
                    TextButton(onClick={selected=if(selected.size==candidates.size) emptySet() else candidates.map {it.id}.toSet()}) {Text(if(selected.size==candidates.size) "取消全選" else "全選")}
                }
                LazyColumn(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(10.dp),contentPadding=PaddingValues(bottom=12.dp)) {
                    itemsIndexed(candidates,key={_,w->w.id}) {index,w->
                        Card(Modifier.fillMaxWidth(),colors=CardDefaults.cardColors(containerColor=Color.White)) {
                            Column(Modifier.padding(12.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment=Alignment.CenterVertically) {Checkbox(w.id in selected,{selected=if(it) selected+w.id else selected-w.id});Text("第 ${index+1} 筆",Modifier.weight(1f),fontSize=12.sp);TextButton(onClick={candidates=candidates.filterNot {it.id==w.id};selected=selected-w.id}) {Text("移除")}}
                                OutlinedTextField(w.text,{value->candidates=candidates.map {if(it.id==w.id) it.copy(text=value) else it}},Modifier.fillMaxWidth(),label={Text("英文／片語")},minLines=2)
                                OutlinedTextField(w.meaning,{value->candidates=candidates.map {if(it.id==w.id) it.copy(meaning=value) else it}},Modifier.fillMaxWidth(),label={Text("中文釋義（選填）")})
                                if(w.text.isBlank()) Text("英文不能空白；匯入時會略過。",color=MaterialTheme.colorScheme.error,fontSize=11.sp)
                            }
                        }
                    }
                }
                Row(verticalAlignment=Alignment.CenterVertically) {Checkbox(replace,{replace=it});Text("重複項目以 Excel 內容覆蓋（未勾選則保留原內容）",fontSize=10.sp)}
                val incoming=candidates.filter {it.id in selected}
                val summary=mergeWords(existing,incoming,replace)
                Text("將新增 ${summary.added} 筆、更新 ${summary.updated} 筆、略過 ${summary.skipped} 筆",fontSize=11.sp,color=Color(0xFF19506B))
                Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick={export(incoming)},enabled=incoming.isNotEmpty()&&!busy,modifier=Modifier.weight(1f)) {Text("匯出 Excel")}
                    OutlinedButton(onClick={importExcel.launch(arrayOf(XlsxCodec.MIME,"application/octet-stream"))},enabled=!busy,modifier=Modifier.weight(1f)) {Text("讀回 Excel")}
                }
                Button(onClick={draftFile.delete();applyWords(summary.words);Toast.makeText(context,"已新增 ${summary.added} 筆、更新 ${summary.updated} 筆；略過 ${summary.skipped} 筆。",Toast.LENGTH_LONG).show()},enabled=incoming.any {it.text.isNotBlank()}&&!busy,modifier=Modifier.fillMaxWidth().padding(bottom=8.dp)) {Text("確認匯入 App（${incoming.count {it.text.isNotBlank()}}）")}
                TextButton(onClick={preview=false}) {Text("回到辨識／選擇檔案")}
            }
            exportedUri?.let {uri->TextButton(onClick={runCatching {context.startActivity(Intent(Intent.ACTION_EDIT).setDataAndType(Uri.parse(uri),XlsxCodec.MIME).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION))}.onFailure {Toast.makeText(context,"找不到可編輯 Excel 的 App；請從手機檔案管理開啟剛儲存的 .xlsx。",Toast.LENGTH_LONG).show()}}) {Text("開啟剛匯出的 Excel")}}
        }
    }
}
