package com.example.vocabulary

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class Word(
    val text: String, val phonetic: String="", val type: String="", val meaning: String="",
    val example: String="", val translation: String="", val category: String="自訂分類",
    val starred: Boolean=false, val mastered: Boolean=false, val note: String="",
    val id: String=UUID.randomUUID().toString(), val source: String="user"
)

// New installations intentionally start empty. These names only identify the old bundled records.
val starterWords: List<Word> = emptyList()
internal val legacySeedKeys = setOf("inspiration","devotion","pursue","courage","opportunity","brilliant","inspire","brave","dream","journey","discover","resilient")
fun phraseKey(value: String) = value.trim().replace(Regex("\\s+")," ").lowercase(Locale.ROOT)
fun removeLegacySeeds(words: List<Word>) = words.filterNot {it.source=="legacy" && phraseKey(it.text) in legacySeedKeys}.map {if(it.source=="legacy") it.copy(source="user") else it}

data class MergeResult(val words: List<Word>,val added: Int,val updated: Int,val skipped: Int)
fun mergeWords(existing: List<Word>,incoming: List<Word>,replace: Boolean): MergeResult {
    val result=existing.toMutableList();var added=0;var updated=0;var skipped=0
    incoming.forEach { raw ->
        val w=raw.copy(text=raw.text.trim(),source="user")
        if(w.text.isBlank()) {skipped++;return@forEach}
        val idIndex=result.indexOfFirst {it.id==w.id}
        val textIndex=result.indexOfFirst {phraseKey(it.text)==phraseKey(w.text)}
        if(idIndex>=0 && textIndex>=0 && idIndex!=textIndex) {skipped++;return@forEach}
        val index=if(idIndex>=0) idIndex else textIndex
        if(index<0) {result.add(w);added++}
        else if(replace) {result[index]=w.copy(id=result[index].id);updated++}
        else skipped++
    }
    return MergeResult(result,added,updated,skipped)
}

class WordStore(context: Context) {
    private val prefs=context.getSharedPreferences("cheng_words",Context.MODE_PRIVATE)
    private fun today()=SimpleDateFormat("yyyy-MM-dd",Locale.US).format(Date())
    fun load(): List<Word> {
        val raw=prefs.getString("words",null)
        if(raw==null) {prefs.edit().putBoolean("seed_removal_v2",true).apply();return emptyList()}
        return runCatching {
            val array=JSONArray(raw)
            val old=List(array.length()) {i->array.getJSONObject(i).let {j->
                Word(j.getString("text"),j.optString("phonetic"),j.optString("type"),j.optString("meaning"),j.optString("example"),j.optString("translation"),j.optString("category","自訂分類"),j.optBoolean("starred"),j.optBoolean("mastered"),j.optString("note"),j.optString("id").ifBlank {UUID.randomUUID().toString()},j.optString("source","legacy"))
            }}
            val migrate=!prefs.getBoolean("seed_removal_v2",false)
            val words=if(migrate) removeLegacySeeds(old) else old
            if(migrate) {
                prefs.edit().putString("backup_before_seed_removal_v2",raw).putBoolean("seed_removal_v2",true).apply()
                val reviewed=reviewed().mapNotNull {key->words.find {it.id==key || it.text==key}?.id}.toSet()
                prefs.edit().putStringSet("reviewed",reviewed).apply()
            }
            if(migrate || old.any {it.source=="legacy"} || (0 until array.length()).any {!array.getJSONObject(it).has("id")}) save(words)
            words
        }.getOrElse {
            prefs.edit().putString("unreadable_words_backup",raw).apply()
            emptyList()
        }
    }
    fun save(words: List<Word>) {
        val array=JSONArray()
        words.forEach {w->array.put(JSONObject().apply {
            put("id",w.id);put("source",w.source);put("text",w.text);put("phonetic",w.phonetic);put("type",w.type);put("meaning",w.meaning)
            put("example",w.example);put("translation",w.translation);put("category",w.category);put("starred",w.starred);put("mastered",w.mastered);put("note",w.note)
        })}
        prefs.edit().putString("words",array.toString()).apply()
    }
    fun reviewed(): Set<String> = if(prefs.getString("day","")==today()) prefs.getStringSet("reviewed",emptySet())!!.toSet() else emptySet()
    fun review(id: String): Set<String> = (reviewed()+id).also {prefs.edit().putString("day",today()).putStringSet("reviewed",it).apply()}
    fun forget(id: String) {prefs.edit().putStringSet("reviewed",reviewed()-id).apply()}
}

internal fun encodeWords(words: List<Word>): String {
    val array=JSONArray()
    words.forEach {w->array.put(JSONObject().apply {
        put("id",w.id);put("source",w.source);put("text",w.text);put("phonetic",w.phonetic);put("type",w.type);put("meaning",w.meaning)
        put("example",w.example);put("translation",w.translation);put("category",w.category);put("starred",w.starred);put("mastered",w.mastered);put("note",w.note)
    })}
    return array.toString()
}
internal fun decodeWords(raw: String): List<Word> {
    val array=JSONArray(raw)
    return List(array.length()) {i->array.getJSONObject(i).let {j->Word(j.getString("text"),j.optString("phonetic"),j.optString("type"),j.optString("meaning"),j.optString("example"),j.optString("translation"),j.optString("category","自訂分類"),j.optBoolean("starred"),j.optBoolean("mastered"),j.optString("note"),j.optString("id").ifBlank {UUID.randomUUID().toString()},j.optString("source","user"))}}
}
