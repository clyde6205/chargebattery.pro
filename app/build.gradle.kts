plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android {
 namespace = "pro.chargebattery.app"
 compileSdk = 35
 defaultConfig { applicationId = "pro.chargebattery.app"; minSdk = 24; targetSdk = 35; versionCode = 100; versionName = "1.0.0"; testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner" }
 buildTypes { release { isMinifyEnabled = true; proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro") }; debug { applicationIdSuffix = ".debug" } }
 compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
 kotlinOptions { jvmTarget = "17" }
}
dependencies {
 implementation("androidx.core:core-ktx:1.15.0")
 implementation("com.android.billingclient:billing-ktx:7.1.1")
 implementation("com.google.zxing:core:3.5.3")
 testImplementation("junit:junit:4.13.2")
}
