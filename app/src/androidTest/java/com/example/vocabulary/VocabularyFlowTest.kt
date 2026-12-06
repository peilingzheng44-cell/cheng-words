package com.example.vocabulary

import android.os.Build
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.closeSoftKeyboard
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/** Runs only on an emulator so connected checks never clear the user's phone data. */
class VocabularyFlowTest {
    @get:Rule val compose=createEmptyComposeRule()
    private var scenario: ActivityScenario<MainActivity>?=null
    private val context get()=InstrumentationRegistry.getInstrumentation().targetContext
    private val deck=listOf(Word("make up your mind",meaning="下定決心"),Word("look forward to",meaning="期待"),Word("in the long run",meaning="長遠來看"))
    @Before fun setup() {
        assumeTrue("UI fixtures are restricted to emulators",Build.HARDWARE in listOf("goldfish","ranchu") || Build.FINGERPRINT.contains("generic"))
        context.getSharedPreferences("cheng_words",0).edit().clear().commit()
        WordStore(context).save(deck)
        scenario=ActivityScenario.launch(MainActivity::class.java)
    }
    @After fun close() {scenario?.close()}
    @Test fun phraseFlipsAndNotePersists() {
        compose.onNodeWithText("單字庫",useUnmergedTree=true).performClick()
        compose.onNodeWithText(deck[0].text).performClick()
        compose.onNodeWithContentDescription("輕觸卡片翻面  ↻").performClick()
        compose.onNodeWithText("下定決心").assertIsDisplayed()
        compose.onNodeWithText("筆記").performScrollTo().performClick()
        compose.onNodeWithText("寫下你的記憶連結…").performTextInput("Remember the entire phrase")
        closeSoftKeyboard()
        compose.onNodeWithText("儲存筆記").performClick()
        compose.runOnIdle {assertEquals("Remember the entire phrase",WordStore(context).load().first {it.id==deck[0].id}.note)}
    }
    @Test fun renameAndDeleteKeepStableIdentity() {
        compose.onNodeWithText("單字庫",useUnmergedTree=true).performClick()
        compose.onNodeWithContentDescription("編輯或刪除 ${deck[0].text}").performClick()
        compose.onNodeWithText("英文／片語").performTextClearance()
        val phrase="Make up your mind and keep going even when the road gets difficult"
        compose.onNodeWithText("英文／片語").performTextInput(phrase)
        closeSoftKeyboard();compose.onNodeWithText("儲存").performClick()
        compose.runOnIdle {assertEquals(phrase,WordStore(context).load().first {it.id==deck[0].id}.text)}
        compose.onNodeWithContentDescription("編輯或刪除 $phrase").performClick()
        compose.onNodeWithText("刪除此筆內容").performScrollTo().performClick()
        compose.onNodeWithText("刪除",substring=false).performClick()
        compose.runOnIdle {assertFalse(WordStore(context).load().any {it.id==deck[0].id})}
    }
    @Test fun quizRequiresAnAnswerBeforeContinuing() {
        compose.onNodeWithText("挑戰",useUnmergedTree=true).performClick()
        compose.onNodeWithText("英文選中文").performClick()
        compose.onNodeWithText("確認答案").assertIsNotEnabled()
        compose.onNodeWithText("A").performClick()
        compose.onNodeWithText("確認答案").performClick()
        compose.onNodeWithText("下一題").assertIsEnabled()
    }
}
