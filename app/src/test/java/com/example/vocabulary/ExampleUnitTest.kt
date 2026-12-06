package com.example.vocabulary

import org.junit.Assert.*
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

class VocabularyDataTest {
    @Test fun freshInstallHasNoSeedWords() {assertTrue(starterWords.isEmpty())}
    @Test fun migrationRemovesOnlyLegacySeedsAndPreservesUserContent() {
        val seed=Word("inspiration",source="legacy")
        val userPhrase=Word("look forward to seeing you",meaning="期待再見",note="keep this",source="legacy")
        val newUserWord=Word("dream",meaning="自行新增")
        val result=removeLegacySeeds(listOf(seed,userPhrase,newUserWord))
        assertEquals(listOf(userPhrase.id,newUserWord.id),result.map {it.id})
        assertEquals("keep this",result.first().note)
        assertTrue(result.all {it.source=="user"})
        assertEquals(result,removeLegacySeeds(result))
    }
    @Test fun renameUsesStableIdAndDoesNotDuplicateOrLoseNotes() {
        val original=Word("look forward to",meaning="期待",note="my note",starred=true)
        val changed=original.copy(text="look forward to seeing you again",meaning="期待再相見")
        val merged=mergeWords(listOf(original),listOf(changed),true)
        assertEquals(1,merged.words.size);assertEquals(1,merged.updated)
        assertEquals(original.id,merged.words.single().id);assertEquals("my note",merged.words.single().note)
        assertTrue(merged.words.single().starred)
    }
    @Test fun mergeOffersSkipOrReplaceAndDetectsConflictingIds() {
        val a=Word("Make up your mind",meaning="原本")
        val b=Word("another phrase",meaning="保留")
        val duplicate=Word(" make   up your MIND ",meaning="新釋義")
        assertEquals("原本",mergeWords(listOf(a),listOf(duplicate),false).words.single().meaning)
        val overwrite=mergeWords(listOf(a),listOf(duplicate),true)
        assertEquals(a.id,overwrite.words.single().id);assertEquals("新釋義",overwrite.words.single().meaning)
        val conflict=mergeWords(listOf(a,b),listOf(a.copy(text=b.text)),true)
        assertEquals(1,conflict.skipped);assertEquals(listOf(a,b),conflict.words)
    }
    @Test fun phrasesPreserveSpacesCasePunctuationAndLongContent() {
        val long="Don't give up on your dreams, even when life gets difficult. ".repeat(100)
        val w=Word(long,meaning="很長的內容")
        assertEquals(long,w.text)
        val parsed=parseRecognizedLines("Look forward to seeing you again ｜ 期待再次見面\n$long")
        assertEquals(2,parsed.size);assertEquals("Look forward to seeing you again",parsed[0].text)
        assertEquals("期待再次見面",parsed[0].meaning);assertEquals(long.trim(),parsed[1].text)
        assertEquals(phraseKey("look  forward\nto"),phraseKey(" LOOK forward to "))
    }
    @Test fun cropCoordinatesAndHandlesStayWithinImage() {
        val pixels=CropRegion(.25f,.1f,.75f,.9f).pixels(720,540)
        assertEquals(PixelCrop(180,54,540,486),pixels)
        val moved=CropRegion(.2f,.2f,.8f,.8f).moved(4f,-4f)
        assertEquals(1f,moved.right,.0001f);assertEquals(0f,moved.top,.0001f)
        val corner=moved.corner(0,10f,10f)
        assertTrue(corner.right-corner.left>=.0299f);assertTrue(corner.bottom-corner.top>=.0299f)
    }
    @Test fun ocrJoinsEnglishFragmentsAndAlignsChineseColumns() {
        val result=arrangeOcrLines(listOf(OcrLine("look forward to",10,10,180,30),OcrLine("期待",240,11,300,31),OcrLine("seeing you",10,55,110,75),OcrLine("again",130,56,180,76)))
        assertEquals("look forward to\t期待\nseeing you again",result)
        val rows=parseRecognizedLines(result)
        assertEquals("look forward to",rows[0].text);assertEquals("期待",rows[0].meaning)
        assertEquals("seeing you again",rows[1].text)
    }
    @Test fun xlsxRoundTripPreservesLongPhrasesAllFieldsAndIds() {
        val words=listOf(Word("Don't give up & keep going ".repeat(70).trim(),meaning="不要放棄 <繼續前進>",type="phr.",phonetic="/test/",category="我的片語",example="Keep going!",translation="繼續！",note="first\nsecond",starred=true,mastered=true),Word("=HYPERLINK(\"https://example.invalid\",\"safe literal\")",meaning="文字內容"))
        val out=ByteArrayOutputStream();XlsxCodec.write(out,words)
        assertEquals(words,XlsxCodec.read(ByteArrayInputStream(out.toByteArray())))
        val parts=unzip(out.toByteArray());assertFalse(parts.getValue("xl/worksheets/sheet1.xml").contains("<f>"))
        assertTrue(parts.getValue("xl/worksheets/sheet1.xml").contains("state=\"frozen\""))
    }
    @Test fun emptyTemplateReadsAsEmptyList() {
        val out=ByteArrayOutputStream();XlsxCodec.write(out,emptyList())
        assertTrue(XlsxCodec.read(ByteArrayInputStream(out.toByteArray())).isEmpty())
    }
    @Test fun readsExcelSharedStringsRichTextSparseColumnsAndFirstSheetRelationship() {
        val fixture=fixture("""<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main"><sheetData><row r="1"><c r="A1" t="s"><v>0</v></c><c r="D1" t="s"><v>1</v></c></row><row r="2"><c r="A2" t="s"><v>2</v></c><c r="D2" t="inlineStr"><is><t>下定決心</t></is></c></row></sheetData></worksheet>""","""<sst xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main"><si><t>English</t></si><si><t>Meaning</t></si><si><r><t xml:space="preserve">make up </t></r><r><t>your mind</t></r></si></sst>""")
        val row=XlsxCodec.read(ByteArrayInputStream(fixture)).single()
        assertEquals("make up your mind",row.text);assertEquals("下定決心",row.meaning)
    }
    @Test fun rejectsExternalEntitiesAndUncalculatedFormulas() {
        val external=fixture("""<!DOCTYPE worksheet [<!ENTITY xxe SYSTEM "file:///etc/passwd">]><worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main"><sheetData/></worksheet>""")
        assertTrue(runCatching {XlsxCodec.read(ByteArrayInputStream(external))}.isFailure)
        val formula=fixture("""<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main"><sheetData><row><c r="A1"><f>A2</f></c></row></sheetData></worksheet>""")
        assertTrue(runCatching {XlsxCodec.read(ByteArrayInputStream(formula))}.isFailure)
    }
    private fun fixture(sheet: String,shared: String?=null): ByteArray {
        val out=ByteArrayOutputStream();ZipOutputStream(out).use {z->
            fun part(name: String,text: String) {z.putNextEntry(ZipEntry(name));z.write(text.toByteArray());z.closeEntry()}
            part("xl/workbook.xml","""<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships"><sheets><sheet name="Words" sheetId="4" r:id="rId4"/></sheets></workbook>""")
            part("xl/_rels/workbook.xml.rels","""<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId4" Target="worksheets/sheet4.xml" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet"/></Relationships>""")
            part("xl/worksheets/sheet4.xml",sheet);if(shared!=null) part("xl/sharedStrings.xml",shared)
        };return out.toByteArray()
    }
    private fun unzip(bytes: ByteArray): Map<String,String> {val parts=mutableMapOf<String,String>();ZipInputStream(ByteArrayInputStream(bytes)).use {z->while(true) {val e=z.nextEntry ?: break;parts[e.name]=z.readBytes().toString(Charsets.UTF_8)}};return parts}
}
