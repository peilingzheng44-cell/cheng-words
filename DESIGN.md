# 視覺版本 2026-10-24

以使用者最新提供的三畫面設計圖為準，對齊首頁、今日單字、單字庫的結構與黑白銀飾、冰藍配色。資料數量與每日進度顯示使用者的真實紀錄。

- 真人照片直接使用已提供的 JPG／PNG，不以 AI 重新繪製人物。
- 裝飾素材使用內建 image_gen 工具產生，隨 App 打包。
- 黑底銀鍊素材：`app/src/main/res/drawable-nodpi/gothic_texture.png`
- 白紙銀飾卡框：`app/src/main/res/drawable-nodpi/gothic_paper.png`
- 主要畫面實作：`app/src/main/java/com/example/vocabulary/ChengStyle.kt`
- 字體：Pirata One、Noto Serif TC、Libre Caslon Text、Caveat。字體由 Google Fonts 官方倉庫取得，OFL 授權文件位於 `app/src/main/assets/licenses/`。

## 黑底裝飾生成提示

Asset type: ornamental background texture for an Android app, tall portrait 2:3. Primary request: intricate photorealistic gothic Y2K scrapbook collage, predominantly jet black distressed paper and brushed silver chrome. Icy cyan blue crystal shards at upper right and lower left, realistic draped silver jewelry chains entering from top left and around outer edges, ornate narrow chrome gothic crosses at upper right and lower left, very fine wireframe butterfly wings at upper right, a few small brilliant chrome four-point north stars. A chrome puff heart near bottom right. Composition: ornaments clustered at outer border; center mostly deep black untextured enough for UI overlay. Premium fashion fan magazine, tactile metallic photographic objects, dramatic silver highlights. Colors black, silver, white, icy cyan only. NO people, no faces, no words, no letters, no text, no UI, no phone frame. This is a decorative texture behind live app controls, not an app screenshot.

## 白紙卡框生成提示

Asset type: blank portrait paper frame for a gothic vocabulary flashcard app, portrait 2:3. Create a photographic premium white paper stationery card with subtle paper grain and a glowing thin icy-blue rim, very fine worn black ink edge details. Four elaborate miniature chrome silver jewelry gothic crosses and silver four-point star charms attached along extreme outer border: tall thin silver cross on upper left side; larger elegant silver cross lower right corner; tiny sparkle at upper center; airy blue ice fragments and silver chain fine details at corners only. The central 80 percent should be almost plain warm white/off-white uninterrupted space, because live app typography will be placed over it. Keep frame thin, bright white dominates. Icy pale cyan, silver, black ink only. No text, no letters, no people, no photos, no watermark, no UI. Faithful tactile Y2K gothic scrapbook style, metallic real jewelry detail, very minimal visual noise.


## 1.2 細節調整

13 張新照片以原檔打包，未重繪、濾鏡或修改人物。Compose 在顯示時裁切照片，橫幅的文字、漸層與裝飾為獨立圖層。首頁輪播見 `PhotoGallery.kt`，官方音樂畫面見 `OnlineMusicScreen.kt`。

將原背景降至 16% 透明度，疊上 Canvas 細銀鏈、冰藍網格與小星芒，減少大面積水晶裝飾，讓黑紙、銀飾與照片的比例更接近參考。首頁進度、字級與入口橫幅縮小；兩個橫幅各增加一張照片。音樂使用照片卡與官方播放器，保留平台標誌與控制。
