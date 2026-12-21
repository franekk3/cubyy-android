package com.cubyy.timer.ui.localization

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text as MaterialText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit

val LocalAppLanguage = compositionLocalOf { "en" }

data class SupportedLanguage(val code: String, val nativeName: String)

val supportedLanguages = listOf(
    SupportedLanguage("en", "English"),
    SupportedLanguage("pl", "Polski"),
    SupportedLanguage("de", "Deutsch"),
    SupportedLanguage("es", "Español"),
    SupportedLanguage("fr", "Français"),
    SupportedLanguage("ru", "Русский"),
    SupportedLanguage("uk", "Українська"),
    SupportedLanguage("ja", "日本語"),
    SupportedLanguage("zh", "简体中文")
)

private val eastAsianTranslations = mapOf(
    "Remove wallpapers" to ("壁紙を削除" to "移除壁纸"),
    "Save scramble image" to ("スクランブル画像を保存" to "保存打乱图像"),
    "Scramble image saved" to ("スクランブル画像を保存しました" to "打乱图像已保存"),
    "Could not save scramble image" to ("スクランブル画像を保存できませんでした" to "无法保存打乱图像"),
    "GAN timer graphic size" to ("GANタイマーの表示サイズ" to "GAN 计时器图形大小"),
    "Device support" to ("対応デバイス" to "设备支持"),
    "Fully supported" to ("完全対応" to "完全支持"),
    "Partially supported" to ("一部対応" to "部分支持"),
    "Not supported" to ("非対応" to "不支持"),
    "Not tested" to ("未テスト" to "未测试"),
    "Session statistics" to ("セッション統計" to "会话统计"),
    "Session averages" to ("セッション平均" to "会话平均值"),
    "More statistics" to ("その他の統計" to "更多统计"),
    "Cubyy is a speedcubing timer with session statistics, WCA scrambles and smart cube integration. Customize your timer and keep your progress in one place." to ("Cubyy はセッション統計、WCA スクランブル、スマートキューブ連携に対応したスピードキューブタイマーです。タイマーを好みに合わせて進捗を管理できます。" to "Cubyy 是一款速拧计时器，提供会话统计、WCA 打乱和智能魔方集成。自定义计时器，在同一处跟踪进度。"),
    "Choose media" to ("メディアを選択" to "选择媒体"),
    "Change media" to ("メディアを変更" to "更换媒体"),
    "Choose an image, GIF or video for both orientations or set each separately." to ("画像、GIF、動画を両方の向きに設定するか、個別に選択します。" to "为两个方向选择图片、GIF 或视频，也可分别设置。"),
    "Timer" to ("タイマー" to "计时器"),
    "Stats" to ("統計" to "统计"),
    "Settings" to ("設定" to "设置"),
    "Overall" to ("全体" to "总览"),
    "Session" to ("セッション" to "会话"),
    "Solves" to ("記録数" to "还原次数"),
    "Charts & Stats" to ("グラフと統計" to "图表与统计"),
    "General" to ("一般" to "常规"),
    "Behavior" to ("動作" to "行为"),
    "Appearance" to ("外観" to "外观"),
    "Data" to ("データ" to "数据"),
    "Project Information" to ("プロジェクト情報" to "项目信息"),
    "All sections" to ("すべての項目" to "所有分类"),
    "Timer & Inspection" to ("タイマーとインスペクション" to "计时与观察"),
    "WCA Inspection" to ("WCA インスペクション" to "WCA 观察时间"),
    "Haptic Feedback" to ("振動フィードバック" to "触觉反馈"),
    "Hide timer while solving" to ("計測中にタイマーを隠す" to "还原时隐藏计时"),
    "Language" to ("言語" to "语言"),
    "Choose app language" to ("アプリの言語を選択" to "选择应用语言"),
    "Choose language" to ("言語を選択" to "选择语言"),
    "Choose a language" to ("言語を選択" to "选择语言"),
    "Choose theme mode" to ("表示モードを選択" to "选择主题模式"),
    "Choose a color theme" to ("配色を選択" to "选择配色"),
    "Choose an app font" to ("フォントを選択" to "选择应用字体"),
    "Theme" to ("テーマ" to "主题"),
    "Color theme" to ("テーマカラー" to "主题颜色"),
    "Font" to ("フォント" to "字体"),
    "App font" to ("アプリのフォント" to "应用字体"),
    "System" to ("システム" to "系统"),
    "Light" to ("ライト" to "浅色"),
    "Dark" to ("ダーク" to "深色"),
    "Dynamic" to ("ダイナミック" to "动态"),
    "Blue" to ("青" to "蓝色"),
    "Green" to ("緑" to "绿色"),
    "Yellow" to ("黄" to "黄色"),
    "Red" to ("赤" to "红色"),
    "Custom" to ("カスタム" to "自定义"),
    "Continue" to ("続ける" to "继续"),
    "Next" to ("次へ" to "下一步"),
    "Back" to ("戻る" to "返回"),
    "Skip setup" to ("設定をスキップ" to "跳过设置"),
    "Finish setup" to ("設定を完了" to "完成设置"),
    "Configure from scratch" to ("最初から設定" to "从头设置"),
    "Welcome to Cubyy" to ("Cubyy へようこそ" to "欢迎使用 Cubyy"),
    "Set up the app your way. You can change these choices later in Settings." to ("アプリを好みに合わせて設定します。後で設定から変更できます。" to "按喜好设置应用，之后可在设置中更改。"),
    "Restore or start fresh" to ("復元または新規設定" to "恢复或重新设置"),
    "Restore a full Cubyy backup or configure the app from scratch." to ("Cubyy の完全なバックアップを復元するか、新しく設定します。" to "恢复 Cubyy 完整备份或从头设置应用。"),
    "Load backup" to ("バックアップを読み込む" to "加载备份"),
    "Cancel" to ("キャンセル" to "取消"),
    "Save" to ("保存" to "保存"),
    "Apply" to ("適用" to "应用"),
    "Delete" to ("削除" to "删除"),
    "Create" to ("作成" to "创建"),
    "Done" to ("完了" to "完成"),
    "Edit" to ("編集" to "编辑"),
    "New session" to ("新しいセッション" to "新建会话"),
    "New Session" to ("新しいセッション" to "新建会话"),
    "Select session" to ("セッションを選択" to "选择会话"),
    "Choose a puzzle" to ("パズルを選択" to "选择魔方"),
    "Change puzzle" to ("パズルを変更" to "更换魔方"),
    "Current session" to ("現在のセッション" to "当前会话"),
    "Activity" to ("アクティビティ" to "活动"),
    "Best" to ("ベスト" to "最佳"),
    "Best today" to ("今日のベスト" to "今日最佳"),
    "Mean" to ("平均" to "平均"),
    "Worst" to ("ワースト" to "最差"),
    "Last" to ("直近" to "上一次"),
    "Best single" to ("ベストシングル" to "最佳单次"),
    "Time spent" to ("合計時間" to "总用时"),
    "By puzzle" to ("パズル別" to "按魔方"),
    "By session" to ("セッション別" to "按会话"),
    "Preview" to ("プレビュー" to "预览"),
    "Timer widgets" to ("タイマーのウィジェット" to "计时器小组件"),
    "Choose four statistics to display on the timer." to ("タイマーに表示する統計を 4 つ選択します。" to "选择计时器上显示的四项统计。"),
    "Choose a statistic" to ("統計を選択" to "选择统计项"),
    "Restore defaults" to ("初期設定に戻す" to "恢复默认值"),
    "Already in use" to ("使用中" to "已使用"),
    "Move up" to ("上へ移動" to "上移"),
    "Move down" to ("下へ移動" to "下移"),
    "Interface scale" to ("インターフェースの倍率" to "界面缩放"),
    "Show scramble preview" to ("スクランブルのプレビューを表示" to "显示打乱图预览"),
    "Display the puzzle diagram beside timer widgets" to ("タイマーのウィジェットの横に図を表示します" to "在计时器小组件旁显示魔方图"),
    "Scramble preview position" to ("プレビューの位置" to "打乱图位置"),
    "Scramble preview size" to ("プレビューのサイズ" to "打乱图大小"),
    "Left" to ("左" to "左侧"),
    "Center" to ("中央" to "居中"),
    "Right" to ("右" to "右侧"),
    "Wallpaper" to ("壁紙" to "壁纸"),
    "Set app wallpaper" to ("アプリの壁紙を設定" to "设置应用壁纸"),
    "Choose image" to ("画像を選択" to "选择图片"),
    "Change image" to ("画像を変更" to "更换图片"),
    "Remove" to ("削除" to "移除"),
    "Zoom" to ("拡大率" to "缩放"),
    "Horizontal position" to ("横位置" to "水平位置"),
    "Vertical position" to ("縦位置" to "垂直位置"),
    "Background tint" to ("背景の色合い" to "背景色调"),
    "Portrait" to ("縦向き" to "纵向"),
    "Landscape" to ("横向き" to "横向"),
    "Fit whole image" to ("画像全体を表示" to "显示完整图片"),
    "Fill screen" to ("画面に合わせる" to "填满屏幕"),
    "Data management" to ("データ管理" to "数据管理"),
    "Reset settings" to ("設定をリセット" to "重置设置"),
    "Delete all data" to ("すべてのデータを削除" to "删除全部数据"),
    "Delete all data?" to ("すべてのデータを削除しますか？" to "删除全部数据？"),
    "Reset settings?" to ("設定をリセットしますか？" to "重置设置？"),
    "Backup all" to ("すべてバックアップ" to "备份全部"),
    "Restore" to ("復元" to "恢复"),
    "Import" to ("インポート" to "导入"),
    "Export" to ("エクスポート" to "导出"),
    "About Cubyy" to ("Cubyy について" to "关于 Cubyy"),
    "View project on GitHub" to ("GitHub でプロジェクトを見る" to "在 GitHub 上查看项目"),
    "Visit Cubyy website" to ("Cubyy のウェブサイトを見る" to "访问 Cubyy 网站"),
    "Smart Cube Automation" to ("スマートキューブの自動化" to "智能魔方自动化"),
    "Navigation" to ("ナビゲーション" to "导航"),
    "Bluetooth device" to ("Bluetooth デバイス" to "蓝牙设备"),
    "Connect" to ("接続" to "连接"),
    "Disconnect" to ("切断" to "断开连接"),
    "Scan" to ("スキャン" to "扫描"),
    "Scramble" to ("スクランブル" to "打乱"),
    "No scramble" to ("スクランブルなし" to "无打乱"),
    "Expand scramble" to ("スクランブルを拡大" to "展开打乱公式"),
    "Standard" to ("標準" to "标准"),
    "Blindfold" to ("目隠し" to "盲拧"),
    "One hand" to ("片手" to "单手"),
    "Cube" to ("キューブ" to "魔方"),
    "Scroll to top" to ("先頭へ" to "返回顶部"),
    "Ready" to ("準備完了" to "就绪"),
    "Hold" to ("長押し" to "按住"),
    "Solving..." to ("計測中…" to "还原中…"),
)

private val translations = mapOf(
    "pl" to mapOf(
        "Timer" to "Timer", "Stats" to "Statystyki", "Settings" to "Ustawienia", "Overall" to "Ogólne", "Session" to "Sesja", "Solves" to "Ułożenia", "Charts & Stats" to "Wykresy i statystyki",
        "General" to "Ogólne", "Behavior" to "Zachowanie", "Appearance" to "Wygląd", "Data" to "Dane", "Project Information" to "Informacje o projekcie", "Choose a category to customize your timer." to "Wybierz kategorię, aby dostosować timer.", "All sections" to "Wszystkie sekcje",
        "Timer & Inspection" to "Timer i inspekcja", "WCA Inspection" to "Inspekcja WCA", "15-second countdown with haptic cues at 8s and 12s" to "Odliczanie 15 sekund z wibracjami w 8. i 12. sekundzie", "Hold-to-Start Duration" to "Czas przytrzymania przed startem", "Time to hold before the timer becomes ready (0.15–0.75s)" to "Jak długo przytrzymać, by uruchomić timer (0,15–0,75 s)", "Haptic Feedback" to "Wibracje", "Vibrate when ready, during inspection, and on solve stop" to "Wibracje przy gotowości, podczas inspekcji i po zatrzymaniu timera", "Hide timer while solving" to "Ukryj timer podczas układania", "Hide the time display during a solve" to "Ukrywa czas podczas układania",
        "Smart Cube Automation" to "Automatyzacja smart cube'a", "Auto-Start on First Turn" to "Start przy pierwszym ruchu", "Auto-Stop" to "Automatyczne zatrzymanie", "Language" to "Język", "Choose app language" to "Wybierz język aplikacji", "English" to "Angielski", "Polish" to "Polski", "German" to "Niemiecki", "Spanish" to "Hiszpański", "French" to "Francuski", "Russian" to "Rosyjski", "Ukrainian" to "Ukraiński",
        "Choose language" to "Wybierz język", "Theme" to "Motyw", "Color theme" to "Kolor motywu", "Font" to "Czcionka", "App font" to "Czcionka aplikacji", "System" to "Systemowy", "Light" to "Jasny", "Dark" to "Ciemny", "Dynamic" to "Dynamiczny", "Blue" to "Niebieski", "Green" to "Zielony", "Yellow" to "Żółty", "Red" to "Czerwony", "Custom" to "Własny",
        "Continue" to "Dalej", "Skip setup" to "Pomiń konfigurację", "Welcome to Cubyy" to "Witaj w Cubyy", "Set up the app your way. You can change these choices later in Settings." to "Dostosuj aplikację do siebie. Te opcje możesz później zmienić w ustawieniach.", "Choose a language" to "Wybierz język", "Choose a color theme" to "Wybierz motyw kolorystyczny", "Choose an app font" to "Wybierz czcionkę aplikacji", "Choose theme mode" to "Wybierz tryb motywu",
        "Activity" to "Aktywność", "Daily solves · last 12 months" to "Dzienne ułożenia · ostatnie 12 miesięcy", "Daily solves across all puzzles · last 12 months" to "Dzienne ułożenia ze wszystkich układanek · ostatnie 12 miesięcy", "By puzzle" to "Według układanki", "By session" to "Według sesji", "Time spent" to "Łączny czas", "Active days · 30d" to "Aktywne dni · 30 dni", "Best single" to "Najlepszy czas", "All saved solves, combined across every puzzle and session." to "Wszystkie zapisane ułożenia ze wszystkich układanek i sesji.", "Solve count and recorded time" to "Liczba ułożeń i łączny czas", "Sessions from all puzzles" to "Sesje ze wszystkich układanek", "Saved solves will appear here." to "Zapisane ułożenia pojawią się tutaj.", "Less" to "Mniej", "More" to "Więcej", "Solves" to "Ułożenia", "Time spent" to "Łączny czas",
        "Cancel" to "Anuluj", "Save" to "Zapisz", "Apply" to "Zastosuj", "Delete" to "Usuń", "Create" to "Utwórz", "Clear All" to "Wyczyść wszystko", "New Session" to "Nowa sesja", "Session Name" to "Nazwa sesji", "No solves in this session yet.\nStart solving on the Timer tab!" to "Ta sesja nie ma jeszcze ułożeń.\nZacznij na karcie Timer!", "Solve trend" to "Wykres czasów", "Complete at least two non-DNF solves to see a trend." to "Zapisz co najmniej dwa ułożenia bez DNF, aby zobaczyć wykres.", "Scramble" to "Scramble", "No scramble" to "Brak scrambla", "Share" to "Udostępnij"
    ),
    "de" to mapOf(
        "Timer" to "Timer", "Stats" to "Statistik", "Settings" to "Einstellungen", "Overall" to "Übersicht", "Session" to "Sitzung", "Solves" to "Lösungen", "Charts & Stats" to "Diagramme & Statistik", "General" to "Allgemein", "Behavior" to "Verhalten", "Appearance" to "Darstellung", "Data" to "Daten", "Project Information" to "Projektinformationen", "Choose a category to customize your timer." to "Wähle eine Kategorie, um deinen Timer anzupassen.", "All sections" to "Alle Bereiche",
        "Timer & Inspection" to "Timer & Inspektion", "WCA Inspection" to "WCA-Inspektion", "15-second countdown with haptic cues at 8s and 12s" to "15-Sekunden-Countdown mit Vibration bei 8 und 12 Sekunden", "Hold-to-Start Duration" to "Haltezeit zum Starten", "Time to hold before the timer becomes ready (0.15–0.75s)" to "Wie lange der Timer gehalten werden muss (0,15–0,75 s)", "Haptic Feedback" to "Haptisches Feedback", "Vibrate when ready, during inspection, and on solve stop" to "Vibration bei Bereitschaft, während der Inspektion und beim Stoppen", "Hide timer while solving" to "Timer während des Lösens ausblenden", "Hide the time display during a solve" to "Blendet die Zeit während des Lösens aus", "Smart Cube Automation" to "Smart-Cube-Automatisierung", "Auto-Start on First Turn" to "Start beim ersten Zug", "Auto-Stop" to "Automatisch stoppen",
        "Language" to "Sprache", "Choose app language" to "App-Sprache auswählen", "Choose language" to "Sprache auswählen", "Theme" to "Design", "Color theme" to "Farbschema", "Font" to "Schriftart", "App font" to "App-Schriftart", "System" to "System", "Light" to "Hell", "Dark" to "Dunkel", "Dynamic" to "Dynamisch", "Blue" to "Blau", "Green" to "Grün", "Yellow" to "Gelb", "Red" to "Rot", "Custom" to "Benutzerdefiniert", "Continue" to "Weiter", "Skip setup" to "Einrichtung überspringen", "Welcome to Cubyy" to "Willkommen bei Cubyy", "Choose a language" to "Sprache auswählen", "Choose a color theme" to "Farbschema auswählen", "Choose an app font" to "App-Schriftart auswählen", "Choose theme mode" to "Designmodus auswählen",
        "Activity" to "Aktivität", "Daily solves · last 12 months" to "Lösungen pro Tag · letzte 12 Monate", "Daily solves across all puzzles · last 12 months" to "Lösungen aller Puzzle pro Tag · letzte 12 Monate", "By puzzle" to "Nach Puzzle", "By session" to "Nach Sitzung", "Time spent" to "Gesamtzeit", "Active days · 30d" to "Aktive Tage · 30 T.", "Best single" to "Beste Einzelzeit", "All saved solves, combined across every puzzle and session." to "Alle gespeicherten Lösungen aus allen Puzzles und Sitzungen.", "Solve count and recorded time" to "Anzahl und Gesamtzeit der Lösungen", "Sessions from all puzzles" to "Sitzungen aller Puzzle", "Saved solves will appear here." to "Gespeicherte Lösungen erscheinen hier.", "Less" to "Weniger", "More" to "Mehr", "Cancel" to "Abbrechen", "Save" to "Speichern", "Apply" to "Übernehmen", "Delete" to "Löschen", "Create" to "Erstellen", "Clear All" to "Alles löschen", "New Session" to "Neue Sitzung", "Session Name" to "Sitzungsname", "Solve trend" to "Lösungsverlauf", "Complete at least two non-DNF solves to see a trend." to "Für den Verlauf sind mindestens zwei Lösungen ohne DNF nötig.", "Scramble" to "Mischung", "No scramble" to "Keine Mischung", "Share" to "Teilen"
    ),
    "es" to mapOf(
        "Timer" to "Temporizador", "Stats" to "Estadísticas", "Settings" to "Ajustes", "Overall" to "General", "Session" to "Sesión", "Solves" to "Resoluciones", "Charts & Stats" to "Gráficas y estadísticas", "General" to "General", "Behavior" to "Comportamiento", "Appearance" to "Apariencia", "Data" to "Datos", "Project Information" to "Información del proyecto", "Choose a category to customize your timer." to "Elige una categoría para personalizar el temporizador.", "All sections" to "Todas las secciones",
        "Timer & Inspection" to "Temporizador e inspección", "WCA Inspection" to "Inspección WCA", "15-second countdown with haptic cues at 8s and 12s" to "Cuenta atrás de 15 segundos con vibración a los 8 y 12 segundos", "Hold-to-Start Duration" to "Tiempo de pulsación para iniciar", "Time to hold before the timer becomes ready (0.15–0.75s)" to "Tiempo que hay que mantener pulsado (0,15–0,75 s)", "Haptic Feedback" to "Respuesta háptica", "Vibrate when ready, during inspection, and on solve stop" to "Vibrar al estar listo, durante la inspección y al detenerse", "Hide timer while solving" to "Ocultar el temporizador al resolver", "Hide the time display during a solve" to "Oculta el tiempo mientras resuelves", "Smart Cube Automation" to "Automatización del Smart Cube", "Auto-Start on First Turn" to "Inicio automático al primer giro", "Auto-Stop" to "Parada automática",
        "Language" to "Idioma", "Choose app language" to "Elegir idioma de la aplicación", "Choose language" to "Elegir idioma", "Theme" to "Tema", "Color theme" to "Tema de color", "Font" to "Fuente", "App font" to "Fuente de la aplicación", "System" to "Sistema", "Light" to "Claro", "Dark" to "Oscuro", "Dynamic" to "Dinámico", "Blue" to "Azul", "Green" to "Verde", "Yellow" to "Amarillo", "Red" to "Rojo", "Custom" to "Personalizado", "Continue" to "Continuar", "Skip setup" to "Omitir configuración", "Welcome to Cubyy" to "Te damos la bienvenida a Cubyy", "Choose a language" to "Elige un idioma", "Choose a color theme" to "Elige un tema de color", "Choose an app font" to "Elige una fuente", "Choose theme mode" to "Elige el modo del tema",
        "Activity" to "Actividad", "Daily solves · last 12 months" to "Resoluciones diarias · últimos 12 meses", "Daily solves across all puzzles · last 12 months" to "Resoluciones diarias de todos los puzzles · últimos 12 meses", "By puzzle" to "Por puzzle", "By session" to "Por sesión", "Time spent" to "Tiempo total", "Active days · 30d" to "Días activos · 30 d", "Best single" to "Mejor tiempo individual", "All saved solves, combined across every puzzle and session." to "Todas las resoluciones guardadas de todos los puzzles y sesiones.", "Solve count and recorded time" to "Número de resoluciones y tiempo registrado", "Sessions from all puzzles" to "Sesiones de todos los puzzles", "Saved solves will appear here." to "Las resoluciones guardadas aparecerán aquí.", "Less" to "Menos", "More" to "Más", "Cancel" to "Cancelar", "Save" to "Guardar", "Apply" to "Aplicar", "Delete" to "Eliminar", "Create" to "Crear", "Clear All" to "Borrar todo", "New Session" to "Nueva sesión", "Session Name" to "Nombre de la sesión", "Solve trend" to "Evolución de tiempos", "Complete at least two non-DNF solves to see a trend." to "Registra al menos dos resoluciones sin DNF para ver la evolución.", "Scramble" to "Mezcla", "No scramble" to "Sin mezcla", "Share" to "Compartir"
    ),
    "fr" to mapOf(
        "Timer" to "Chronomètre", "Stats" to "Statistiques", "Settings" to "Paramètres", "Overall" to "Vue générale", "Session" to "Session", "Solves" to "Résolutions", "Charts & Stats" to "Graphiques et statistiques", "General" to "Général", "Behavior" to "Comportement", "Appearance" to "Apparence", "Data" to "Données", "Project Information" to "Informations sur le projet", "Choose a category to customize your timer." to "Choisissez une catégorie pour personnaliser le chronomètre.", "All sections" to "Toutes les sections",
        "Timer & Inspection" to "Chronomètre et inspection", "WCA Inspection" to "Inspection WCA", "15-second countdown with haptic cues at 8s and 12s" to "Compte à rebours de 15 secondes avec vibrations à 8 et 12 secondes", "Hold-to-Start Duration" to "Durée d'appui pour démarrer", "Time to hold before the timer becomes ready (0.15–0.75s)" to "Durée d'appui avant le démarrage (0,15–0,75 s)", "Haptic Feedback" to "Retour haptique", "Vibrate when ready, during inspection, and on solve stop" to "Vibre au démarrage, pendant l'inspection et à l'arrêt", "Hide timer while solving" to "Masquer le temps pendant la résolution", "Hide the time display during a solve" to "Masque le temps pendant une résolution", "Smart Cube Automation" to "Automatisation du Smart Cube", "Auto-Start on First Turn" to "Démarrer au premier mouvement", "Auto-Stop" to "Arrêt automatique",
        "Language" to "Langue", "Choose app language" to "Choisir la langue de l'application", "Choose language" to "Choisir une langue", "Theme" to "Thème", "Color theme" to "Thème de couleur", "Font" to "Police", "App font" to "Police de l'application", "System" to "Système", "Light" to "Clair", "Dark" to "Sombre", "Dynamic" to "Dynamique", "Blue" to "Bleu", "Green" to "Vert", "Yellow" to "Jaune", "Red" to "Rouge", "Custom" to "Personnalisé", "Continue" to "Continuer", "Skip setup" to "Ignorer la configuration", "Welcome to Cubyy" to "Bienvenue dans Cubyy", "Choose a language" to "Choisissez une langue", "Choose a color theme" to "Choisissez un thème de couleur", "Choose an app font" to "Choisissez une police", "Choose theme mode" to "Choisissez le mode du thème",
        "Activity" to "Activité", "Daily solves · last 12 months" to "Résolutions par jour · 12 derniers mois", "Daily solves across all puzzles · last 12 months" to "Résolutions quotidiennes sur tous les puzzles · 12 derniers mois", "By puzzle" to "Par puzzle", "By session" to "Par session", "Time spent" to "Temps total", "Active days · 30d" to "Jours actifs · 30 j", "Best single" to "Meilleur temps", "All saved solves, combined across every puzzle and session." to "Toutes les résolutions enregistrées, tous puzzles et toutes sessions confondus.", "Solve count and recorded time" to "Nombre de résolutions et temps enregistré", "Sessions from all puzzles" to "Sessions de tous les puzzles", "Saved solves will appear here." to "Les résolutions enregistrées apparaîtront ici.", "Less" to "Moins", "More" to "Plus", "Cancel" to "Annuler", "Save" to "Enregistrer", "Apply" to "Appliquer", "Delete" to "Supprimer", "Create" to "Créer", "Clear All" to "Tout effacer", "New Session" to "Nouvelle session", "Session Name" to "Nom de la session", "Solve trend" to "Évolution des temps", "Complete at least two non-DNF solves to see a trend." to "Enregistrez au moins deux résolutions sans DNF pour voir l'évolution.", "Scramble" to "Mélange", "No scramble" to "Aucun mélange", "Share" to "Partager"
    ),
    "ru" to mapOf(
        "Timer" to "Таймер", "Stats" to "Статистика", "Settings" to "Настройки", "Overall" to "Общая", "Session" to "Сессия", "Solves" to "Сборки", "Charts & Stats" to "Графики и статистика", "General" to "Общие", "Behavior" to "Поведение", "Appearance" to "Внешний вид", "Data" to "Данные", "Project Information" to "О приложении", "Choose a category to customize your timer." to "Выберите раздел настроек таймера.", "All sections" to "Все разделы",
        "Timer & Inspection" to "Таймер и инспекция", "WCA Inspection" to "Инспекция WCA", "15-second countdown with haptic cues at 8s and 12s" to "Отсчёт 15 секунд с вибрацией на 8-й и 12-й секунде", "Hold-to-Start Duration" to "Удержание для запуска", "Time to hold before the timer becomes ready (0.15–0.75s)" to "Время удержания перед запуском (0,15–0,75 с)", "Haptic Feedback" to "Вибрация", "Vibrate when ready, during inspection, and on solve stop" to "Вибрация при готовности, во время инспекции и при остановке", "Hide timer while solving" to "Скрывать таймер во время сборки", "Hide the time display during a solve" to "Скрывать время во время сборки", "Smart Cube Automation" to "Автоматизация Smart Cube", "Auto-Start on First Turn" to "Запуск с первым поворотом", "Auto-Stop" to "Автостоп",
        "Language" to "Язык", "Choose app language" to "Выберите язык приложения", "Choose language" to "Выберите язык", "Theme" to "Тема", "Color theme" to "Цветовая тема", "Font" to "Шрифт", "App font" to "Шрифт приложения", "System" to "Системная", "Light" to "Светлая", "Dark" to "Тёмная", "Dynamic" to "Динамическая", "Blue" to "Синяя", "Green" to "Зелёная", "Yellow" to "Жёлтая", "Red" to "Красная", "Custom" to "Своя", "Continue" to "Продолжить", "Skip setup" to "Пропустить настройку", "Welcome to Cubyy" to "Добро пожаловать в Cubyy", "Choose a language" to "Выберите язык", "Choose a color theme" to "Выберите цветовую тему", "Choose an app font" to "Выберите шрифт приложения", "Choose theme mode" to "Выберите режим темы",
        "Activity" to "Активность", "Daily solves · last 12 months" to "Сборки по дням · за 12 месяцев", "Daily solves across all puzzles · last 12 months" to "Сборки по всем головоломкам · за 12 месяцев", "By puzzle" to "По головоломкам", "By session" to "По сессиям", "Time spent" to "Общее время", "Active days · 30d" to "Активные дни · 30 дн.", "Best single" to "Лучшее время", "All saved solves, combined across every puzzle and session." to "Все сохранённые сборки по всем головоломкам и сессиям.", "Solve count and recorded time" to "Количество сборок и затраченное время", "Sessions from all puzzles" to "Сессии всех головоломок", "Saved solves will appear here." to "Сохранённые сборки появятся здесь.", "Less" to "Меньше", "More" to "Больше", "Cancel" to "Отмена", "Save" to "Сохранить", "Apply" to "Применить", "Delete" to "Удалить", "Create" to "Создать", "Clear All" to "Очистить всё", "New Session" to "Новая сессия", "Session Name" to "Название сессии", "Solve trend" to "Динамика времени", "Complete at least two non-DNF solves to see a trend." to "Для графика нужно минимум две сборки без DNF.", "Scramble" to "Скрамбл", "No scramble" to "Нет скрамбла", "Share" to "Поделиться"
    ),
    "uk" to mapOf(
        "Timer" to "Таймер", "Stats" to "Статистика", "Settings" to "Налаштування", "Overall" to "Загальна", "Session" to "Сесія", "Solves" to "Складання", "Charts & Stats" to "Графіки та статистика", "General" to "Загальні", "Behavior" to "Поведінка", "Appearance" to "Вигляд", "Data" to "Дані", "Project Information" to "Про проєкт", "Choose a category to customize your timer." to "Виберіть розділ, щоб налаштувати таймер.", "All sections" to "Усі розділи",
        "Timer & Inspection" to "Таймер та інспекція", "WCA Inspection" to "Інспекція WCA", "15-second countdown with haptic cues at 8s and 12s" to "Відлік 15 секунд із вібрацією на 8-й і 12-й секунді", "Hold-to-Start Duration" to "Утримання для запуску", "Time to hold before the timer becomes ready (0.15–0.75s)" to "Час утримання перед запуском (0,15–0,75 с)", "Haptic Feedback" to "Вібровідгук", "Vibrate when ready, during inspection, and on solve stop" to "Вібрація під час готовності, інспекції та зупинки", "Hide timer while solving" to "Приховати таймер під час складання", "Hide the time display during a solve" to "Приховувати час під час складання", "Smart Cube Automation" to "Автоматизація Smart Cube", "Auto-Start on First Turn" to "Запуск із першим обертом", "Auto-Stop" to "Автоматична зупинка",
        "Language" to "Мова", "Choose app language" to "Виберіть мову застосунку", "Choose language" to "Виберіть мову", "Theme" to "Тема", "Color theme" to "Кольорова тема", "Font" to "Шрифт", "App font" to "Шрифт застосунку", "System" to "Системна", "Light" to "Світла", "Dark" to "Темна", "Dynamic" to "Динамічна", "Blue" to "Синя", "Green" to "Зелена", "Yellow" to "Жовта", "Red" to "Червона", "Custom" to "Власна", "Continue" to "Продовжити", "Skip setup" to "Пропустити налаштування", "Welcome to Cubyy" to "Вітаємо в Cubyy", "Choose a language" to "Виберіть мову", "Choose a color theme" to "Виберіть кольорову тему", "Choose an app font" to "Виберіть шрифт застосунку", "Choose theme mode" to "Виберіть режим теми",
        "Activity" to "Активність", "Daily solves · last 12 months" to "Складання за днями · за 12 місяців", "Daily solves across all puzzles · last 12 months" to "Складання з усіх головоломок · за 12 місяців", "By puzzle" to "За головоломками", "By session" to "За сесіями", "Time spent" to "Загальний час", "Active days · 30d" to "Активні дні · 30 дн.", "Best single" to "Найкращий час", "All saved solves, combined across every puzzle and session." to "Усі збережені складання з усіх головоломок і сесій.", "Solve count and recorded time" to "Кількість складань і витрачений час", "Sessions from all puzzles" to "Сесії всіх головоломок", "Saved solves will appear here." to "Збережені складання з'являться тут.", "Less" to "Менше", "More" to "Більше", "Cancel" to "Скасувати", "Save" to "Зберегти", "Apply" to "Застосувати", "Delete" to "Видалити", "Create" to "Створити", "Clear All" to "Очистити все", "New Session" to "Нова сесія", "Session Name" to "Назва сесії", "Solve trend" to "Динаміка часу", "Complete at least two non-DNF solves to see a trend." to "Для графіка потрібно щонайменше два складання без DNF.", "Scramble" to "Скрамбл", "No scramble" to "Немає скрамблу", "Share" to "Поділитися"
    )
)

private val extraTranslations = mapOf(
    "Remove wallpapers" to listOf("Usuń tapety", "Hintergrundbilder entfernen", "Eliminar fondos", "Supprimer les fonds", "Удалить обои", "Видалити шпалери"),
    "Save scramble image" to listOf("Zapisz obraz scrambla", "Scramble-Bild speichern", "Guardar imagen de la mezcla", "Enregistrer l’image du mélange", "Сохранить изображение скрамбла", "Зберегти зображення скрамблу"),
    "Scramble image saved" to listOf("Zapisano obraz scrambla", "Scramble-Bild gespeichert", "Imagen de la mezcla guardada", "Image du mélange enregistrée", "Изображение скрамбла сохранено", "Зображення скрамблу збережено"),
    "Could not save scramble image" to listOf("Nie udało się zapisać obrazu scrambla", "Scramble-Bild konnte nicht gespeichert werden", "No se pudo guardar la imagen de la mezcla", "Impossible d’enregistrer l’image du mélange", "Не удалось сохранить изображение скрамбла", "Не вдалося зберегти зображення скрамблу"),
    "GAN timer graphic size" to listOf("Rozmiar grafiki timera GAN", "Größe der GAN-Timer-Grafik", "Tamaño del gráfico del temporizador GAN", "Taille du graphique du minuteur GAN", "Размер изображения таймера GAN", "Розмір зображення таймера GAN"),
    "Device support" to listOf("Obsługiwane urządzenia", "Geräteunterstützung", "Compatibilidad de dispositivos", "Prise en charge des appareils", "Поддержка устройств", "Підтримка пристроїв"),
    "Fully supported" to listOf("Pełne wsparcie", "Vollständig unterstützt", "Compatibilidad completa", "Prise en charge complète", "Полная поддержка", "Повна підтримка"),
    "Partially supported" to listOf("Częściowe wsparcie", "Teilweise unterstützt", "Compatibilidad parcial", "Prise en charge partielle", "Частичная поддержка", "Часткова підтримка"),
    "Not supported" to listOf("Brak wsparcia", "Nicht unterstützt", "Sin compatibilidad", "Non pris en charge", "Не поддерживается", "Не підтримується"),
    "Not tested" to listOf("Nie testowano", "Nicht getestet", "Sin probar", "Non testé", "Не проверено", "Не перевірено"),
    "All features are working." to listOf("Wszystkie funkcje działają.", "Alle Funktionen funktionieren.", "Todas las funciones funcionan.", "Toutes les fonctions fonctionnent.", "Все функции работают.", "Усі функції працюють."),
    "Some features may be unavailable." to listOf("Niektóre funkcje mogą być niedostępne.", "Einige Funktionen sind möglicherweise nicht verfügbar.", "Algunas funciones pueden no estar disponibles.", "Certaines fonctions peuvent être indisponibles.", "Некоторые функции могут быть недоступны.", "Деякі функції можуть бути недоступні."),
    "This device is currently not working." to listOf("To urządzenie obecnie nie działa.", "Dieses Gerät funktioniert derzeit nicht.", "Este dispositivo no funciona actualmente.", "Cet appareil ne fonctionne pas actuellement.", "Это устройство сейчас не работает.", "Цей пристрій зараз не працює."),
    "Support for this device has not been verified." to listOf("Obsługa tego urządzenia nie została zweryfikowana.", "Die Unterstützung dieses Geräts wurde noch nicht geprüft.", "No se ha verificado la compatibilidad de este dispositivo.", "La prise en charge de cet appareil n’a pas été vérifiée.", "Поддержка этого устройства не проверена.", "Підтримку цього пристрою не перевірено."),
    "Session statistics" to listOf("Statystyki sesji", "Sitzungsstatistik", "Estadísticas de sesión", "Statistiques de session", "Статистика сессии", "Статистика сесії"),
    "Session averages" to listOf("Średnie sesji", "Sitzungsdurchschnitte", "Medias de sesión", "Moyennes de session", "Средние сессии", "Середні сесії"),
    "Current and best averages" to listOf("Bieżące i najlepsze średnie", "Aktuelle und beste Durchschnitte", "Medias actuales y mejores", "Moyennes actuelles et meilleures", "Текущие и лучшие средние", "Поточні й найкращі середні"),
    "More statistics" to listOf("Więcej statystyk", "Weitere Statistiken", "Más estadísticas", "Autres statistiques", "Другие показатели", "Інші показники"),
    "Long averages and turning speed" to listOf("Długie średnie i tempo ruchów", "Lange Durchschnitte und Drehgeschwindigkeit", "Medias largas y velocidad de giros", "Moyennes longues et vitesse des mouvements", "Длинные средние и скорость ходов", "Довгі середні та швидкість ходів"),
    "Cubyy is a speedcubing timer with session statistics, WCA scrambles and smart cube integration. Customize your timer and keep your progress in one place." to listOf("Cubyy to timer do speedcubingu ze statystykami sesji, scramble’ami WCA i obsługą smart cube’ów. Dostosuj timer i śledź swoje postępy w jednym miejscu.", "Cubyy ist ein Speedcubing-Timer mit Sitzungsstatistiken, WCA-Mischungen und Smart-Cube-Integration. Passe deinen Timer an und verfolge deinen Fortschritt an einem Ort.", "Cubyy es un temporizador de speedcubing con estadísticas de sesión, mezclas WCA e integración de cubos inteligentes. Personaliza el temporizador y sigue tu progreso en un solo lugar.", "Cubyy est un chronomètre de speedcubing avec statistiques de session, mélanges WCA et intégration des smart cubes. Personnalisez votre chronomètre et suivez vos progrès au même endroit.", "Cubyy — таймер для спидкубинга со статистикой сессий, скрамблами WCA и поддержкой умных кубиков. Настройте таймер и отслеживайте прогресс в одном месте.", "Cubyy — таймер для спідкубінгу зі статистикою сесій, скрамблами WCA та підтримкою розумних кубиків. Налаштуйте таймер і відстежуйте прогрес в одному місці."),
    "Show scramble preview" to listOf("Pokaż podgląd scrambla", "Mischvorschau anzeigen", "Mostrar vista previa", "Afficher l’aperçu", "Показывать предпросмотр", "Показувати перегляд"),
    "Display the puzzle diagram beside timer widgets" to listOf("Wyświetlaj schemat kostki obok widgetów timera", "Zeige das Puzzle-Diagramm neben den Timer-Widgets", "Muestra el diagrama junto a los widgets", "Affichez le schéma près des widgets", "Показывать схему рядом с виджетами", "Показувати схему поруч із віджетами"),
    "Choose media" to listOf("Wybierz multimedia", "Medien auswählen", "Elegir archivo multimedia", "Choisir un média", "Выбрать медиа", "Вибрати медіа"),
    "Change media" to listOf("Zmień multimedia", "Medien ändern", "Cambiar archivo multimedia", "Changer le média", "Изменить медиа", "Змінити медіа"),
    "Choose an image, GIF or video for both orientations or set each separately." to listOf("Wybierz obraz, GIF lub film dla obu orientacji albo ustaw je osobno.", "Wähle ein Bild, GIF oder Video für beide Ausrichtungen oder einzeln.", "Elige una imagen, GIF o vídeo para ambas orientaciones o por separado.", "Choisissez une image, un GIF ou une vidéo pour les deux orientations ou séparément.", "Выберите изображение, GIF или видео для обеих ориентаций или по отдельности.", "Виберіть зображення, GIF чи відео для обох орієнтацій або окремо."),
    "Data management" to listOf("Zarządzanie danymi", "Datenverwaltung", "Gestión de datos", "Gestion des données", "Управление данными", "Керування даними"),
    "Restore all app preferences to their defaults. Your solves and sessions are kept." to listOf("Przywróć domyślne ustawienia aplikacji. Ułożenia i sesje zostaną zachowane.", "Setze alle App-Einstellungen zurück. Lösungen und Sitzungen bleiben erhalten.", "Restaura los ajustes predeterminados. Se conservan las resoluciones y sesiones.", "Rétablissez les réglages par défaut. Les résolutions et sessions sont conservées.", "Верните настройки по умолчанию. Сборки и сессии сохранятся.", "Відновіть типові налаштування. Складання й сесії залишаться."),
    "Reset settings" to listOf("Resetuj ustawienia", "Einstellungen zurücksetzen", "Restablecer ajustes", "Réinitialiser les réglages", "Сбросить настройки", "Скинути налаштування"),
    "Delete all solves, sessions, preferences, wallpapers and the saved device from Cubyy." to listOf("Usuń z Cubyy wszystkie ułożenia, sesje, ustawienia, tapety i zapisane urządzenie.", "Lösche alle Lösungen, Sitzungen, Einstellungen, Hintergründe und das gespeicherte Gerät aus Cubyy.", "Elimina de Cubyy todas las resoluciones, sesiones, preferencias, fondos y el dispositivo guardado.", "Supprimez de Cubyy les résolutions, sessions, réglages, fonds et l’appareil enregistré.", "Удалите из Cubyy все сборки, сессии, настройки, обои и сохранённое устройство.", "Видаліть із Cubyy усі складання, сесії, налаштування, шпалери та збережений пристрій."),
    "Delete all data" to listOf("Usuń wszystkie dane", "Alle Daten löschen", "Eliminar todos los datos", "Supprimer toutes les données", "Удалить все данные", "Видалити всі дані"),
    "Stop the timer before changing app data." to listOf("Zatrzymaj timer przed zmianą danych aplikacji.", "Stoppe den Timer, bevor du App-Daten änderst.", "Detén el temporizador antes de cambiar los datos.", "Arrêtez le chronomètre avant de modifier les données.", "Остановите таймер перед изменением данных.", "Зупиніть таймер перед зміною даних."),
    "Delete all data?" to listOf("Usunąć wszystkie dane?", "Alle Daten löschen?", "¿Eliminar todos los datos?", "Supprimer toutes les données ?", "Удалить все данные?", "Видалити всі дані?"),
    "Reset settings?" to listOf("Resetować ustawienia?", "Einstellungen zurücksetzen?", "¿Restablecer ajustes?", "Réinitialiser les réglages ?", "Сбросить настройки?", "Скинути налаштування?"),
    "This permanently deletes all solves, sessions, settings, wallpapers and the saved device from Cubyy. Exported backups and original wallpaper files are kept." to listOf("To trwale usunie z Cubyy wszystkie ułożenia, sesje, ustawienia, tapety i zapisane urządzenie. Wyeksportowane kopie i oryginalne pliki tapet pozostaną.", "Dies löscht alle Lösungen, Sitzungen, Einstellungen, Hintergründe und das gespeicherte Gerät dauerhaft aus Cubyy. Exportierte Sicherungen und Originalbilder bleiben erhalten.", "Se eliminarán permanentemente de Cubyy las resoluciones, sesiones, ajustes, fondos y el dispositivo guardado. Las copias exportadas y los fondos originales se conservan.", "Les résolutions, sessions, réglages, fonds et l’appareil enregistré seront définitivement supprimés de Cubyy. Les sauvegardes exportées et les images originales sont conservées.", "Все сборки, сессии, настройки, обои и сохранённое устройство будут удалены из Cubyy навсегда. Экспортированные копии и исходные изображения останутся.", "Усі складання, сесії, налаштування, шпалери та збережений пристрій буде назавжди видалено з Cubyy. Експортовані копії й оригінальні зображення залишаться."),
    "All app preferences will return to their defaults. Your solves and sessions will be kept." to listOf("Wszystkie ustawienia wrócą do wartości domyślnych. Ułożenia i sesje zostaną zachowane.", "Alle App-Einstellungen werden zurückgesetzt. Lösungen und Sitzungen bleiben erhalten.", "Los ajustes volverán a sus valores predeterminados. Se conservan las resoluciones y sesiones.", "Tous les réglages seront réinitialisés. Les résolutions et sessions seront conservées.", "Все настройки вернутся к значениям по умолчанию. Сборки и сессии сохранятся.", "Усі налаштування стануть типовими. Складання й сесії залишаться."),
    "Settings reset. Solves and sessions were kept." to listOf("Przywrócono ustawienia domyślne. Ułożenia i sesje zachowano.", "Einstellungen zurückgesetzt. Lösungen und Sitzungen bleiben erhalten.", "Ajustes restablecidos. Se conservaron las resoluciones y sesiones.", "Réglages réinitialisés. Les résolutions et sessions ont été conservées.", "Настройки сброшены. Сборки и сессии сохранены.", "Налаштування скинуто. Складання й сесії збережено."),
    "Could not complete the data action." to listOf("Nie udało się ukończyć operacji na danych.", "Die Datenaktion konnte nicht abgeschlossen werden.", "No se pudo completar la operación.", "Impossible de terminer l’opération.", "Не удалось завершить операцию.", "Не вдалося завершити операцію."),
    "Interface scale" to listOf("Skalowanie interfejsu", "Oberflächenskalierung", "Escala de interfaz", "Échelle de l’interface", "Масштаб интерфейса", "Масштаб інтерфейсу"),
    "Applied when you release the slider." to listOf("Zmiana nastąpi po puszczeniu suwaka.", "Die Änderung wird beim Loslassen übernommen.", "Se aplica al soltar el control.", "Appliqué au relâchement du curseur.", "Применяется после отпускания ползунка.", "Застосовується після відпускання повзунка."),
    "Scramble preview position" to listOf("Położenie podglądu scrambla", "Position der Mischvorschau", "Posición de la vista previa", "Position de l’aperçu du mélange", "Положение предпросмотра скрамбла", "Розташування перегляду скрамблу"),
    "Scramble preview size" to listOf("Rozmiar podglądu scrambla", "Größe der Mischvorschau", "Tamaño de la vista previa", "Taille de l’aperçu du mélange", "Размер предпросмотра скрамбла", "Розмір перегляду скрамблу"),
    "Left" to listOf("Lewo", "Links", "Izquierda", "Gauche", "Слева", "Ліворуч"),
    "Center" to listOf("Środek", "Mitte", "Centro", "Centre", "По центру", "По центру"),
    "Right" to listOf("Prawo", "Rechts", "Derecha", "Droite", "Справа", "Праворуч"),
    "Configure from scratch" to listOf("Skonfiguruj od zera", "Neu einrichten", "Configurar desde cero", "Configurer depuis le début", "Настроить с нуля", "Налаштувати з нуля"),
    "Move up" to listOf("Przesuń w górę", "Nach oben", "Mover arriba", "Monter", "Переместить вверх", "Перемістити вгору"),
    "Move down" to listOf("Przesuń w dół", "Nach unten", "Mover abajo", "Descendre", "Переместить вниз", "Перемістити вниз"),
    "Timer widgets" to listOf("Widżety timera", "Timer-Widgets", "Widgets del temporizador", "Widgets du chronomètre", "Виджеты таймера", "Віджети таймера"),
    "Customize the four statistics on the timer" to listOf("Dostosuj cztery statystyki timera", "Passe die vier Timer-Statistiken an", "Personaliza las cuatro estadísticas del temporizador", "Personnalisez les quatre statistiques du chronomètre", "Настройте четыре показателя таймера", "Налаштуйте чотири показники таймера"),
    "Choose four statistics to display on the timer." to listOf("Wybierz cztery statystyki wyświetlane na timerze.", "Wähle vier Statistiken für den Timer.", "Elige cuatro estadísticas para el temporizador.", "Choisissez quatre statistiques à afficher sur le chronomètre.", "Выберите четыре показателя для таймера.", "Виберіть чотири показники для таймера."),
    "Preview" to listOf("Podgląd", "Vorschau", "Vista previa", "Aperçu", "Предпросмотр", "Попередній перегляд"),
    "Choose a statistic" to listOf("Wybierz statystykę", "Statistik auswählen", "Elegir estadística", "Choisir une statistique", "Выбрать показатель", "Вибрати показник"),
    "Already in use" to listOf("Już używany", "Bereits verwendet", "Ya está en uso", "Déjà utilisé", "Уже используется", "Уже використовується"),
    "Restore defaults" to listOf("Przywróć domyślne", "Standard wiederherstellen", "Restaurar valores predeterminados", "Rétablir les valeurs par défaut", "Восстановить по умолчанию", "Відновити типові значення"),
    "Best" to listOf("Najlepszy", "Beste", "Mejor", "Meilleur", "Лучший", "Найкращий"),
    "Best today" to listOf("Najlepszy dziś", "Heute bester", "Mejor de hoy", "Meilleur du jour", "Лучший сегодня", "Найкращий сьогодні"),
    "Mean" to listOf("Średnia", "Mittelwert", "Media", "Moyenne", "Среднее", "Середнє"),
    "Worst" to listOf("Najgorszy", "Schlechteste", "Peor", "Pire", "Худший", "Найгірший"),
    "Last" to listOf("Ostatni", "Letzte", "Último", "Dernier", "Последний", "Останній"),
    "Average of the last 5 solves" to listOf("Średnia z ostatnich 5 ułożeń", "Durchschnitt der letzten 5 Lösungen", "Media de las últimas 5 resoluciones", "Moyenne des 5 dernières résolutions", "Среднее последних 5 сборок", "Середнє останніх 5 складань"),
    "Average of the last 12 solves" to listOf("Średnia z ostatnich 12 ułożeń", "Durchschnitt der letzten 12 Lösungen", "Media de las últimas 12 resoluciones", "Moyenne des 12 dernières résolutions", "Среднее последних 12 сборок", "Середнє останніх 12 складань"),
    "Average of the last 50 solves" to listOf("Średnia z ostatnich 50 ułożeń", "Durchschnitt der letzten 50 Lösungen", "Media de las últimas 50 resoluciones", "Moyenne des 50 dernières résolutions", "Среднее последних 50 сборок", "Середнє останніх 50 складань"),
    "Average of the last 100 solves" to listOf("Średnia z ostatnich 100 ułożeń", "Durchschnitt der letzten 100 Lösungen", "Media de las últimas 100 resoluciones", "Moyenne des 100 dernières résolutions", "Среднее последних 100 сборок", "Середнє останніх 100 складань"),
    "Average of the last 1000 solves" to listOf("Średnia z ostatnich 1000 ułożeń", "Durchschnitt der letzten 1000 Lösungen", "Media de las últimas 1000 resoluciones", "Moyenne des 1000 dernières résolutions", "Среднее последних 1000 сборок", "Середнє останніх 1000 складань"),
    "Best single in the current session" to listOf("Najlepszy czas w bieżącej sesji", "Beste Einzelzeit der aktuellen Sitzung", "Mejor tiempo de la sesión actual", "Meilleur temps de la session actuelle", "Лучшее время текущей сессии", "Найкращий час поточної сесії"),
    "Number of solves in the current session" to listOf("Liczba ułożeń w bieżącej sesji", "Anzahl der Lösungen der aktuellen Sitzung", "Número de resoluciones de la sesión actual", "Nombre de résolutions de la session actuelle", "Число сборок текущей сессии", "Кількість складань поточної сесії"),
    "Mean of all valid solves in the current session" to listOf("Średnia wszystkich poprawnych ułożeń w sesji", "Mittelwert aller gültigen Lösungen der Sitzung", "Media de todas las resoluciones válidas de la sesión", "Moyenne de toutes les résolutions valides de la session", "Среднее всех действительных сборок сессии", "Середнє всіх дійсних складань сесії"),
    "Best single today in the current session" to listOf("Najlepszy dzisiejszy czas w bieżącej sesji", "Beste Einzelzeit heute in der Sitzung", "Mejor tiempo de hoy en la sesión actual", "Meilleur temps du jour dans la session", "Лучшее время сегодня в текущей сессии", "Найкращий час сьогодні в поточній сесії"),
    "Worst valid single in the current session" to listOf("Najgorszy poprawny czas w bieżącej sesji", "Schlechteste gültige Einzelzeit der Sitzung", "Peor tiempo válido de la sesión actual", "Pire temps valide de la session", "Худшее действительное время сессии", "Найгірший дійсний час сесії"),
    "Most recent solve in the current session" to listOf("Ostatnie ułożenie w bieżącej sesji", "Letzte Lösung der aktuellen Sitzung", "Última resolución de la sesión actual", "Dernière résolution de la session", "Последняя сборка текущей сессии", "Останнє складання поточної сесії"),
    "Restore or start fresh" to listOf("Przywróć lub zacznij od nowa", "Wiederherstellen oder neu starten", "Restaurar o empezar de cero", "Restaurer ou recommencer", "Восстановить или начать заново", "Відновити або почати заново"),
    "Restore a full Cubyy backup or configure the app from scratch." to listOf("Przywróć pełną kopię Cubyy lub skonfiguruj aplikację od zera.", "Stelle eine vollständige Cubyy-Sicherung wieder her oder richte die App neu ein.", "Restaura una copia completa de Cubyy o configura la aplicación desde cero.", "Restaurez une sauvegarde complète de Cubyy ou configurez l'application.", "Восстановите полную копию Cubyy или настройте приложение с нуля.", "Відновіть повну копію Cubyy або налаштуйте застосунок з нуля."),
    "Load backup" to listOf("Wczytaj kopię", "Sicherung laden", "Cargar copia", "Charger une sauvegarde", "Загрузить копию", "Завантажити копію"),
    "Continue to configure from scratch." to listOf("Przejdź dalej, aby skonfigurować od zera.", "Weiter für die Neueinrichtung.", "Continúa para configurar desde cero.", "Continuez pour configurer depuis le début.", "Продолжите для настройки с нуля.", "Продовжте для налаштування з нуля."),
    "Next" to listOf("Dalej", "Weiter", "Siguiente", "Suivant", "Далее", "Далі"),
    "Back" to listOf("Wstecz", "Zurück", "Atrás", "Retour", "Назад", "Назад"),
    "Finish setup" to listOf("Zakończ konfigurację", "Einrichtung abschließen", "Finalizar configuración", "Terminer la configuration", "Завершить настройку", "Завершити налаштування"),
    "Backup could not be restored" to listOf("Nie udało się przywrócić kopii", "Sicherung konnte nicht wiederhergestellt werden", "No se pudo restaurar la copia", "Impossible de restaurer la sauvegarde", "Не удалось восстановить копию", "Не вдалося відновити копію"),
    "Check that the file is a valid Cubyy full backup and try again." to listOf("Sprawdź, czy plik jest pełną kopią Cubyy, i spróbuj ponownie.", "Prüfe, ob die Datei eine gültige vollständige Cubyy-Sicherung ist.", "Comprueba que el archivo sea una copia completa válida de Cubyy.", "Vérifiez que le fichier est une sauvegarde complète valide de Cubyy.", "Проверьте, что файл является полной копией Cubyy.", "Перевірте, чи файл є повною копією Cubyy."),
    "Navigation" to listOf("Nawigacja", "Navigation", "Navegación", "Navigation", "Навигация", "Навігація"),
    "Swipe to change tabs" to listOf("Przesuwanie między kartami", "Wischen zum Tabwechsel", "Deslizar para cambiar de pestaña", "Balayer pour changer d'onglet", "Смахивание для смены вкладок", "Гортання для зміни вкладок"),
    "Swipe along the navigation bar to switch tabs" to listOf("Przesuwaj palcem po pasku nawigacji, aby zmieniać karty", "Wische entlang der Navigationsleiste, um den Tab zu wechseln", "Desliza por la barra de navegación para cambiar de pestaña", "Balayez la barre de navigation pour changer d'onglet", "Смахивайте по панели навигации для смены вкладок", "Гортайте панель навігації для зміни вкладок"),
    "Smart cube automation and navigation gestures" to listOf("Automatyzacja smart cube'a i gesty nawigacji", "Smart-Cube-Automatisierung und Navigationsgesten", "Automatización del Smart Cube y gestos de navegación", "Automatisation du Smart Cube et gestes de navigation", "Автоматизация Smart Cube и жесты навигации", "Автоматизація Smart Cube та жести навігації"),
    "Timer, inspection, and touch controls" to listOf("Timer, inspekcja i sterowanie dotykowe", "Timer, Inspektion und Touch-Steuerung", "Temporizador, inspección y controles táctiles", "Chronomètre, inspection et commandes tactiles", "Таймер, инспекция и сенсорное управление", "Таймер, інспекція та сенсорне керування"),
    "Automatic smart cube timer actions" to listOf("Automatyczne działania timera smart cube'a", "Automatische Timer-Aktionen für den Smart Cube", "Acciones automáticas del temporizador del Smart Cube", "Actions automatiques du chronomètre Smart Cube", "Автоматические действия таймера Smart Cube", "Автоматичні дії таймера Smart Cube"),
    "Cube style, colors, text, and wallpaper" to listOf("Wygląd kostki, kolory, tekst i tapeta", "Würfelstil, Farben, Text und Hintergrundbild", "Estilo del cubo, colores, texto y fondo", "Style du cube, couleurs, texte et fond d'écran", "Вид кубика, цвета, текст и обои", "Вигляд кубика, кольори, текст і шпалери"),
    "Import and export solve sessions" to listOf("Import i eksport sesji ułożeń", "Lösungen und Sitzungen importieren und exportieren", "Importar y exportar sesiones de resoluciones", "Importer et exporter des sessions de résolution", "Импорт и экспорт сессий сборок", "Імпорт та експорт сесій складань"),
    "About Cubyy and supported hardware" to listOf("O Cubyy i obsługiwanym sprzęcie", "Über Cubyy und unterstützte Geräte", "Acerca de Cubyy y el hardware compatible", "À propos de Cubyy et du matériel pris en charge", "О Cubyy и поддерживаемых устройствах", "Про Cubyy та підтримувані пристрої"),
    "Starts on the first solve turn after the scramble is complete" to listOf("Uruchamia timer przy pierwszym ruchu po zakończeniu scrambla", "Startet beim ersten Zug nach dem Scramble", "Inicia con el primer giro después de completar la mezcla", "Démarre au premier mouvement après le mélange", "Запускается при первом повороте после скрамбла", "Запускається з першим обертом після скрамблу"),
    "Auto-Stop on Solved" to listOf("Automatyczne zatrzymanie po ułożeniu", "Automatisch stoppen, sobald der Würfel gelöst ist", "Parada automática al resolver", "Arrêt automatique une fois le cube résolu", "Автостоп после сборки", "Автоматична зупинка після складання"),
    "Instantly stops the timer the exact moment the cube is solved" to listOf("Natychmiast zatrzymuje timer po ułożeniu kostki", "Stoppt den Timer sofort, sobald der Würfel gelöst ist", "Detiene el temporizador en cuanto se resuelve el cubo", "Arrête le chronomètre dès que le cube est résolu", "Мгновенно останавливает таймер после сборки", "Миттєво зупиняє таймер після складання"),
    "Backup all" to listOf("Utwórz pełną kopię", "Alles sichern", "Copia completa", "Tout sauvegarder", "Создать полную копию", "Створити повну копію"),
    "Restore" to listOf("Przywróć", "Wiederherstellen", "Restaurar", "Restaurer", "Восстановить", "Відновити"),
    "Export" to listOf("Eksportuj", "Exportieren", "Exportar", "Exporter", "Экспорт", "Експорт"),
    "Import" to listOf("Importuj", "Importieren", "Importar", "Importer", "Импорт", "Імпорт"),
    "Classic" to listOf("Klasyczny", "Klassisch", "Clásico", "Classique", "Классический", "Класичний"),
    "Black body with colored stickers" to listOf("Czarny korpus i kolorowe naklejki", "Schwarzer Korpus mit farbigen Aufklebern", "Cuerpo negro con pegatinas de colores", "Corps noir avec autocollants colorés", "Чёрный корпус с цветными наклейками", "Чорний корпус із кольоровими наліпками"),
    "Stickerless" to listOf("Bez naklejek", "Stickerlos", "Sin pegatinas", "Sans autocollants", "Без наклеек", "Без наліпок"),
    "Rounded colored cubies" to listOf("Zaokrąglone kolorowe elementy", "Abgerundete farbige Elemente", "Piezas redondeadas de colores", "Pièces arrondies colorées", "Округлые цветные элементы", "Заокруглені кольорові елементи"),
    "3D cube size" to listOf("Rozmiar kostki 3D", "3D-Würfelgröße", "Tamaño del cubo 3D", "Taille du cube 3D", "Размер 3D-кубика", "Розмір 3D-кубика"),
    "Scramble text size" to listOf("Rozmiar tekstu scrambla", "Scramble-Schriftgröße", "Tamaño del texto de mezcla", "Taille du texte de mélange", "Размер текста скрамбла", "Розмір тексту скрамблу"),
    "Solve time text size" to listOf("Rozmiar czasu ułożenia", "Schriftgröße der Lösungszeit", "Tamaño del texto del tiempo", "Taille du texte du temps", "Размер текста времени сборки", "Розмір тексту часу складання"),
    "Timer font" to listOf("Czcionka timera", "Timer-Schriftart", "Fuente del temporizador", "Police du chronomètre", "Шрифт таймера", "Шрифт таймера"),
    "Set app wallpaper" to listOf("Ustaw tapetę aplikacji", "App-Hintergrundbild festlegen", "Establecer fondo de la aplicación", "Définir le fond de l'application", "Установить обои приложения", "Установити шпалери застосунку"),
    "No wallpaper selected" to listOf("Nie wybrano tapety", "Kein Hintergrundbild ausgewählt", "No se ha elegido ningún fondo", "Aucun fond d'écran sélectionné", "Обои не выбраны", "Шпалери не вибрано"),
    "Fit whole image" to listOf("Dopasuj cały obraz", "Ganzes Bild einpassen", "Ajustar imagen completa", "Ajuster toute l'image", "Вписать всё изображение", "Вписати все зображення"),
    "Fill screen" to listOf("Wypełnij ekran", "Bildschirm ausfüllen", "Rellenar pantalla", "Remplir l'écran", "Заполнить экран", "Заповнити екран"),
    "Reset to theme default" to listOf("Przywróć ustawienia motywu", "Auf Designstandard zurücksetzen", "Restablecer valores del tema", "Rétablir les valeurs du thème", "Сбросить настройки темы", "Скинути параметри теми"),
    "Rotate 90°" to listOf("Obróć o 90°", "Um 90° drehen", "Girar 90°", "Pivoter de 90°", "Повернуть на 90°", "Повернути на 90°"),
    "Choose custom color" to listOf("Wybierz własny kolor", "Benutzerdefinierte Farbe wählen", "Elegir color personalizado", "Choisir une couleur personnalisée", "Выбрать свой цвет", "Вибрати власний колір"),
    "Apply color" to listOf("Zastosuj kolor", "Farbe anwenden", "Aplicar color", "Appliquer la couleur", "Применить цвет", "Застосувати колір"),
    "View project on GitHub" to listOf("Zobacz projekt na GitHubie", "Projekt auf GitHub ansehen", "Ver el proyecto en GitHub", "Voir le projet sur GitHub", "Открыть проект на GitHub", "Переглянути проєкт на GitHub"),
    "Choose sessions to export" to listOf("Wybierz sesje do eksportu", "Sitzungen zum Exportieren auswählen", "Elegir sesiones para exportar", "Choisir les sessions à exporter", "Выберите сессии для экспорта", "Виберіть сесії для експорту"),
    "There are no sessions with solves to export." to listOf("Brak sesji z ułożeniami do eksportu.", "Es gibt keine Sitzungen mit Lösungen zum Exportieren.", "No hay sesiones con resoluciones para exportar.", "Aucune session avec des résolutions à exporter.", "Нет сессий со сборками для экспорта.", "Немає сесій зі складаннями для експорту."),
    "Restore full app backup?" to listOf("Przywrócić pełną kopię aplikacji?", "Vollständige App-Sicherung wiederherstellen?", "¿Restaurar copia completa de la aplicación?", "Restaurer la sauvegarde complète de l'application ?", "Восстановить полную копию приложения?", "Відновити повну копію застосунку?"),
    "Restore backup" to listOf("Przywróć kopię", "Sicherung wiederherstellen", "Restaurar copia", "Restaurer la sauvegarde", "Восстановить копию", "Відновити копію"),
    "Matching sessions found" to listOf("Znaleziono pasujące sesje", "Übereinstimmende Sitzungen gefunden", "Se encontraron sesiones coincidentes", "Sessions correspondantes trouvées", "Найдены совпадающие сессии", "Знайдено відповідні сесії"),
    "Merge matching" to listOf("Scal pasujące", "Übereinstimmende zusammenführen", "Combinar coincidentes", "Fusionner les sessions correspondantes", "Объединить совпадающие", "Об'єднати відповідні"),
    "Import separately" to listOf("Importuj osobno", "Separat importieren", "Importar por separado", "Importer séparément", "Импортировать отдельно", "Імпортувати окремо"),
    "Bluetooth device" to listOf("Urządzenie Bluetooth", "Bluetooth-Gerät", "Dispositivo Bluetooth", "Appareil Bluetooth", "Устройство Bluetooth", "Пристрій Bluetooth"),
    "Nearby devices" to listOf("Urządzenia w pobliżu", "Geräte in der Nähe", "Dispositivos cercanos", "Appareils à proximité", "Устройства поблизости", "Пристрої поблизу"),
    "GAN Timer" to listOf("Timer GAN", "GAN-Timer", "Temporizador GAN", "Chronomètre GAN", "Таймер GAN", "Таймер GAN"),
    "Scan" to listOf("Skanuj", "Suchen", "Buscar", "Rechercher", "Сканировать", "Сканувати"),
    "Stop" to listOf("Zatrzymaj", "Stopp", "Detener", "Arrêter", "Стоп", "Зупинити"),
    "Disconnect" to listOf("Rozłącz", "Trennen", "Desconectar", "Déconnecter", "Отключить", "Від'єднати"),
    "Connect" to listOf("Połącz", "Verbinden", "Conectar", "Connecter", "Подключить", "Під'єднати"),
    "Reset cube state" to listOf("Zresetuj stan kostki", "Würfelstatus zurücksetzen", "Restablecer estado del cubo", "Réinitialiser l'état du cube", "Сбросить состояние кубика", "Скинути стан кубика"),
    "Reset gyro orientation" to listOf("Zresetuj orientację żyroskopu", "Gyroskopausrichtung zurücksetzen", "Restablecer orientación del giroscopio", "Réinitialiser l'orientation du gyroscope", "Сбросить ориентацию гироскопа", "Скинути орієнтацію гіроскопа"),
    "Change puzzle" to listOf("Zmień układankę", "Puzzle ändern", "Cambiar puzzle", "Changer de puzzle", "Сменить головоломку", "Змінити головоломку"),
    "New session" to listOf("Nowa sesja", "Neue Sitzung", "Nueva sesión", "Nouvelle session", "Новая сессия", "Нова сесія"),
    "Done" to listOf("Gotowe", "Fertig", "Listo", "Terminé", "Готово", "Готово"),
    "Expand scramble" to listOf("Rozwiń scramble", "Scramble erweitern", "Ampliar mezcla", "Agrandir le mélange", "Развернуть скрамбл", "Розгорнути скрамбл"),
    "Full scramble" to listOf("Pełny scramble", "Vollständiger Scramble", "Mezcla completa", "Mélange complet", "Полный скрамбл", "Повний скрамбл"),
    "Close" to listOf("Zamknij", "Schließen", "Cerrar", "Fermer", "Закрыть", "Закрити"),
    "Delete last solve?" to listOf("Usunąć ostatnie ułożenie?", "Letzte Lösung löschen?", "¿Eliminar la última resolución?", "Supprimer la dernière résolution ?", "Удалить последнюю сборку?", "Видалити останнє складання?"),
    "This will permanently remove the most recent solve." to listOf("Ostatnie ułożenie zostanie trwale usunięte.", "Die letzte Lösung wird dauerhaft gelöscht.", "La última resolución se eliminará permanentemente.", "La dernière résolution sera définitivement supprimée.", "Последняя сборка будет удалена безвозвратно.", "Останнє складання буде видалено назавжди."),
    "Multi-Blind result" to listOf("Wynik Multi-Blind", "Multi-Blind-Ergebnis", "Resultado de Multi-Blind", "Résultat Multi-Blind", "Результат мультиблайнда", "Результат мультиблайнду"),
    "Save attempt" to listOf("Zapisz próbę", "Versuch speichern", "Guardar intento", "Enregistrer la tentative", "Сохранить попытку", "Зберегти спробу"),
    "Cubes in this attempt" to listOf("Kostki w tej próbie", "Würfel in diesem Versuch", "Cubos en este intento", "Cubes dans cette tentative", "Кубики в этой попытке", "Кубики в цій спробі"),
    "WCA result: solved minus unsolved; fewer cubes attempted breaks ties." to listOf("Wynik WCA: ułożone minus nieułożone; przy remisie wygrywa mniejsza liczba kostek.", "WCA-Ergebnis: gelöst minus ungelöst; bei Gleichstand zählt die geringere Würfelzahl.", "Resultado WCA: resueltos menos no resueltos; en empate gana quien intentó menos cubos.", "Résultat WCA : résolus moins non résolus ; en cas d'égalité, le moins de cubes tentés l'emporte.", "Результат WCA: собрано минус не собрано; при равенстве выигрывает меньшее число попыток.", "Результат WCA: складено мінус не складено; за рівності перемагає менша кількість спроб."),
    "Select session" to listOf("Wybierz sesję", "Sitzung auswählen", "Elegir sesión", "Choisir une session", "Выбрать сессию", "Вибрати сесію"),
    "Delete session?" to listOf("Usunąć sesję?", "Sitzung löschen?", "¿Eliminar sesión?", "Supprimer la session ?", "Удалить сессию?", "Видалити сесію?"),
    "Delete session" to listOf("Usuń sesję", "Sitzung löschen", "Eliminar sesión", "Supprimer la session", "Удалить сессию", "Видалити сесію"),
    "Clear Session" to listOf("Wyczyść sesję", "Sitzung leeren", "Vaciar sesión", "Effacer la session", "Очистить сессию", "Очистити сесію"),
    "3D reconstruction" to listOf("Rekonstrukcja 3D", "3D-Rekonstruktion", "Reconstrucción 3D", "Reconstruction 3D", "3D-реконструкция", "3D-реконструкція"),
    "2D scramble" to listOf("Scramble 2D", "2D-Scramble", "Mezcla 2D", "Mélange 2D", "2D-скрамбл", "2D-скрамбл"),
    "Delete solve" to listOf("Usuń ułożenie", "Lösung löschen", "Eliminar resolución", "Supprimer la résolution", "Удалить сборку", "Видалити складання"),
    "Reset Solved" to listOf("Zresetuj do ułożonej", "Gelöst zurücksetzen", "Restablecer a resuelto", "Réinitialiser à l'état résolu", "Сбросить в собранное состояние", "Скинути до зібраного стану"),
    "Calibrate Solved" to listOf("Skalibruj stan ułożony", "Gelösten Zustand kalibrieren", "Calibrar estado resuelto", "Calibrer l'état résolu", "Откалибровать собранное состояние", "Відкалібрувати зібраний стан"),
    "Scanning..." to listOf("Skanowanie...", "Suche...", "Buscando...", "Recherche...", "Поиск...", "Пошук..."),
    "Timer session" to listOf("Sesja timera", "Timer-Sitzung", "Sesión del temporizador", "Session du chronomètre", "Сессия таймера", "Сесія таймера"),
    "Delete session?" to listOf("Usunąć sesję?", "Sitzung löschen?", "¿Eliminar sesión?", "Supprimer la session ?", "Удалить сессию?", "Видалити сесію?"),
    "Create" to listOf("Utwórz", "Erstellen", "Crear", "Créer", "Создать", "Створити"),
    "Delete" to listOf("Usuń", "Löschen", "Eliminar", "Supprimer", "Удалить", "Видалити"),
    "Delete solve" to listOf("Usuń ułożenie", "Lösung löschen", "Eliminar resolución", "Supprimer la résolution", "Удалить сборку", "Видалити складання"),
    "Select session" to listOf("Wybierz sesję", "Sitzung auswählen", "Elegir sesión", "Choisir une session", "Выбрать сессию", "Вибрати сесію"),
    "Session Name" to listOf("Nazwa sesji", "Sitzungsname", "Nombre de sesión", "Nom de session", "Название сессии", "Назва сесії"),
    "Delete session" to listOf("Usuń sesję", "Sitzung löschen", "Eliminar sesión", "Supprimer la session", "Удалить сессию", "Видалити сесію"),
    "Clear Session" to listOf("Wyczyść sesję", "Sitzung leeren", "Vaciar sesión", "Effacer la session", "Очистить сессию", "Очистити сесію"),
    "Clear All" to listOf("Wyczyść wszystko", "Alles löschen", "Borrar todo", "Tout effacer", "Очистить всё", "Очистити все"),
    "Delete last solve?" to listOf("Usunąć ostatnie ułożenie?", "Letzte Lösung löschen?", "¿Eliminar la última resolución?", "Supprimer la dernière résolution ?", "Удалить последнюю сборку?", "Видалити останнє складання?"),
    "This will permanently remove the most recent solve." to listOf("Ostatnie ułożenie zostanie trwale usunięte.", "Die letzte Lösung wird dauerhaft gelöscht.", "La última resolución se eliminará permanentemente.", "La dernière résolution sera définitivement supprimée.", "Последняя сборка будет удалена безвозвратно.", "Останнє складання буде видалено назавжди."),
    "Multi-Blind result" to listOf("Wynik Multi-Blind", "Multi-Blind-Ergebnis", "Resultado de Multi-Blind", "Résultat Multi-Blind", "Результат мультиблайнда", "Результат мультиблайнду"),
    "Save attempt" to listOf("Zapisz próbę", "Versuch speichern", "Guardar intento", "Enregistrer la tentative", "Сохранить попытку", "Зберегти спробу"),
    "Cubes in this attempt" to listOf("Kostki w tej próbie", "Würfel in diesem Versuch", "Cubos en este intento", "Cubes dans cette tentative", "Кубики в этой попытке", "Кубики в цій спробі"),
    "WCA result: solved minus unsolved; fewer cubes attempted breaks ties." to listOf("Wynik WCA: ułożone minus nieułożone; remis rozstrzyga mniejsza liczba kostek.", "WCA-Ergebnis: gelöst minus ungelöst; bei Gleichstand zählt die geringere Würfelzahl.", "Resultado WCA: resueltos menos no resueltos; en empate gana quien intentó menos cubos.", "Résultat WCA : résolus moins non résolus ; en cas d'égalité, le moins de cubes tentés l'emporte.", "Результат WCA: собрано минус не собрано; при равенстве выигрывает меньшее число попыток.", "Результат WCA: складено мінус не складено; за рівності перемагає менша кількість спроб."),
    "Bluetooth device" to listOf("Urządzenie Bluetooth", "Bluetooth-Gerät", "Dispositivo Bluetooth", "Appareil Bluetooth", "Устройство Bluetooth", "Пристрій Bluetooth"),
    "Nearby devices" to listOf("Urządzenia w pobliżu", "Geräte in der Nähe", "Dispositivos cercanos", "Appareils à proximité", "Устройства поблизости", "Пристрої поблизу"),
    "GAN Timer" to listOf("Timer GAN", "GAN-Timer", "Temporizador GAN", "Chronomètre GAN", "Таймер GAN", "Таймер GAN"),
    "Stop" to listOf("Zatrzymaj", "Stopp", "Detener", "Arrêter", "Остановить", "Зупинити"),
    "Scan" to listOf("Skanuj", "Suchen", "Buscar", "Rechercher", "Сканировать", "Сканувати"),
    "Connect" to listOf("Połącz", "Verbinden", "Conectar", "Connecter", "Подключить", "Під'єднати"),
    "Disconnect" to listOf("Rozłącz", "Trennen", "Desconectar", "Déconnecter", "Отключить", "Від'єднати"),
    "Reset cube state" to listOf("Zresetuj stan kostki", "Würfelstatus zurücksetzen", "Restablecer estado del cubo", "Réinitialiser l'état du cube", "Сбросить состояние кубика", "Скинути стан кубика"),
    "Reset gyro orientation" to listOf("Zresetuj orientację żyroskopu", "Gyroskopausrichtung zurücksetzen", "Restablecer orientación del giroscopio", "Réinitialiser l'orientation du gyroscope", "Сбросить ориентацию гироскопа", "Скинути орієнтацію гіроскопа"),
    "Expand scramble" to listOf("Rozwiń scramble", "Scramble erweitern", "Ampliar mezcla", "Agrandir le mélange", "Развернуть скрамбл", "Розгорнути скрамбл"),
    "Full scramble" to listOf("Pełny scramble", "Vollständiger Scramble", "Mezcla completa", "Mélange complet", "Полный скрамбл", "Повний скрамбл"),
    "Close" to listOf("Zamknij", "Schließen", "Cerrar", "Fermer", "Закрыть", "Закрити"),
    "Complete at least two non-DNF solves to see a trend." to listOf("Zapisz co najmniej dwa ułożenia bez DNF, aby zobaczyć wykres.", "Für den Verlauf sind mindestens zwei Lösungen ohne DNF nötig.", "Registra al menos dos resoluciones sin DNF para ver la evolución.", "Enregistrez au moins deux résolutions sans DNF pour voir l'évolution.", "Для графика нужно минимум две сборки без DNF.", "Для графіка потрібно щонайменше два складання без DNF."),
    "WCA Inspection" to listOf("Inspekcja WCA", "WCA-Inspektion", "Inspección WCA", "Inspection WCA", "Инспекция WCA", "Інспекція WCA"),
    "3D reconstruction" to listOf("Rekonstrukcja 3D", "3D-Rekonstruktion", "Reconstrucción 3D", "Reconstruction 3D", "3D-реконструкция", "3D-реконструкція"),
    "2D scramble" to listOf("Scramble 2D", "2D-Scramble", "Mezcla 2D", "Mélange 2D", "2D-скрамбл", "2D-скрамбл"),
    "Scramble" to listOf("Scramble", "Scramble", "Mezcla", "Mélange", "Скрамбл", "Скрамбл"),
    "3x3x3 Cube" to listOf("Kostka 3×3×3", "3×3×3-Würfel", "Cubo 3×3×3", "Cube 3×3×3", "Кубик 3×3×3", "Кубик 3×3×3"),
    "2x2x2 Cube" to listOf("Kostka 2×2×2", "2×2×2-Würfel", "Cubo 2×2×2", "Cube 2×2×2", "Кубик 2×2×2", "Кубик 2×2×2"),
    "4x4x4 Cube" to listOf("Kostka 4×4×4", "4×4×4-Würfel", "Cubo 4×4×4", "Cube 4×4×4", "Кубик 4×4×4", "Кубик 4×4×4"),
    "5x5x5 Cube" to listOf("Kostka 5×5×5", "5×5×5-Würfel", "Cubo 5×5×5", "Cube 5×5×5", "Кубик 5×5×5", "Кубик 5×5×5"),
    "6x6x6 Cube" to listOf("Kostka 6×6×6", "6×6×6-Würfel", "Cubo 6×6×6", "Cube 6×6×6", "Кубик 6×6×6", "Кубик 6×6×6"),
    "7x7x7 Cube" to listOf("Kostka 7×7×7", "7×7×7-Würfel", "Cubo 7×7×7", "Cube 7×7×7", "Кубик 7×7×7", "Кубик 7×7×7"),
    "3x3x3 Blindfolded" to listOf("3×3×3 na ślepo", "3×3×3 Blind", "3×3×3 a ciegas", "3×3×3 à l'aveugle", "3×3×3 вслепую", "3×3×3 наосліп"),
    "3x3x3 One-Handed" to listOf("3×3×3 jedną ręką", "3×3×3 einhändig", "3×3×3 con una mano", "3×3×3 à une main", "3×3×3 одной рукой", "3×3×3 однією рукою"),
    "Clock" to listOf("Clock", "Clock", "Clock", "Clock", "Клок", "Клок"),
    "Megaminx" to listOf("Megaminx", "Megaminx", "Megaminx", "Megaminx", "Мегаминкс", "Мегамінкс"),
    "Pyraminx" to listOf("Pyraminx", "Pyraminx", "Pyraminx", "Pyraminx", "Пираминкс", "Пірамінкс"),
    "Skewb" to listOf("Skewb", "Skewb", "Skewb", "Skewb", "Скьюб", "Ск'юб"),
    "Square-1" to listOf("Square-1", "Square-1", "Square-1", "Square-1", "Сквайр-1", "Сквайр-1"),
    "Face-Turning Octahedron" to listOf("Ośmiościan obracany ścianami", "Face-Turning-Octaeder", "Octaedro de giro por caras", "Octaèdre à rotation des faces", "Октаэдр с поворотом граней", "Октаедр із поворотом граней"),
    "3x3x3 Fewest Moves" to listOf("3×3×3 najmniejszą liczbą ruchów", "3×3×3 Fewest Moves", "3×3×3 en menos movimientos", "3×3×3 au moins de mouvements", "3×3×3 за наименьшее число ходов", "3×3×3 за найменшу кількість ходів"),
    "Change puzzle" to listOf("Zmień układankę", "Puzzle ändern", "Cambiar puzzle", "Changer de puzzle", "Сменить головоломку", "Змінити головоломку"),
    "New session" to listOf("Nowa sesja", "Neue Sitzung", "Nueva sesión", "Nouvelle session", "Новая сессия", "Нова сесія"),
    "Done" to listOf("Gotowe", "Fertig", "Listo", "Terminé", "Готово", "Готово"),
    "Sans" to listOf("Bezszeryfowa", "Serifenlos", "Sans serif", "Sans empattement", "Без засечек", "Без зарубок"),
    "Serif" to listOf("Szeryfowa", "Serif", "Serif", "Sérif", "С засечками", "Із зарубками"),
    "Monospace" to listOf("Monospace", "Monospace", "Monoespaciada", "Monospace", "Моноширинный", "Моноширинний"),
    "Cursive" to listOf("Ozdobna", "Kursiv", "Cursiva", "Cursive", "Рукописный", "Рукописний"),
    "Choose a puzzle" to listOf("Wybierz układankę", "Puzzle auswählen", "Elegir puzzle", "Choisir un puzzle", "Выберите головоломку", "Виберіть головоломку"),
    "Current session" to listOf("Bieżąca sesja", "Aktuelle Sitzung", "Sesión actual", "Session actuelle", "Текущая сессия", "Поточна сесія"),
    "No sessions for this puzzle yet." to listOf("Brak sesji dla tej układanki.", "Für dieses Puzzle gibt es noch keine Sitzungen.", "Todavía no hay sesiones para este puzzle.", "Aucune session pour ce puzzle pour le moment.", "Для этой головоломки пока нет сессий.", "Для цієї головоломки ще немає сесій."),
    "Session statistics" to listOf("Statystyki sesji", "Sitzungsstatistik", "Estadísticas de la sesión", "Statistiques de la session", "Статистика сессии", "Статистика сесії"),
    "Auto-Stop on Solved" to listOf("Automatyczne zatrzymanie po ułożeniu", "Automatisch stoppen, sobald gelöst", "Parada automática al resolver", "Arrêt automatique une fois résolu", "Автостоп после сборки", "Автоматична зупинка після складання"),
    "Back up or restore all sessions, solves, settings, wallpapers, and the saved smart cube." to listOf("Twórz i przywracaj kopie sesji, ułożeń, ustawień, tapet i zapisanego smart cube'a.", "Sichere und stelle Sitzungen, Lösungen, Einstellungen, Hintergründe und den gespeicherten Smart Cube wieder her.", "Crea y restaura copias de sesiones, resoluciones, ajustes, fondos y Smart Cube guardado.", "Sauvegardez et restaurez les sessions, résolutions, paramètres, fonds d'écran et Smart Cube enregistré.", "Создавайте копии и восстанавливайте сессии, сборки, настройки, обои и сохранённый Smart Cube.", "Створюйте копії та відновлюйте сесії, складання, налаштування, шпалери й збережений Smart Cube."),
    "Color Theme" to listOf("Motyw kolorystyczny", "Farbschema", "Tema de color", "Thème de couleur", "Цветовая тема", "Кольорова тема"),
    "Choose a palette or create your own accent color." to listOf("Wybierz paletę lub utwórz własny kolor akcentu.", "Wähle eine Palette oder erstelle eine eigene Akzentfarbe.", "Elige una paleta o crea tu propio color de acento.", "Choisissez une palette ou créez votre propre couleur d'accentuation.", "Выберите палитру или создайте собственный акцентный цвет.", "Виберіть палітру або створіть власний колір акценту."),
    "Created with Kotlin & Jetpack Compose." to listOf("Utworzono w Kotlinie i Jetpack Compose.", "Erstellt mit Kotlin und Jetpack Compose.", "Creado con Kotlin y Jetpack Compose.", "Créé avec Kotlin et Jetpack Compose.", "Создано на Kotlin и Jetpack Compose.", "Створено на Kotlin і Jetpack Compose."),
    "Cube appearance border" to listOf("Obramowanie wyglądu kostki", "Rahmen der Würfeldarstellung", "Borde de apariencia del cubo", "Contour de l'apparence du cube", "Граница вида кубика", "Межа вигляду кубика"),
    "Cube appearance selection" to listOf("Wybór wyglądu kostki", "Würfeldarstellung auswählen", "Selección del aspecto del cubo", "Sélection de l'apparence du cube", "Выбор вида кубика", "Вибір вигляду кубика"),
    "Material You dynamic colors adapt to your Android wallpaper" to listOf("Dynamiczne kolory Material You dopasowują się do tapety Androida", "Dynamische Material-You-Farben passen sich deinem Android-Hintergrund an", "Los colores dinámicos de Material You se adaptan al fondo de Android", "Les couleurs dynamiques Material You s'adaptent au fond d'écran Android", "Динамические цвета Material You подстраиваются под обои Android", "Динамічні кольори Material You підлаштовуються під шпалери Android"),
    "Pinch to zoom · drag to reposition" to listOf("Uszczypnij, aby powiększyć · przeciągnij, aby przesunąć", "Zum Zoomen zusammenziehen · zum Verschieben ziehen", "Pellizca para ampliar · arrastra para mover", "Pincez pour zoomer · faites glisser pour déplacer", "Сведите пальцы для масштаба · перетащите для перемещения", "Зведіть пальці для масштабу · перетягніть для переміщення"),
    "Set one image for both orientations or choose a separate image for each." to listOf("Ustaw jeden obraz dla obu orientacji lub wybierz osobny dla każdej.", "Verwende ein Bild für beide Ausrichtungen oder wähle für jede ein eigenes.", "Usa una imagen en ambas orientaciones o elige una para cada una.", "Utilisez une image pour les deux orientations ou choisissez-en une pour chacune.", "Используйте одно изображение для обеих ориентаций или выберите отдельное.", "Використовуйте одне зображення для обох орієнтацій або виберіть окремі."),
    "The backup contains session names already in Cubyy:" to listOf("Kopia zawiera nazwy sesji, które są już w Cubyy:", "Die Sicherung enthält Sitzungsnamen, die bereits in Cubyy vorhanden sind:", "La copia contiene nombres de sesión que ya existen en Cubyy:", "La sauvegarde contient des noms de session déjà présents dans Cubyy :", "В копии есть названия сессий, уже имеющиеся в Cubyy:", "У копії є назви сесій, які вже є в Cubyy:"),
    "Sessions are matched by puzzle and name. Merge matching sessions and skip duplicate solves, or import them separately." to listOf("Sesje są dopasowywane według układanki i nazwy. Scal pasujące sesje i pomiń duplikaty albo zaimportuj je osobno.", "Sitzungen werden nach Puzzle und Namen zugeordnet. Führe passende Sitzungen zusammen und überspringe doppelte Lösungen oder importiere sie separat.", "Las sesiones se comparan por puzzle y nombre. Combina las coincidentes y omite duplicados, o impórtalas por separado.", "Les sessions sont associées par puzzle et par nom. Fusionnez les sessions correspondantes et ignorez les doublons, ou importez-les séparément.", "Сессии сопоставляются по головоломке и названию. Объедините совпадающие с пропуском дубликатов или импортируйте отдельно.", "Сесії зіставляються за головоломкою та назвою. Об'єднайте відповідні, пропустивши дублікати, або імпортуйте окремо."),
    "This replaces the current sessions, solves, app settings, wallpapers, and the saved smart cube with the contents of this backup." to listOf("To zastąpi bieżące sesje, ułożenia, ustawienia, tapety i zapisanego smart cube'a danymi z kopii.", "Dadurch werden aktuelle Sitzungen, Lösungen, App-Einstellungen, Hintergrundbilder und der gespeicherte Smart Cube durch den Sicherungsinhalt ersetzt.", "Esto reemplazará las sesiones, resoluciones, ajustes, fondos y Smart Cube guardado por el contenido de esta copia.", "Les sessions, résolutions, paramètres, fonds d'écran et Smart Cube enregistrés actuels seront remplacés par le contenu de cette sauvegarde.", "Текущие сессии, сборки, настройки, обои и сохранённый Smart Cube будут заменены данными из этой копии.", "Поточні сесії, складання, налаштування, шпалери й збережений Smart Cube буде замінено вмістом цієї копії."),
    "Each line is a separate 3×3 scramble. The attempt has one timer." to listOf("Każdy wiersz to osobny scramble 3×3. Cała próba korzysta z jednego timera.", "Jede Zeile ist ein eigener 3×3-Scramble. Der Versuch hat einen Timer.", "Cada línea es una mezcla 3×3 independiente. El intento usa un solo temporizador.", "Chaque ligne est un mélange 3×3 distinct. La tentative utilise un seul chronomètre.", "Каждая строка — отдельный скрамбл 3×3. Для попытки используется один таймер.", "Кожен рядок — окремий скрамбл 3×3. Для спроби використовується один таймер."),
    "Generating official scramble…" to listOf("Generowanie oficjalnego scrambla…", "Offizieller Scramble wird erstellt…", "Generando mezcla oficial…", "Génération du mélange officiel…", "Создание официального скрамбла…", "Створення офіційного скрамблу…"),
    "Target restored · make the first solve move" to listOf("Cel przywrócony · wykonaj pierwszy ruch układania", "Ziel wiederhergestellt · mache den ersten Lösungszug", "Objetivo restaurado · haz el primer movimiento", "État cible restauré · effectuez le premier mouvement", "Целевое состояние восстановлено · сделайте первый ход", "Цільовий стан відновлено · зробіть перший хід"),
    "Live Cube State" to listOf("Bieżący stan kostki", "Aktueller Würfelstatus", "Estado actual del cubo", "État actuel du cube", "Текущее состояние кубика", "Поточний стан кубика"),
    "No smart cubes found" to listOf("Nie znaleziono smart cube'ów", "Keine Smart Cubes gefunden", "No se encontraron Smart Cubes", "Aucun Smart Cube trouvé", "Умные кубики не найдены", "Розумні кубики не знайдено"),
    "Turn your cube face a few times to wake it up, then tap Scan." to listOf("Obróć kilka ścian kostki, aby ją wybudzić, a potem wybierz Skanuj.", "Drehe ein paar Seiten des Würfels, um ihn aufzuwecken, und tippe dann auf Suchen.", "Gira algunas caras para activar el cubo y pulsa Buscar.", "Tournez quelques faces pour réveiller le cube, puis appuyez sur Rechercher.", "Поверните несколько граней, чтобы разбудить кубик, затем нажмите «Сканировать».", "Поверніть кілька граней, щоб розбудити кубик, а потім натисніть «Сканувати»."),
    "Move summary" to listOf("Podsumowanie ruchów", "Zugübersicht", "Resumen de movimientos", "Résumé des mouvements", "Сводка ходов", "Зведення ходів"),
    "Connect a supported Bluetooth cube or GAN Halo timer." to listOf("Połącz obsługiwaną kostkę Bluetooth lub timer GAN Halo.", "Verbinde einen unterstützten Bluetooth-Würfel oder GAN Halo Timer.", "Conecta un cubo Bluetooth compatible o un temporizador GAN Halo.", "Connectez un cube Bluetooth compatible ou un chronomètre GAN Halo.", "Подключите поддерживаемый Bluetooth-кубик или таймер GAN Halo.", "Під'єднайте підтримуваний Bluetooth-кубик або таймер GAN Halo."),
    "Choose a font" to listOf("Wybierz czcionkę", "Schriftart wählen", "Elegir fuente", "Choisir une police", "Выберите шрифт", "Виберіть шрифт"),
    "No wallpaper selected" to listOf("Nie wybrano tapety", "Kein Hintergrundbild ausgewählt", "No se ha elegido ningún fondo", "Aucun fond d'écran sélectionné", "Обои не выбраны", "Шпалери не вибрано"),
    "Fit whole image" to listOf("Dopasuj cały obraz", "Ganzes Bild einpassen", "Ajustar imagen completa", "Ajuster toute l'image", "Вписать всё изображение", "Вписати все зображення"),
    "Fill screen" to listOf("Wypełnij ekran", "Bildschirm ausfüllen", "Rellenar pantalla", "Remplir l'écran", "Заполнить экран", "Заповнити екран"),
    "Reset to theme default" to listOf("Przywróć ustawienia motywu", "Auf Designstandard zurücksetzen", "Restablecer valores del tema", "Rétablir les valeurs du thème", "Сбросить настройки темы", "Скинути параметри теми"),
    "Rotate 90°" to listOf("Obróć o 90°", "Um 90° drehen", "Girar 90°", "Pivoter de 90°", "Повернуть на 90°", "Повернути на 90°"),
    "Choose custom color" to listOf("Wybierz własny kolor", "Benutzerdefinierte Farbe wählen", "Elegir color personalizado", "Choisir une couleur personnalisée", "Выбрать свой цвет", "Вибрати власний колір"),
    "Choose sessions to export" to listOf("Wybierz sesje do eksportu", "Sitzungen zum Exportieren auswählen", "Elegir sesiones para exportar", "Choisir les sessions à exporter", "Выберите сессии для экспорта", "Виберіть сесії для експорту"),
    "There are no sessions with solves to export." to listOf("Brak sesji z ułożeniami do eksportu.", "Es gibt keine Sitzungen mit Lösungen zum Exportieren.", "No hay sesiones con resoluciones para exportar.", "Aucune session avec des résolutions à exporter.", "Нет сессий со сборками для экспорта.", "Немає сесій зі складаннями для експорту."),
    "Restore full app backup?" to listOf("Przywrócić pełną kopię aplikacji?", "Vollständige App-Sicherung wiederherstellen?", "¿Restaurar copia completa de la aplicación?", "Restaurer la sauvegarde complète de l'application ?", "Восстановить полную копию приложения?", "Відновити повну копію застосунку?"),
    "Restore backup" to listOf("Przywróć kopię", "Sicherung wiederherstellen", "Restaurar copia", "Restaurer la sauvegarde", "Восстановить копию", "Відновити копію"),
    "Matching sessions found" to listOf("Znaleziono pasujące sesje", "Übereinstimmende Sitzungen gefunden", "Se encontraron sesiones coincidentes", "Sessions correspondantes trouvées", "Найдены совпадающие сессии", "Знайдено відповідні сесії"),
    "Merge matching" to listOf("Scal pasujące", "Übereinstimmende zusammenführen", "Combinar coincidentes", "Fusionner les sessions correspondantes", "Объединить совпадающие", "Об'єднати відповідні"),
    "Import separately" to listOf("Importuj osobno", "Separat importieren", "Importar por separado", "Importer séparément", "Импортировать отдельно", "Імпортувати окремо"),
    "Hue" to listOf("Odcień", "Farbton", "Tono", "Teinte", "Тон", "Відтінок"),
    "Saturation" to listOf("Nasycenie", "Sättigung", "Saturación", "Saturation", "Насыщенность", "Насиченість"),
    "Brightness" to listOf("Jasność", "Helligkeit", "Brillo", "Luminosité", "Яркость", "Яскравість"),
    "Mean" to listOf("Średnia", "Durchschnitt", "Media", "Moyenne", "Среднее", "Середнє"),
    "Worst single" to listOf("Najgorsze pojedyncze", "Schlechteste Einzelzeit", "Peor tiempo individual", "Pire temps individuel", "Худшее время", "Найгірший час"),
    "Current Ao5" to listOf("Bieżące Ao5", "Aktuelles Ao5", "Ao5 actual", "Ao5 actuel", "Текущий Ao5", "Поточне Ao5"),
    "Best Ao5" to listOf("Najlepsze Ao5", "Bestes Ao5", "Mejor Ao5", "Meilleur Ao5", "Лучшее Ao5", "Найкраще Ao5"),
    "Current Ao12" to listOf("Bieżące Ao12", "Aktuelles Ao12", "Ao12 actual", "Ao12 actuel", "Текущий Ao12", "Поточне Ao12"),
    "Best Ao12" to listOf("Najlepsze Ao12", "Bestes Ao12", "Mejor Ao12", "Meilleur Ao12", "Лучшее Ao12", "Найкраще Ao12"),
    "Ao3" to listOf("Ao3", "Ao3", "Ao3", "Ao3", "Ao3", "Ao3"),
    "Ao100" to listOf("Ao100", "Ao100", "Ao100", "Ao100", "Ao100", "Ao100"),
    "Ao500" to listOf("Ao500", "Ao500", "Ao500", "Ao500", "Ao500", "Ao500"),
    "Ao1000" to listOf("Ao1000", "Ao1000", "Ao1000", "Ao1000", "Ao1000", "Ao1000"),
    "Total time" to listOf("Łączny czas", "Gesamtzeit", "Tiempo total", "Temps total", "Общее время", "Загальний час"),
    "Average TPS" to listOf("Średnie TPS", "Durchschnittliche TPS", "TPS medio", "TPS moyen", "Средний TPS", "Середній TPS"),
    "Single" to listOf("Pojedyncze", "Einzelzeit", "Individual", "Temps individuel", "Одиночное", "Одиночне"),
    "Ao5" to listOf("Ao5", "Ao5", "Ao5", "Ao5", "Ao5", "Ao5"),
    "3x3x3 Blindfolded" to listOf("3×3×3 na ślepo", "3×3×3 Blind", "3×3×3 a ciegas", "3×3×3 à l'aveugle", "3×3×3 вслепую", "3×3×3 наосліп"),
    "4x4x4 Blindfolded" to listOf("4×4×4 na ślepo", "4×4×4 Blind", "4×4×4 a ciegas", "4×4×4 à l'aveugle", "4×4×4 вслепую", "4×4×4 наосліп"),
    "5x5x5 Blindfolded" to listOf("5×5×5 na ślepo", "5×5×5 Blind", "5×5×5 a ciegas", "5×5×5 à l'aveugle", "5×5×5 вслепую", "5×5×5 наосліп"),
    "3x3x3 Fewest Moves" to listOf("3×3×3 najmniejszą liczbą ruchów", "3×3×3 Fewest Moves", "3×3×3 en menos movimientos", "3×3×3 au moins de mouvements", "3×3×3 за наименьшее число ходов", "3×3×3 за найменшу кількість ходів"),
    "Average TPS" to listOf("Średnie TPS", "Durchschnittliche TPS", "TPS medio", "TPS moyen", "Средний TPS", "Середній TPS"),
    "Timer font" to listOf("Czcionka timera", "Timer-Schriftart", "Fuente del temporizador", "Police du chronomètre", "Шрифт таймера", "Шрифт таймера"),
    "Theme Mode" to listOf("Tryb motywu", "Designmodus", "Modo del tema", "Mode du thème", "Режим темы", "Режим теми"),
    "View project on GitHub" to listOf("Zobacz projekt na GitHubie", "Projekt auf GitHub ansehen", "Ver el proyecto en GitHub", "Voir le projet sur GitHub", "Открыть проект на GitHub", "Переглянути проєкт на GitHub"),
    "Set app wallpaper" to listOf("Ustaw tapetę aplikacji", "App-Hintergrundbild festlegen", "Establecer fondo de la aplicación", "Définir le fond de l'application", "Установить обои приложения", "Установити шпалери застосунку"),
    "Apply color" to listOf("Zastosuj kolor", "Farbe anwenden", "Aplicar color", "Appliquer la couleur", "Применить цвет", "Застосувати колір"),
    "Remove" to listOf("Usuń", "Entfernen", "Quitar", "Retirer", "Убрать", "Вилучити"),
    "Edit" to listOf("Edytuj", "Bearbeiten", "Editar", "Modifier", "Изменить", "Редагувати"),
    "New Scramble" to listOf("Nowy scramble", "Neuer Scramble", "Nueva mezcla", "Nouveau mélange", "Новый скрамбл", "Новий скрамбл"),
    "Battery" to listOf("Bateria", "Akku", "Batería", "Batterie", "Батарея", "Батарея"),
    "Connected" to listOf("Połączono", "Verbunden", "Conectado", "Connecté", "Подключено", "Під'єднано"),
    "Scroll to top" to listOf("Przewiń na górę", "Nach oben", "Ir arriba", "Remonter en haut", "Прокрутить вверх", "Прокрутити вгору"),
    "Selected" to listOf("Wybrano", "Ausgewählt", "Seleccionado", "Sélectionné", "Выбрано", "Вибрано"),
    "2D scramble diagram" to listOf("Diagram scrambla 2D", "2D-Scramble-Diagramm", "Diagrama de mezcla 2D", "Diagramme de mélange 2D", "Схема 2D-скрамбла", "Схема 2D-скрамблу"),
    "Copy Scramble" to listOf("Kopiuj scramble", "Scramble kopieren", "Copiar mezcla", "Copier le mélange", "Скопировать скрамбл", "Скопіювати скрамбл"),
    "Restart replay" to listOf("Uruchom odtwarzanie ponownie", "Wiedergabe neu starten", "Reiniciar reproducción", "Relancer la lecture", "Повторить воспроизведение", "Повторити відтворення"),
    "Delete last solve" to listOf("Usuń ostatnie ułożenie", "Letzte Lösung löschen", "Eliminar última resolución", "Supprimer la dernière résolution", "Удалить последнюю сборку", "Видалити останнє складання"),
    "Bluetooth device name" to listOf("Nazwa urządzenia Bluetooth", "Bluetooth-Gerätename", "Nombre del dispositivo Bluetooth", "Nom de l'appareil Bluetooth", "Имя Bluetooth-устройства", "Назва Bluetooth-пристрою"),
    "Connected device panel" to listOf("Panel połączonego urządzenia", "Anzeige des verbundenen Geräts", "Panel del dispositivo conectado", "Panneau de l'appareil connecté", "Панель подключённого устройства", "Панель під'єднаного пристрою"),
    "Delete session" to listOf("Usuń sesję", "Sitzung löschen", "Eliminar sesión", "Supprimer la session", "Удалить сессию", "Видалити сесію"),
    "csTimer backup exported." to listOf("Wyeksportowano kopię csTimer.", "csTimer-Sicherung exportiert.", "Copia de csTimer exportada.", "Sauvegarde csTimer exportée.", "Копия csTimer экспортирована.", "Копію csTimer експортовано."),
    "Full app backup exported." to listOf("Wyeksportowano pełną kopię aplikacji.", "Vollständige App-Sicherung exportiert.", "Copia completa de la aplicación exportada.", "Sauvegarde complète de l'application exportée.", "Полная копия приложения экспортирована.", "Повну копію застосунку експортовано."),
    "Full app backup restored." to listOf("Przywrócono pełną kopię aplikacji.", "Vollständige App-Sicherung wiederhergestellt.", "Copia completa de la aplicación restaurada.", "Sauvegarde complète de l'application restaurée.", "Полная копия приложения восстановлена.", "Повну копію застосунку відновлено."),
    "4x4x4 Blindfolded" to listOf("4×4×4 na ślepo", "4×4×4 Blind", "4×4×4 a ciegas", "4×4×4 à l'aveugle", "4×4×4 вслепую", "4×4×4 наосліп"),
    "5x5x5 Blindfolded" to listOf("5×5×5 na ślepo", "5×5×5 Blind", "5×5×5 a ciegas", "5×5×5 à l'aveugle", "5×5×5 вслепую", "5×5×5 наосліп"),
    "3x3x3 Multi-Blind" to listOf("3×3×3 Multi-Blind", "3×3×3 Multi-Blind", "3×3×3 Multi-Blind", "3×3×3 Multi-Blind", "3×3×3 мультиблайнд", "3×3×3 мультиблайнд"),
    "Cubyy - Speedcubing Timer v1.3" to listOf("Cubyy — Timer do speedcubingu v1.3", "Cubyy – Speedcubing-Timer v1.3", "Cubyy — Temporizador de speedcubing v1.3", "Cubyy — Chronomètre de speedcubing v1.3", "Cubyy — Таймер для спидкубинга v1.3", "Cubyy — Таймер для спідкубінгу v1.3"),
    "Import csTimer backups or export selected sessions that contain solves." to listOf("Importuj kopie csTimer lub eksportuj wybrane sesje zawierające ułożenia.", "Importiere csTimer-Sicherungen oder exportiere ausgewählte Sitzungen mit Lösungen.", "Importa copias de csTimer o exporta sesiones seleccionadas con resoluciones.", "Importez des sauvegardes csTimer ou exportez les sessions sélectionnées contenant des résolutions.", "Импортируйте копии csTimer или экспортируйте выбранные сессии со сборками.", "Імпортуйте копії csTimer або експортуйте вибрані сесії зі складаннями."),
    "Nearby Devices" to listOf("Urządzenia w pobliżu", "Geräte in der Nähe", "Dispositivos cercanos", "Appareils à proximité", "Устройства поблизости", "Пристрої поблизу"),
    "Session backup" to listOf("Kopia sesji", "Sitzungssicherung", "Copia de sesión", "Sauvegarde de session", "Копия сессии", "Копія сесії"),
    "Supported Hardware:\\n• GAN smart cubes: 356 i, i Play, i2, i3, i Carry, i Carry S, i Carry 2, GAN 12 ui, Monster Go 3Ai\\n• GAN timer: Halo Smart Timer (Bluetooth)\\n• MoYu: WeiLong AI, AI 2023\\n• GiiKER: Super Cube i3s, i2" to listOf(
        "Obsługiwany sprzęt:\\n• Kostki GAN: 356 i, i Play, i2, i3, i Carry, i Carry S, i Carry 2, GAN 12 ui, Monster Go 3Ai\\n• Timer GAN: Halo Smart Timer (Bluetooth)\\n• MoYu: WeiLong AI, AI 2023\\n• GiiKER: Super Cube i3s, i2",
        "Unterstützte Geräte:\\n• GAN Smart Cubes: 356 i, i Play, i2, i3, i Carry, i Carry S, i Carry 2, GAN 12 ui, Monster Go 3Ai\\n• GAN-Timer: Halo Smart Timer (Bluetooth)\\n• MoYu: WeiLong AI, AI 2023\\n• GiiKER: Super Cube i3s, i2",
        "Hardware compatible:\\n• Cubos inteligentes GAN: 356 i, i Play, i2, i3, i Carry, i Carry S, i Carry 2, GAN 12 ui, Monster Go 3Ai\\n• Temporizador GAN: Halo Smart Timer (Bluetooth)\\n• MoYu: WeiLong AI, AI 2023\\n• GiiKER: Super Cube i3s, i2",
        "Matériel pris en charge :\\n• Cubes connectés GAN : 356 i, i Play, i2, i3, i Carry, i Carry S, i Carry 2, GAN 12 ui, Monster Go 3Ai\\n• Chronomètre GAN : Halo Smart Timer (Bluetooth)\\n• MoYu : WeiLong AI, AI 2023\\n• GiiKER : Super Cube i3s, i2",
        "Поддерживаемые устройства:\\n• Умные кубики GAN: 356 i, i Play, i2, i3, i Carry, i Carry S, i Carry 2, GAN 12 ui, Monster Go 3Ai\\n• Таймер GAN: Halo Smart Timer (Bluetooth)\\n• MoYu: WeiLong AI, AI 2023\\n• GiiKER: Super Cube i3s, i2",
        "Підтримувані пристрої:\\n• Розумні кубики GAN: 356 i, i Play, i2, i3, i Carry, i Carry S, i Carry 2, GAN 12 ui, Monster Go 3Ai\\n• Таймер GAN: Halo Smart Timer (Bluetooth)\\n• MoYu: WeiLong AI, AI 2023\\n• GiiKER: Super Cube i3s, i2"
    ),
    "Set up the app your way. You can change these choices later in Settings." to listOf(
        "Skonfiguruj aplikację po swojemu. Te opcje możesz później zmienić w ustawieniach.",
        "Richte die App nach deinen Wünschen ein. Du kannst diese Auswahl später in den Einstellungen ändern.",
        "Configura la aplicación a tu gusto. Después podrás cambiar estas opciones en Ajustes.",
        "Personnalisez l'application. Vous pourrez modifier ces choix plus tard dans les paramètres.",
        "Настройте приложение под себя. Позже эти параметры можно изменить в настройках.",
        "Налаштуйте застосунок на свій смак. Згодом ці параметри можна змінити в налаштуваннях."
    )
)

fun localize(text: String, language: String): String {
    val lookupKey = text.trimEnd().replace("\n", "\\n")
    eastAsianTranslations[lookupKey]?.let { if (language == "ja") return it.first else if (language == "zh") return it.second }
    translations[language]?.get(lookupKey)?.let { return it.replace("\\n", "\n") }
    extraTranslations[lookupKey]?.getOrNull(supportedLanguages.indexOfFirst { it.code == language } - 1)?.let { return it.replace("\\n", "\n") }
    val count = Regex("^(\\d+) solves$").matchEntire(text)?.groupValues?.get(1)?.toIntOrNull()
    if (count != null) {
        val word = when (language) {
            "pl" -> when { count == 1 -> "ułożenie"; count % 10 in 2..4 && count % 100 !in 12..14 -> "ułożenia"; else -> "ułożeń" }
            "ja" -> "回の記録"
            "zh" -> "次还原"
            "de" -> "Lösungen"
            "es" -> "resoluciones"
            "fr" -> "résolutions"
            "ru" -> when { count % 10 == 1 && count % 100 != 11 -> "сборка"; count % 10 in 2..4 && count % 100 !in 12..14 -> "сборки"; else -> "сборок" }
            "uk" -> when { count % 10 == 1 && count % 100 != 11 -> "складання"; count % 10 in 2..4 && count % 100 !in 12..14 -> "складання"; else -> "складань" }
            else -> "solves"
        }
        return "$count $word"
    }
    val sessions = Regex("^(\\d+) sessions?$").matchEntire(text)?.groupValues?.get(1)?.toIntOrNull()
    if (sessions != null) {
        val word = when (language) {
            "pl" -> when { sessions == 1 -> "sesja"; sessions % 10 in 2..4 && sessions % 100 !in 12..14 -> "sesje"; else -> "sesji" }
            "de" -> "Sitzungen"
            "es" -> "sesiones"
            "fr" -> "sessions"
            "ru" -> when { sessions % 10 == 1 && sessions % 100 != 11 -> "сессия"; sessions % 10 in 2..4 && sessions % 100 !in 12..14 -> "сессии"; else -> "сессий" }
            "uk" -> when { sessions % 10 == 1 && sessions % 100 != 11 -> "сесія"; sessions % 10 in 2..4 && sessions % 100 !in 12..14 -> "сесії"; else -> "сесій" }
            else -> "sessions"
        }
        return "$sessions $word"
    }
    val sessionSolves = Regex("^(.*?)\\s·\\s(\\d+) solves$").matchEntire(text)
    if (sessionSolves != null) {
        val countLabel = localize("${sessionSolves.groupValues[2]} solves", language)
        return "${sessionSolves.groupValues[1]} · $countLabel"
    }
    val totalCount = Regex("^(\\d+) total$").matchEntire(text)?.groupValues?.get(1)
    if (totalCount != null) {
        val total = mapOf("pl" to "łącznie", "de" to "gesamt", "es" to "en total", "fr" to "au total", "ru" to "всего", "uk" to "усього")[language]
        if (total != null) return "$totalCount $total"
    }
    listOf("Hue", "Saturation", "Brightness").forEach { label ->
        if (text.startsWith("$label · ")) {
            val translatedLabel = localize(label, language)
            return translatedLabel + text.removePrefix(label)
        }
    }
    Regex("^Solved \\(0–(\\d+)\\)$").matchEntire(text)?.let { match ->
        val countValue = match.groupValues[1]
        val solved = mapOf("pl" to "Ułożone", "de" to "Gelöst", "es" to "Resueltos", "fr" to "Résolus", "ru" to "Собрано", "uk" to "Складено")[language]
        if (solved != null) return "$solved (0–$countValue)"
    }
    Regex("^Recent Turns \\((\\d+)\\):$").matchEntire(text)?.let { match ->
        val countValue = match.groupValues[1]
        val label = mapOf("pl" to "Ostatnie ruchy", "de" to "Letzte Züge", "es" to "Movimientos recientes", "fr" to "Mouvements récents", "ru" to "Последние ходы", "uk" to "Останні ходи")[language]
        if (label != null) return "$label ($countValue):"
    }
    Regex("^You attempted (\\d+) cubes in (.+)\\. How many did you solve\\?$").matchEntire(text)?.let { match ->
        val cubes = match.groupValues[1]
        val time = match.groupValues[2]
        val template = mapOf(
            "pl" to "W tej próbie było $cubes kostek, a czas wyniósł $time. Ile kostek udało Ci się ułożyć?",
            "de" to "Du hast $cubes Würfel in $time versucht. Wie viele davon hast du gelöst?",
            "es" to "Intentaste resolver $cubes cubos en $time. ¿Cuántos resolviste?",
            "fr" to "Vous avez tenté $cubes cubes en $time. Combien en avez-vous résolus ?",
            "ru" to "Попытка: $cubes кубиков за $time. Сколько удалось собрать?",
            "uk" to "Спроба: $cubes кубиків за $time. Скільки вдалося скласти?"
        )[language]
        if (template != null) return template
    }
    Regex("^Reconstruction \\((\\d+) moves • (.+) TPS\\)$").matchEntire(text)?.let { match ->
        val moves = match.groupValues[1]
        val tps = match.groupValues[2]
        val label = mapOf("pl" to "Rekonstrukcja", "de" to "Rekonstruktion", "es" to "Reconstrucción", "fr" to "Reconstitution", "ru" to "Реконструкция", "uk" to "Реконструкція")[language]
        val moveLabel = mapOf("pl" to "ruchów", "de" to "Züge", "es" to "movimientos", "fr" to "mouvements", "ru" to "ходов", "uk" to "ходів")[language]
        if (label != null && moveLabel != null) return "$label ($moves $moveLabel • $tps TPS)"
    }
    if (text.startsWith("Delete '") && text.contains("solve(s) in it? This cannot be undone.")) {
        val sessionName = text.substringAfter("Delete '").substringBefore("' and all ")
        val number = Regex("and all (\\d+) solve\\(s\\)").find(text)?.groupValues?.get(1) ?: ""
        return when (language) {
            "pl" -> "Usunąć sesję „$sessionName” i jej $number ułożeń? Tej czynności nie można cofnąć."
            "de" -> "Sitzung „$sessionName“ und ihre $number Lösungen löschen? Dies kann nicht rückgängig gemacht werden."
            "es" -> "¿Eliminar la sesión «$sessionName» y sus $number resoluciones? Esta acción no se puede deshacer."
            "fr" -> "Supprimer la session « $sessionName » et ses $number résolutions ? Cette action est irréversible."
            "ru" -> "Удалить сессию «$sessionName» и её сборки ($number)? Это действие нельзя отменить."
            "uk" -> "Видалити сесію «$sessionName» і її складання ($number)? Цю дію не можна скасувати."
            else -> text
        }
    }
    if (text.startsWith("Are you sure you want to delete all ") && text.endsWith(" solves in '${text.substringAfter(" in '").substringBefore("'")}'?")) {
        val number = Regex("delete all (\\d+) solves").find(text)?.groupValues?.get(1) ?: ""
        val sessionName = text.substringAfter(" in '").substringBefore("'")
        return when (language) {
            "pl" -> "Czy na pewno usunąć $number ułożeń z sesji „$sessionName”?"
            "de" -> "Möchtest du wirklich $number Lösungen aus der Sitzung „$sessionName“ löschen?"
            "es" -> "¿Seguro que quieres eliminar las $number resoluciones de la sesión «$sessionName»?"
            "fr" -> "Voulez-vous vraiment supprimer les $number résolutions de la session « $sessionName » ?"
            "ru" -> "Удалить $number сборок из сессии «$sessionName»?"
            "uk" -> "Видалити $number складань із сесії «$sessionName»?"
            else -> text
        }
    }
    if (text.endsWith(" summary")) {
        val summary = mapOf("pl" to "podsumowanie", "de" to "Zusammenfassung", "es" to "resumen", "fr" to "résumé", "ru" to "итоги", "uk" to "підсумок")[language]
        if (summary != null) return text.removeSuffix(" summary") + " · " + summary
    }
    if (text.startsWith("Scramble generation failed:")) {
        val label = mapOf("pl" to "Generowanie scrambla nie powiodło się:", "de" to "Scramble konnte nicht erstellt werden:", "es" to "No se pudo generar la mezcla:", "fr" to "Échec de génération du mélange :", "ru" to "Не удалось создать скрамбл:", "uk" to "Не вдалося створити скрамбл:")[language]
        if (label != null) return "$label ${text.substringAfter(':').trim()}"
    }
    return text
}

@Composable
fun Text(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontStyle: FontStyle? = null,
    fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    textDecoration: TextDecoration? = null,
    textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    onTextLayout: (TextLayoutResult) -> Unit = {},
    style: TextStyle = LocalTextStyle.current
) {
    MaterialText(
        text = localize(text, LocalAppLanguage.current), modifier = modifier, color = color,
        fontSize = fontSize, fontStyle = fontStyle, fontWeight = fontWeight, fontFamily = fontFamily,
        letterSpacing = letterSpacing, textDecoration = textDecoration, textAlign = textAlign,
        lineHeight = lineHeight, overflow = overflow, softWrap = softWrap, maxLines = maxLines,
        minLines = minLines, onTextLayout = onTextLayout, style = style
    )
}

@Composable
fun Text(
    text: AnnotatedString,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontStyle: FontStyle? = null,
    fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    textDecoration: TextDecoration? = null,
    textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    inlineContent: Map<String, androidx.compose.foundation.text.InlineTextContent> = mapOf(),
    onTextLayout: (TextLayoutResult) -> Unit = {},
    style: TextStyle = LocalTextStyle.current
) {
    MaterialText(
        text = text, modifier = modifier, color = color, fontSize = fontSize, fontStyle = fontStyle,
        fontWeight = fontWeight, fontFamily = fontFamily, letterSpacing = letterSpacing,
        textDecoration = textDecoration, textAlign = textAlign, lineHeight = lineHeight,
        overflow = overflow, softWrap = softWrap, maxLines = maxLines, minLines = minLines,
        inlineContent = inlineContent, onTextLayout = onTextLayout, style = style
    )
}
