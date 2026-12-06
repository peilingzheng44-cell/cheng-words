package com.example.vocabulary

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
internal fun WordEditor(existing: List<Word>,initial: Word?,dismiss: ()->Unit,save: (Word)->Unit,delete: ((Word)->Unit)?=null) {
    val base=remember(initial?.id) {initial ?: Word("")}
    var english by rememberSaveable(base.id) {mutableStateOf(base.text)}
    var meaning by rememberSaveable(base.id) {mutableStateOf(base.meaning)}
    var category by rememberSaveable(base.id) {mutableStateOf(base.category)}
    var phonetic by rememberSaveable(base.id) {mutableStateOf(base.phonetic)}
    var type by rememberSaveable(base.id) {mutableStateOf(base.type)}
    var example by rememberSaveable(base.id) {mutableStateOf(base.example)}
    var translation by rememberSaveable(base.id) {mutableStateOf(base.translation)}
    var note by rememberSaveable(base.id) {mutableStateOf(base.note)}
    var confirmDelete by remember {mutableStateOf(false)}
    val duplicate=existing.any {it.id!=base.id && phraseKey(it.text)==phraseKey(english)}
    AlertDialog(onDismissRequest=dismiss,title={Text(if(initial==null) "新增單字／片語" else "編輯單字／片語")},text={
        Column(Modifier.fillMaxWidth().heightIn(max=510.dp).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)) {
            Text("可輸入完整片語或句子，保留空格與大小寫，不限制 App 輸入字數。",style=MaterialTheme.typography.bodySmall)
            OutlinedTextField(english,{english=it},Modifier.fillMaxWidth(),label={Text("英文／片語")},minLines=2,isError=duplicate,supportingText={if(duplicate) Text("已有相同內容，請編輯原有項目或調整英文。")})
            OutlinedTextField(meaning,{meaning=it},Modifier.fillMaxWidth(),label={Text("中文釋義（可稍後補上）")},minLines=2)
            OutlinedTextField(category,{category=it},Modifier.fillMaxWidth(),label={Text("分類")})
            OutlinedTextField(type,{type=it},Modifier.fillMaxWidth(),label={Text("詞性（選填）")})
            OutlinedTextField(phonetic,{phonetic=it},Modifier.fillMaxWidth(),label={Text("音標（選填）")})
            OutlinedTextField(example,{example=it},Modifier.fillMaxWidth(),label={Text("英文例句（選填）")},minLines=2)
            OutlinedTextField(translation,{translation=it},Modifier.fillMaxWidth(),label={Text("例句翻譯（選填）")},minLines=2)
            OutlinedTextField(note,{note=it},Modifier.fillMaxWidth(),label={Text("筆記（選填）")},minLines=2)
            if(initial!=null&&delete!=null) TextButton(onClick={confirmDelete=true}) {Text("刪除此筆內容",color=Color(0xFFAD3434))}
        }
    },confirmButton={TextButton(onClick={save(base.copy(text=english.trim(),meaning=meaning.trim(),category=category.trim().ifBlank {"自訂分類"},type=type.trim(),phonetic=phonetic.trim(),example=example.trim(),translation=translation.trim(),note=note.trim(),source="user"))},enabled=english.isNotBlank()&&!duplicate) {Text("儲存")}},dismissButton={TextButton(onClick=dismiss) {Text("取消")}})
    if(confirmDelete&&initial!=null&&delete!=null) AlertDialog(onDismissRequest={confirmDelete=false},title={Text("刪除此筆內容？")},text={Text("${initial.text}\n\n這筆單字／片語及其筆記會從 App 移除。")},confirmButton={TextButton(onClick={delete(initial);confirmDelete=false}) {Text("刪除",color=Color(0xFFAD3434))}},dismissButton={TextButton(onClick={confirmDelete=false}) {Text("保留")}})
}
