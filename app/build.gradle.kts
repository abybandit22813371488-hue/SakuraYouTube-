plugins {
 id("com.android.application")
 id("org.jetbrains.kotlin.android")
}
android {
 namespace = "ru.sakura.youtube"
 compileSdk = 35
 defaultConfig {
  applicationId = "ru.sakura.youtube.fresh"
  minSdk = 23
  targetSdk = 32
  versionCode = 3
  versionName = "1.0.2-test"
 }
 compileOptions {
  sourceCompatibility = JavaVersion.VERSION_17
  targetCompatibility = JavaVersion.VERSION_17
 }
 kotlinOptions {
  jvmTarget = "17"
 }
}
