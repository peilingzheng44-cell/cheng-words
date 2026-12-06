# CHENG WORDS 1.2

Kotlin / Jetpack Compose Android 單字與片語 App。最低支援 Android 7.0（API 24）。

## 1.2 照片與音樂更新

- 新增 13 張使用者提供的原始照片，首頁可滑動並定時輪播；點橫幅右下角設定，或「我的」頁面「首頁照片輪播」，可暫停及選擇 3／5／10／15／30 秒，預設 5 秒。離開首頁、背景或手動滑動時暫停計時。
- 首頁改為細銀鏈、黑紙、冰藍網格與照片拼貼，調整標題、進度卡和橫幅比例；音樂、入口橫幅及「我的」頁面增加照片。照片牆可點開放大並左右滑動。
- 首頁「追光單字」進入線上音樂。內建已驗證的范丞丞 YouTube 正式發行曲目、Spotify 歌手與公開歌單連結，可從官方搜尋找到更多歌曲，複製分享連結貼回 App。
- 支援 Spotify 歌曲／專輯／歌手／歌單與 YouTube 影片／歌單連結，讀取官方 oEmbed 名稱、自訂名稱、移除收藏。使用官方嵌入播放器，另提供「在平台開啟」。完整播放、登入、內容可用性與地區限制由平台決定。
- 使用網路權限載入官方串流播放器；未設定開發者 API 金鑰，因此搜尋在 Spotify／YouTube 官方介面完成。沒有下載或抽取音訊、歌詞同步與帳號同步。播放手機音樂檔案仍可使用。

## 1.1 單字與匯入功能

- 新安裝從空白單字庫開始；升級時只移除舊版 12 筆內建起始單字，保留自行加入的內容。遷移前原始資料保存在 App 本機偏好設定的備份欄位。
- 英文欄位可輸入單字、長片語、完整句子與空格，保留大小寫與標點，App 不設定輸入字數上限。清單與卡片會換行顯示。
- 點單字庫每列的 `⋮` 或單字卡右上角，可修改英文、中文、詞性、音標、分類、例句、翻譯、筆記，或確認刪除整筆內容。
- 每筆內容使用固定 ID，改名後仍保留收藏、掌握狀態與筆記。
- 照片使用完整拍攝輸出；可先拖曳四角選取辨識範圍、移動框線或旋轉照片，再進行 OCR。
- 支援純英文／中英混合 OCR。辨識後保留整行片語，先校對文字及表格，再匯出真正的 `.xlsx`，或確認後直接加入 App。
- 支援 Excel 匯出全部、下載空白範本、讀取 `.xlsx`、勾選匯入項目，並預覽新增／更新／略過數量。重複內容可保留原資料或以 Excel 覆蓋。
- 開啟相機、檔案選擇器或外部 Excel 時，校對草稿及待匯出檔案暫存在 App 快取，減少切換 App 後遺失內容。

## 照片 → Excel → App

1. 首頁選「拍照掃描」，或單字庫右上方選單選「拍照選取範圍」。
2. 拍照／選取相簿照片，拖曳四角排除不要的部分，按「確認範圍並辨識」。
3. 校對文字，每行一筆完整英文／片語；中文可用 `｜` 或 Tab 分隔。
4. 按「整理為 Excel 表格」，可修改英文與中文、取消勾選或移除多餘列。
5. 按「匯出 Excel」，選擇儲存位置；可按「開啟剛匯出的 Excel」使用手機上的 Excel 編輯軟體校對。
6. 按「讀回 Excel」或「選取 Excel 匯入」，選擇修改後的 `.xlsx`。
7. 檢查表格、勾選項目與重複資料處理方式，最後按「確認匯入 App」。

也可從單字庫右上方選單進入「Excel 匯入／匯出」。

## Excel 格式

讀取第一張工作表，第一列必須包含 `英文／片語`（也接受 `English`、`Word`、`Phrase`）欄。建議使用 App 的空白範本。

匯出欄位依序為：英文／片語、中文釋義、詞性、音標、分類、英文例句、例句翻譯、筆記、已收藏、已掌握、ID。

中文與其餘欄位可留白。保留 ID 欄可在 Excel 改名後更新原內容；未保留 ID 時，App 依忽略大小寫、合併多餘空白後的英文判斷重複。App 不計算 Excel 公式，未計算公式請先貼上為值。舊 `.xls` 請先另存為 `.xlsx`。

App 文字欄位不設字數上限；Excel 格式本身每格上限為 32,767 字元，超過時會顯示匯出提示，不會截斷 App 原資料。

## 既有功能與範圍

翻卡、英文發音、例句朗讀、收藏、掌握標記、筆記、分類搜尋、五種測驗與本機音訊播放均保留。選擇題需要至少 2 筆含中文釋義的內容；聽寫可使用尚無釋義的片語。空白單字庫會引導新增或匯入。

OCR 不提供自動翻譯，清晰度、拍攝角度與排版仍會影響結果，請在匯入前校對。音樂可使用官方線上播放器或匯入本機檔案；沒有歌詞同步、帳號或雲端同步。英文朗讀需裝置具備可用的英文 TTS 引擎。

OCR API 參考：[Google ML Kit Android 官方文件](https://developers.google.com/ml-kit/vision/text-recognition/v2/android)。

## 執行與驗證

```powershell
$env:JAVA_HOME = 'C:/Program Files/Android/Android Studio/jbr'
./gradlew.bat assembleDebug testDebugUnitTest lintDebug assembleDebugAndroidTest
```

APK：`app/build/outputs/apk/debug/app-debug.apk`。`VocabularyFlowTest` 僅允許在模擬器使用測試資料，不會清除實體手機的使用者資料。

## 視覺與照片

最新介面依 2026-10-24 提供的參考圖製作。版面、字體、裝飾素材與生成提示見 [DESIGN.md](DESIGN.md)。真人照片直接使用使用者提供的原始 JPG／PNG；只有銀飾與紙框使用獨立裝飾素材。

- `fcc_home.jpg`：第一張照片，保留於素材庫。
- `fcc_profile.jpg`：先前提供的第二張照片，保留於素材庫。
- `fcc_music.jpg`：先前提供的第三張照片，用於本機音樂封面。
- `fcc_photo_01.png` 至 `fcc_photo_13.png`：本次 13 張原始照片，用於首頁輪播、橫幅、線上音樂與照片牆。

照片位於 `app/src/main/res/drawable-nodpi/`，隨 App 打包；沒有使用 AI 人像。

## 官方音樂介面參考

- [YouTube Android 嵌入播放](https://developers.google.com/youtube/android)
- [YouTube WebView Referer 與播放器要求](https://developers.google.com/youtube/terms/required-minimum-functionality)
- [Spotify Embeds](https://developer.spotify.com/documentation/embeds)
- [Spotify oEmbed](https://developer.spotify.com/documentation/embeds/reference/oembed)

所有歌曲與照片設定儲存在獨立 SharedPreferences，升級不變更單字資料。
