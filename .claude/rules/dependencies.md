---
paths:
  - "**/*.gradle.kts"
  - "gradle/libs.versions.toml"
  - "gradle.properties"
  - "build-logic/**"
---

# Thư viện và Gradle

- Version ở `gradle/libs.versions.toml` (alias kebab-case, dùng `libs.xxx`), không inline version. Không dùng alias
  `compose.xxx` của Gradle plugin Compose Multiplatform (đã deprecated): khai tọa độ thư viện trong catalog.
- Thư viện mới phải có lý do và hỏi trước; ưu tiên thư viện chính chủ (JetBrains, AndroidX), có bản KMP; không thêm thư
  viện trùng chức năng. Không comment trong catalog.
- Bộ ba Kotlin / AGP / Gradle phải nằm trong bảng tương thích của Kotlin (`docs/tech-design.md` mục 2); nâng một thứ thì
  kiểm lại bảng.
- AGP 9: module KMP dùng `com.android.kotlin.multiplatform.library` với khối `android { }` (không `androidLibrary { }`),
  không dùng `com.android.library`; điểm vào Android là module `androidApp` riêng (`com.android.application`).
- Module dùng convention plugin trong `build-logic`; cấu hình chung (compileSdk, minSdk, JVM 17, target iOS) chỉ khai ở
  convention plugin, không lặp trong từng module.
- Target iOS: `iosArm64`, `iosSimulatorArm64`. Framework iOS chỉ xuất từ `shared`.
- Room 3 cần KSP cho từng target (`kspAndroid`, `kspIosArm64`, `kspIosSimulatorArm64`).
- Dependency theo source set: thư viện đa nền tảng ở `commonMain`; thư viện chỉ Android ở `androidMain` / `androidApp`;
  engine Ktor theo nền tảng (OkHttp cho Android, Darwin cho iOS).
- Secret / id theo môi trường để ở `local.properties` (gitignore), không commit.
