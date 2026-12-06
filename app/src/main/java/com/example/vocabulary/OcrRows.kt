package com.example.vocabulary

import kotlin.math.max
import kotlin.math.min

data class OcrLine(val text: String,val left: Int,val top: Int,val right: Int,val bottom: Int)
/** Reunite text blocks on the same printed row, including a Chinese column beside English. */
fun arrangeOcrLines(lines: List<OcrLine>): String {
    val groups=mutableListOf<MutableList<OcrLine>>()
    lines.filter {it.text.isNotBlank()}.sortedWith(compareBy<OcrLine> {it.top}.thenBy {it.left}).forEach {line->
        val group=groups.lastOrNull {row->val first=row.first();val overlap=min(first.bottom,line.bottom)-max(first.top,line.top);overlap>0 && overlap.toFloat()/min(first.bottom-first.top,line.bottom-line.top).coerceAtLeast(1)>=.55f}
        if(group==null) groups.add(mutableListOf(line)) else group.add(line)
    }
    return groups.joinToString("\n") {row->
        var chinese=false
        buildString {row.sortedBy {it.left}.forEach {line->
            val cjk=line.text.firstOrNull {it.isLetter()}?.let {it.code in 0x3400..0x9FFF} ?: false
            if(isNotEmpty()) append(if(cjk&&!chinese) "\t" else " ")
            append(line.text.trim());chinese=chinese||cjk
        }}
    }
}
