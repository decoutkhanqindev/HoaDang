#!/usr/bin/env bash
# Kiểm tra rule của CLAUDE.md và .claude/rules/ bằng grep. Chạy ở bất kỳ đâu: bash tools/check-rules.sh
# Mỗi rule phải ra 0 dòng. Rule vi phạm in ra các dòng sai kèm cách sửa; thoát mã 1 nếu có vi phạm.
# Thêm rule mới: một dòng `check "rule" "thay bằng gì" 'lệnh in ra các dòng vi phạm'` (dùng $SRC / $COMMON).
# Port từ tools/check-rules.sh của Aodamn, đổi đường dẫn sang nhiều module KMP.

cd "$(dirname "$0")/.." || exit 2

SRC=$(find . -type d \( -path "*/src/commonMain/kotlin" -o -path "*/src/androidMain/kotlin" -o -path "*/src/iosMain/kotlin" \
  -o -path "./androidApp/src/main/kotlin" -o -path "./androidApp/src/main/java" \) -not -path "*/build/*" 2>/dev/null | sort | tr '\n' ' ')
COMMON=$(find . -type d -path "*/src/commonMain/kotlin" -not -path "*/build/*" 2>/dev/null | sort | tr '\n' ' ')

if [ -z "$SRC" ]; then
  echo "[OK] Chưa có source Kotlin, bỏ qua"
  exit 0
fi

total=0
violations=0

check() {
  local out
  total=$((total + 1))
  out=$(eval "$3" 2>/dev/null)
  if [ -n "$out" ]; then
    violations=$((violations + 1))
    printf '[FAIL] %s\n       -> %s\n%s\n\n' "$1" "$2" "$(printf '%s\n' "$out" | sed 's/^/       /')"
  fi
}

# --- Quy trình review ---------------------------------------------------------------------------
check "build-log: perf / ANR không ghi rõ đã chạy skill, nợ hay không áp" \
  "ghi \"đã chạy skill\", \"chưa chạy (nợ, lý do)\" hoặc \"không áp (lý do theo bảng của CLAUDE.md)\"" \
  'grep -noE "[^.;|]*([Pp]erf|ANR|anr-audit)[^.;|]*" plans/build-log.md | grep -vE "đã chạy skill|chưa chạy|không áp"'

# --- Theme và UI -------------------------------------------------------------------------------
check "Hex / Color.White / Color.Black ngoài theme" \
  "màu theo tên trong core/designsystem/.../theme/Colors.kt" \
  'grep -rn "Color(0x\|Color\.White\|Color\.Black" $SRC --include="*.kt" | grep -v "core/designsystem/.*/theme/"'
check "RoundedCornerShape(...) ngoài theme" \
  "RoundedCornerShape16dp... trong Shapes.kt, hoặc CircleShape" \
  'grep -rn "RoundedCornerShape(" $SRC --include="*.kt" | grep -v "core/designsystem/.*/theme/"'
check "theme có file lạ" \
  "chỉ Theme / Colors / Typography / Shapes" \
  'find ./core/designsystem -path "*/theme/*" -name "*.kt" -not -path "*/build/*" | grep -vE "/theme/(Theme|Colors|Typography|Shapes)\.kt$"'
check "MaterialTheme.* ngoài theme" \
  "Colors / Typography / Shapes đọc thẳng" \
  'grep -rn "MaterialTheme\." $SRC --include="*.kt" | grep -v "core/designsystem/.*/theme/"'
check ".copy(alpha = ...) trên màu" \
  "biến thể <Màu>Alpha<NN> trong Colors.kt" \
  'grep -rn "\.copy(alpha" $SRC --include="*.kt" | grep -v "core/designsystem/.*/theme/\|/AppModifiers\.kt"'
check "Modifier.clickable ngoài AppModifiers" \
  "Modifier.onClick" \
  'grep -rnE "\.clickable[[:space:]]*[({]" $SRC --include="*.kt" | grep -v "/AppModifiers\.kt" | grep -v "GlanceModifier"'
check "Icons.* / ImageVector của Material" \
  "icon vector XML trong composeResources/drawable + painterResource(Res.drawable.x)" \
  'grep -rnE "Icons\.|material\.icons|imageVector =" $SRC --include="*.kt"'
check "Hộp thoại / sheet / nút của Material gọi thẳng" \
  "AppSheet / AppConfirmSheet, AppPrimaryButton / AppDangerButton / AppTextButton" \
  'grep -rnE "(^|[^A-Za-z.])(AlertDialog|BasicAlertDialog|ModalBottomSheet|Button|TextButton|OutlinedButton|FilledTonalButton|ElevatedButton|RadioButton|TimePicker)\(" $SRC --include="*.kt" | grep -v "core/designsystem/"'
check "TopAppBar / CenterAlignedTopAppBar gọi thẳng" \
  "AppTopBar; thanh trên của tab nằm trong MainNavDisplay" \
  'grep -rn "TopAppBar(" $SRC --include="*.kt" | grep -v "/AppTopBar\.kt\|/MainNavDisplay\.kt"'
check "Slider của Material gọi thẳng" \
  "AppSlider" \
  'grep -rnE "(^|[^A-Za-z])Slider\(" $SRC --include="*.kt" | grep -v "/AppSlider\.kt"'
check "Font variable (FontVariation)" \
  "font TTF tĩnh từng độ đậm" \
  'grep -rn "FontVariation\|variationSettings" $SRC --include="*.kt"'
check "Khoá hoặc chia cỡ chữ theo fontScale" \
  "sp theo cỡ chữ hệ thống; mức cỡ chữ trong app nhân fontScale ở Theme (shared-designsystem mục 1.2)" \
  'grep -rnE "fontScale[[:space:]]*=[[:space:]]*1(\.0+)?f?([^0-9.f]|$)|/[[:space:]]*[A-Za-z_.]*fontScale\b|\bfontScale[[:space:]]*/" $SRC --include="*.kt"'

# --- Component, tên và access --------------------------------------------------------------------
check "Composable dùng chung không có tiền tố App" \
  "AppXxx trong core/designsystem (trừ theme)" \
  'grep -rnE "^fun [A-Z]" ./core/designsystem --include="*.kt" | grep -v "/theme/\|fun App\|fun Modifier\.\|/build/\|Test/kotlin/"'
check "File component dùng chung không tên AppXxx.kt" \
  "đặt tên file AppXxx.kt" \
  'find ./core/designsystem -path "*/components/*" -name "*.kt" -not -name "App*.kt" -not -path "*/build/*"'
check "Composable / giá trị theme dùng internal" \
  "private hoặc public" \
  'grep -rnE "^internal (fun (<[^>]*> )?[A-Z][A-Za-z0-9_]*\(|val [A-Z][A-Za-z0-9_]*[ :])" $SRC --include="*.kt"'
check "ViewModel tự implement Tag" \
  "BaseViewModel đã implement Tag" \
  'grep -rn "\.Tag$\|, Tag\b\|: Tag\b" $SRC --include="*ViewModel.kt" | grep -v "/BaseViewModel\.kt"'
check "Intent / Effect đặt tên thì quá khứ" \
  "mẫu ở .claude/rules/presentation-mvi.md (PickerResult, ConfirmSetup...)" \
  'grep -rnE "data (object|class) [A-Za-z]+ed\b" $SRC --include="*Intent.kt" --include="*Effect.kt"'
check "expect / actual class" \
  "interface XxxManager ở commonMain + bản cài đặt theo nền tảng, nối bằng Koin" \
  'grep -rnE "^(expect|actual) (class|object|interface) " $SRC --include="*.kt" | grep -v ": RoomDatabaseConstructor<"'
check "ManagerImpl" \
  "Manager không nền tảng: 1 class XxxManager; Manager nền tảng: AndroidXxxManager / IosXxxManager" \
  'grep -rn "ManagerImpl" $SRC --include="*.kt"'

# --- MVI, Compose, Koin, Navigation ----------------------------------------------------------------
check "Koin / CompositionLocal tự viết trong Content" \
  "Koin chỉ ở Screen hoặc host; Content nhận giá trị qua tham số" \
  'grep -rn "koinInject\|koinViewModel\|staticCompositionLocalOf\|compositionLocalOf" $SRC --include="*Content.kt"'
check "collectAsState() / repeatOnLifecycle ngoài effect dùng chung" \
  "collectAsStateWithLifecycle() · LaunchedWithLifecycleEffect" \
  'grep -rn "collectAsState()\|repeatOnLifecycle" $SRC --include="*.kt" | grep -v "/LaunchedWithLifecycleEffect\.kt"'
check "State / UiModel dùng ImmutableList / @Immutable / @Stable" \
  "List thường, không chú thích (strong skipping; skill jetpack-compose-performance mục 1)" \
  'grep -rnE "Immutable(List|Set|Map)|persistent(List|Set|Map)Of|@Immutable|@Stable" $SRC --include="*State.kt" --include="*UiModel.kt"'
check "onGloballyPositioned" \
  "onPlaced / onLayoutRectChanged / onVisibilityChanged hoặc Layout tự viết (skill jetpack-compose-performance mục 2)" \
  'grep -rn "onGloballyPositioned" $SRC --include="*.kt"'
check "CompositingStrategy.ModulateAlpha (iOS bỏ qua alpha)" \
  "làm mờ bằng graphicsLayer { alpha = ... } mặc định (compose-ui.md mục Hiệu năng)" \
  'grep -rn "ModulateAlpha" --include="*.kt" . 2>/dev/null | grep -v "/build/"'
check "Modifier.composed" \
  "Modifier.Node + ModifierNodeElement (skill jetpack-compose-performance mục 7)" \
  'grep -rnE "Modifier\.composed|composed[[:space:]]*\{" $SRC --include="*.kt"'
check "backStack.add / backStack.remove..." \
  "backStack.navigateTo() / replaceLast() / navigateBack()" \
  'grep -rnE "[bB]ackStack\.(add|remove)" $SRC --include="*.kt"'
check "rememberNavBackStack không có SavedStateConfiguration" \
  "rememberNavBackStack(config, start) (iOS không có serialization bằng reflection)" \
  'grep -rn "rememberNavBackStack(" $SRC --include="*.kt" | grep -vi "config"'
check "Back đóng sheet ở App.kt bật bằng isBackEnabled" \
  "giữ NavigationBackHandler trong if (sheetHost.hasOpenSheet) để đăng ký lại mỗi lần mở sheet (navigation.md)" \
  'grep -n -A3 "NavigationBackHandler(" /dev/null $(find ./shared -path "*/commonMain/*" -name "App.kt" -not -path "*/build/*") | grep "isBackEnabled"'
check "LiveData / Hilt / navigation-compose" \
  "StateFlow · Koin · Navigation 3" \
  'grep -rn "LiveData\|dagger\.hilt\|navigation\.compose" $SRC --include="*.kt"'

# --- Coroutines, thời gian, log --------------------------------------------------------------------
check "GlobalScope / runBlocking / Thread.sleep" \
  "scope có lifecycle, delay" \
  'grep -rn "GlobalScope\|runBlocking\|Thread\.sleep" $SRC --include="*.kt"'
check "catch (CancellationException) tự viết" \
  "helper -Catching trong core/common (CoroutineExt.kt)" \
  'grep -rn "catch (.*: CancellationException)" $SRC --include="*.kt" | grep -v "/CoroutineExt\.kt"'
check ".collect { } thô" \
  "collectCatching(block = ..., catch = ...)" \
  'grep -rn "\.collect {" $SRC --include="*.kt"'
check ".collectLatest { } thô" \
  "collectLatestCatching(block = ..., catch = ...) (ngoại lệ: snapshotFlow trong AppModifiers)" \
  'grep -rn "\.collectLatest {" $SRC --include="*.kt" | grep -v "/AppModifiers\.kt"'
check "withContext(...) thô" \
  "withContextCatching(context = ..., block = ..., catch = ...)" \
  'grep -rn "withContext(" $SRC --include="*.kt" | grep -v "/CoroutineExt\.kt"'
check "launch(NonCancellable) (bị deprecate)" \
  "launchNonCancellable { } của core:common" \
  'grep -rn "launch(NonCancellable" $SRC --include="*.kt"'
check "Thời gian kiểu JVM trong commonMain" \
  "kotlinx-datetime (Clock, LocalDate), TimeSource.Monotonic" \
  'grep -rn "System\.currentTimeMillis\|java\.time\.\|java\.util\." $COMMON --include="*.kt"'
check "println / Log.* / Timber" \
  "logger Kermit gắn tag (Tag / LocalTag)" \
  'grep -rnE "println\(|Log\.[vdiwe]\(|Timber\." $SRC --include="*.kt"'

check "Gọi suspend trong tham số đặt tên của hàm Objective-C (iosMain)" \
  "tính getString / readBytes ra biến trước rồi mới gọi hàm Objective-C (rule platform.md mục Kotlin/Native)" \
  'grep -rnE "^[[:space:]]+[a-z][A-Za-z]* = .*(getString|readBytes)\(" $(find . -type d -path "*/src/iosMain/kotlin" -not -path "*/build/*") --include="*.kt"'

# --- Layer, module ---------------------------------------------------------------------------------
check "commonMain import API nền tảng" \
  "đưa sang androidMain / iosMain, nối bằng interface + Koin" \
  'grep -rnE "^import (android|java|platform)\." $COMMON --include="*.kt"'
check "core:domain import thư viện ngoài Kotlin thuần" \
  "domain chỉ Kotlin thuần, không import module khác ngoài core:common" \
  'grep -rnE "^import (androidx\.|org\.koin|io\.ktor|kotlinx\.serialization|[a-z0-9_.]+\.core\.(data|database|datastore|content|platform|ui|designsystem|navigation)\.)" ./core/domain --include="*.kt"'
check "core:platform có @Composable" \n  "core:platform chỉ đọc chuỗi và trả ImageBitmap, không vẽ UI (architecture.md)" \n  'grep -rn "@Composable" ./core/platform/src --include="*.kt"'
check "package calendar import phần khác của domain" \
  "âm lịch chỉ dùng thư viện chuẩn, kotlinx-datetime, core:common (calendar.md)" \
  'grep -rn "^import com\.decoutkhanqindev\.hoadang\.core\.domain\." ./core/domain/src/*/kotlin/com/decoutkhanqindev/hoadang/core/domain/calendar --include="*.kt" | grep -v "core\.domain\.calendar\."'
check "XxxSettingsRepository của domain lộ XxxPrefs" \
  "trả model domain tối thiểu, map từ XxxPrefs ở core:data (architecture.md)" \
  'grep -rn "Prefs\b" ./core/domain --include="*SettingsRepository.kt"'
check "feature import data / database / content / datastore" \
  "UseCase (nghiệp vụ, cả cài đặt) hoặc Manager (hạ tầng)" \
  'grep -rnE "^import [a-z0-9_.]+\.core\.(data|database|content|datastore)\." ./feature --include="*.kt"'
check "feature phụ thuộc feature khác hoặc core:data / database / content / datastore" \
  "phát Effect, Screen đẩy AppDestination; dữ liệu qua UseCase" \
  'grep -nHE "projects\.feature\.|\":feature:|projects\.core\.(data|database|content|datastore)\b|\":core:(data|database|content|datastore)\"" ./feature/*/build.gradle.kts build-logic/convention/src/main/kotlin/KmpFeatureConventionPlugin.kt'
check "feature tự dựng lưới / tra tháng âm lịch" \
  "lưới tháng, tra tháng âm qua UseCase (GetLunarMonthGridUseCase, ObserveMonthGridUseCase) (architecture.md)" \
  'grep -rnE "LunarCalendar\.(monthDays|lunarYearMonths|toLunar|lunarMonthContaining)" ./feature/*/src/commonMain --include="*.kt"'
check "ViewModel import Repository" \
  "UseCase hoặc Manager" \
  'grep -rn "import .*\.domain\.repository\.\|import .*RepositoryImpl$" $SRC --include="*ViewModel.kt"'
check "Key DataStore lẻ" \
  "mỗi cụm cài đặt 1 key JSON qua JsonPrefs trong DataStoreManager" \
  'grep -rn "booleanPreferencesKey\|intPreferencesKey\|longPreferencesKey\|floatPreferencesKey\|doublePreferencesKey\|stringSetPreferencesKey" $SRC --include="*.kt"'
check "Đọc một lần cài đặt từ StateFlow của DataStoreManager" \
  "dataStoreManager.currentXxx() (StateFlow có thể chưa nhận lần ghi vừa join)" \
  'grep -rn "dataStoreManager\.[a-zA-Z]*\.filterNotNull()\.first()" $SRC --include="*.kt"'
check "kotlinx-serialization ngoài chỗ cho phép" \
  "chỉ core:datastore, core:content, core:navigation, core:data (sao lưu) và shared" \
  'grep -rln "^import kotlinx\.serialization" $SRC --include="*.kt" | grep -vE "^\./(core/(datastore|content|navigation|data)|shared)/"'

# --- Gradle ----------------------------------------------------------------------------------------
check "Alias compose.xxx của Gradle plugin (deprecated)" \
  "libs.compose.xxx khai trong gradle/libs.versions.toml" \
  'find . -name "*.gradle.kts" -not -path "*/build/*" | xargs grep -nHE "(^|[^.A-Za-z])compose\.(runtime|foundation|ui|material3|material|components|materialIconsExtended)\b" 2>/dev/null | grep -v "libs\.compose"'
check "Version inline trong Gradle" \
  "version trong gradle/libs.versions.toml, dùng libs.xxx" \
  'find . -name "*.gradle.kts" -not -path "*/build/*" | xargs grep -nHE "\"[A-Za-z0-9_.-]+:[A-Za-z0-9_.-]+:[0-9][^\"]*\"" 2>/dev/null'

# --- Comment ---------------------------------------------------------------------------------------
check "Comment trong Kotlin / Swift / Gradle" \
  "xoá comment (chỉ thêm khi user yêu cầu), ngoại lệ // TODO: và các dòng // nối tiếp ngay dưới nó" \
  'find . \( -name "*.kt" -o -name "*.kts" -o -name "*.swift" \) -not -path "*/build/*" -not -path "./.git/*" -not -path "*/.gradle/*" | xargs awk "{ t = \$0; gsub(/\"([^\"\\\\]|\\\\.)*\"/, \"\", t) } t ~ /^[ \t]*\/\/[ \t]*TODO/ { todo = 1; next } todo && t ~ /^[ \t]*\/\// { next } { todo = 0 } t ~ /\/\/|\/\*/ { print FILENAME \":\" FNR \": \" \$0 }" 2>/dev/null; grep -n "#" gradle/libs.versions.toml 2>/dev/null'
check "Tên test có dấu phẩy trong commonTest / iosTest (Kotlin/Native không compile được)" \
  "đổi dấu phẩy trong tên hàm backtick thành and / then" \
  'grep -rnE "fun \`[^\`]*,[^\`]*\`" --include="*.kt" . 2>/dev/null | grep -E "/src/(commonTest|iosTest)/" | grep -v "/build/"'
check "File IDE / build / secret đang stage" \
  "bỏ .idea, build, local.properties, xcuserdata và artifact tạm khỏi commit" \
  'git diff --cached --name-only 2>/dev/null | grep -E "^\.idea/|(^|/)build/|local\.properties$|xcuserdata/|\.xcuserstate$"'

if [ "$violations" -eq 0 ]; then
  echo "[OK] $total rule, 0 vi phạm"
else
  echo "[FAIL] $violations/$total rule bị vi phạm"
  exit 1
fi
