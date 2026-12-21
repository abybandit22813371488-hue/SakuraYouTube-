plugins {
 id("com.android.application")
 id("org.jetbrains.kotlin.android")
}
android {
 namespace = "ru.sakura.youtube"
 compileSdk = 35
 defaultConfig {
  applicationId = "ru.sakura.youtube"
  minSdk = 23
  targetSdk = 28
  versionCode = 2
  versionName = "1.0.1-alpha"
 }
 compileOptions {
  sourceCompatibility = JavaVersion.VERSION_17
  targetCompatibility = JavaVersion.VERSION_17
 }
 kotlinOptions {
  jvmTarget = "17"
 }
}
