plugins {
 id("com.android.application")
 id("org.jetbrains.kotlin.android")
}
android {
 namespace = "ru.sakura.youtube"
 compileSdk = 35
 defaultConfig {
  applicationId = "ru.sakura.youtube.fresh"
  minSdk = 24
  targetSdk = 32
  versionCode = 5
  versionName = "1.2.0-alpha1"
 }
 compileOptions {
  sourceCompatibility = JavaVersion.VERSION_17
  targetCompatibility = JavaVersion.VERSION_17
 }
 dependencies {\n  implementation("com.github.singbox-libbox:libbox-android:1.14.10")\n }\n kotlinOptions {
  jvmTarget = "17"
 }
}
