package com.example.vocabulary

import java.io.ByteArrayInputStream
import java.io.InputStream
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import javax.xml.parsers.DocumentBuilderFactory
import org.w3c.dom.Element

/** A small, text-only OOXML workbook reader/writer. No macros, external links, or formula execution. */
object XlsxCodec {
    const val MIME="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
    val headers=listOf("英文／片語","中文釋義","詞性","音標","分類","英文例句","例句翻譯","筆記","已收藏","已掌握","ID")
    private fun escape(s: String)=s.filter {it=='\t'||it=='\n'||it=='\r'||it.code>=32}.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;").replace("'","&apos;")
    private fun column(i: Int): String {var n=i+1;var result="";while(n>0) {n--;result=('A'+n%26)+result;n/=26};return result}
    fun write(output: OutputStream,words: List<Word>) {
        val rows=listOf(headers)+words.map {w->listOf(w.text,w.meaning,w.type,w.phonetic,w.category,w.example,w.translation,w.note,if(w.starred) "是" else "否",if(w.mastered) "是" else "否",w.id)}
        rows.flatten().forEach {require(it.length<=32767) {"Excel 單一儲存格最多 32,767 個字元；App 內容仍會保留，請縮短過長欄位後再匯出。"}}
        ZipOutputStream(output).use {zip->
            fun part(name: String,text: String) {zip.putNextEntry(ZipEntry(name));zip.write(text.toByteArray(Charsets.UTF_8));zip.closeEntry()}
            part("[Content_Types].xml","""<?xml version="1.0" encoding="UTF-8"?><Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types"><Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/><Default Extension="xml" ContentType="application/xml"/><Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/><Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/><Override PartName="/xl/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/></Types>""")
            part("_rels/.rels","""<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/></Relationships>""")
            part("xl/workbook.xml","""<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships"><sheets><sheet name="單字與片語" sheetId="1" r:id="rId1"/></sheets></workbook>""")
            part("xl/_rels/workbook.xml.rels","""<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/><Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/></Relationships>""")
            part("xl/styles.xml","""<styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main"><fonts count="2"><font><sz val="11"/><name val="Calibri"/></font><font><b/><color rgb="FFFFFFFF"/><sz val="11"/><name val="Calibri"/></font></fonts><fills count="3"><fill><patternFill patternType="none"/></fill><fill><patternFill patternType="gray125"/></fill><fill><patternFill patternType="solid"><fgColor rgb="FF19506B"/><bgColor indexed="64"/></patternFill></fill></fills><borders count="1"><border/></borders><cellStyleXfs count="1"><xf numFmtId="0" fontId="0" fillId="0" borderId="0"/></cellStyleXfs><cellXfs count="2"><xf numFmtId="0" fontId="0" fillId="0" borderId="0" xfId="0" applyAlignment="1"><alignment vertical="top" wrapText="1"/></xf><xf numFmtId="0" fontId="1" fillId="2" borderId="0" xfId="0" applyFont="1" applyFill="1" applyAlignment="1"><alignment vertical="center" wrapText="1"/></xf></cellXfs><cellStyles count="1"><cellStyle name="Normal" xfId="0" builtinId="0"/></cellStyles></styleSheet>""")
            val sheet=buildString {
                append("""<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main"><sheetViews><sheetView workbookViewId="0"><pane ySplit="1" topLeftCell="A2" activePane="bottomLeft" state="frozen"/></sheetView></sheetViews><cols><col min="1" max="2" width="38" customWidth="1"/><col min="3" max="5" width="20" customWidth="1"/><col min="6" max="8" width="48" customWidth="1"/><col min="9" max="10" width="12" customWidth="1"/><col min="11" max="11" width="38" customWidth="1"/></cols><sheetData>""")
                rows.forEachIndexed {r,row->append("<row r=\"${r+1}\"${if(r==0) " ht=\"30\" customHeight=\"1\"" else ""}>");row.forEachIndexed {c,value->append("<c r=\"${column(c)}${r+1}\" t=\"inlineStr\" s=\"${if(r==0) 1 else 0}\"><is><t xml:space=\"preserve\">${escape(value)}</t></is></c>")};append("</row>")}
                append("</sheetData><autoFilter ref=\"A1:K${rows.size}\"/></worksheet>")
            }
            part("xl/worksheets/sheet1.xml",sheet)
        }
    }
    private fun xml(bytes: ByteArray): Element {
        val text=bytes.toString(Charsets.UTF_8).replace("\u0000","")
        require(!Regex("<!\\s*(DOCTYPE|ENTITY)",RegexOption.IGNORE_CASE).containsMatchIn(text)) {"不支援含外部實體的 Excel。"}
        val factory=DocumentBuilderFactory.newInstance().apply {isNamespaceAware=true;isExpandEntityReferences=false}
        runCatching {factory.setFeature("http://xml.org/sax/features/external-general-entities",false)}
        runCatching {factory.setFeature("http://xml.org/sax/features/external-parameter-entities",false)}
        val builder=factory.newDocumentBuilder()
        builder.setEntityResolver {_,_->throw org.xml.sax.SAXException("不允許外部 XML 實體。")}
        return builder.parse(ByteArrayInputStream(bytes)).documentElement
    }
    private fun Element.children(tag: String): List<Element> {val nodes=getElementsByTagNameNS("*",tag);return (0 until nodes.length).map {nodes.item(it) as Element}}
    fun read(input: InputStream): List<Word> {
        val parts=mutableMapOf<String,ByteArray>();var total=0
        ZipInputStream(input).use {zip->
            while(true) {val entry=zip.nextEntry ?: break;val data=java.io.ByteArrayOutputStream();val buffer=ByteArray(8192);var size=0
                while(true) {val n=zip.read(buffer);if(n<0) break;size+=n;total+=n;require(size<=12_000_000&&total<=60_000_000) {"Excel 太大，請拆分成較小的檔案後匯入。"};if(entry.name.endsWith(".xml")||entry.name.endsWith(".rels")) data.write(buffer,0,n)}
                if(data.size()>0) parts[entry.name.trimStart('/')]=data.toByteArray();zip.closeEntry()
            }
        }
        val workbook=xml(parts["xl/workbook.xml"] ?: error("請選擇 .xlsx 格式的 Excel 檔案。"))
        val first=workbook.children("sheet").firstOrNull() ?: error("Excel 沒有工作表。")
        val rid=first.getAttributeNS("http://schemas.openxmlformats.org/officeDocument/2006/relationships","id")
        val rels=xml(parts["xl/_rels/workbook.xml.rels"] ?: error("Excel 工作表關聯遺失。"))
        val relation=rels.children("Relationship").firstOrNull {it.getAttribute("Id")==rid} ?: error("無法讀取第一個工作表。")
        require(relation.getAttribute("TargetMode")!="External") {"不支援外部工作表。"}
        val target=relation.getAttribute("Target");require(!target.split('/').contains("..")) {"無效的工作表路徑。"}
        val sheetName=if(target.startsWith('/')) target.trimStart('/') else "xl/$target"
        val sheet=xml(parts[sheetName] ?: error("找不到工作表。"))
        val strings=parts["xl/sharedStrings.xml"]?.let {xml(it).children("si").map {si->si.children("t").joinToString("") {it.textContent}}} ?: emptyList()
        val rows=sheet.children("row").map {row->
            val cells=mutableMapOf<Int,String>();var next=0
            row.children("c").forEach {cell->
                val letters=cell.getAttribute("r").takeWhile {it.isLetter()};var index=0;letters.forEach {index=index*26+(it.uppercaseChar()-'A'+1)};index=if(letters.isEmpty()) next else index-1;next=index+1
                val cached=cell.children("v").firstOrNull()?.textContent.orEmpty()
                require(cell.children("f").isEmpty()||cached.isNotEmpty()) {"有公式尚未計算，請先在 Excel 將內容貼上為值。"}
                cells[index]=when(cell.getAttribute("t")) {"s"->strings.getOrElse(cached.toIntOrNull() ?: -1) {error("Excel 字串索引無效。")};"inlineStr"->cell.children("t").joinToString("") {it.textContent};else->cached}
            };cells
        }.filter {row->row.values.any {it.isNotBlank()}}
        if(rows.isEmpty()) return emptyList()
        fun key(s: String)=s.trim().lowercase().replace(Regex("[\\s_／/（）()]+"),"")
        val aliases=listOf(setOf("英文片語","英文","english","word","phrase","單字","片語","英文單字片語"),setOf("中文釋義","中文","meaning","translation","chinese","釋義"),setOf("詞性","type","pos"),setOf("音標","phonetic"),setOf("分類","category"),setOf("英文例句","example"),setOf("例句翻譯","exampletranslation"),setOf("筆記","note","notes"),setOf("已收藏","starred","favorite"),setOf("已掌握","mastered"),setOf("id","識別碼"))
        val header=rows.first().mapValues {key(it.value)}
        val columns=aliases.map {names->header.entries.firstOrNull {it.value in names}?.key}
        require(columns[0]!=null) {"第一列請使用「英文／片語」或「English」欄名；第二欄建議為「中文釋義」。"}
        fun truth(s: String)=s.trim().lowercase() in setOf("是","true","1","yes","y","✓")
        return rows.drop(1).mapNotNull {row->
            fun cell(i: Int)=columns[i]?.let {row[it]}.orEmpty()
            if(cell(0).isBlank()) null else Word(text=cell(0).trim(),meaning=cell(1).trim(),type=cell(2),phonetic=cell(3),category=cell(4).ifBlank {"自訂分類"},example=cell(5),translation=cell(6),note=cell(7),starred=truth(cell(8)),mastered=truth(cell(9)),id=cell(10).ifBlank {java.util.UUID.randomUUID().toString()})
        }
    }
}
