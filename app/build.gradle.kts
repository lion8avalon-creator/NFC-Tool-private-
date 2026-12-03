plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.google.devtools.ksp")
}

android {
    namespace = "com.lion8avalon.nfctool"
    compileSdk = 34

    // Номер збірки CI (GITHUB_RUN_NUMBER) — зростає автоматично з кожним пушем у main.
    // Використовується і як versionCode (щоб кожна нова збірка коректно оновлювала попередню),
    // і як "версія" для автооновлення — без ручного бампу.
    val ciBuildNumber = System.getenv("GITHUB_RUN_NUMBER")?.toIntOrNull() ?: 0
    val resolvedVersionCode = if (ciBuildNumber > 0) ciBuildNumber else 1

    // Щоб APK кожної нової збірки накатувався поверх попередньої (а не вимагав видалення
    // старої), усі збірки мають бути підписані ОДНИМ і тим самим ключем. За замовчуванням
    // Gradle генерує новий debug-ключ на кожній свіжій машині CI — тому підміняємо його
    // постійним ключем, збереженим у секреті CI (KEYSTORE_BASE64). Без цього секрета (локальна
    // збірка) усе падає назад на звичайний debug-підпис.
    val ciKeystorePath = System.getenv("KEYSTORE_PATH")

    signingConfigs {
        if (ciKeystorePath != null) {
            create("ci") {
                storeFile = file(ciKeystorePath)
                storePassword = System.getenv("KEYSTORE_PASSWORD") ?: ""
                keyAlias = System.getenv("KEY_ALIAS") ?: ""
                keyPassword = System.getenv("KEY_PASSWORD") ?: ""
            }
        }
    }

    defaultConfig {
        applicationId = "com.lion8avalon.nfctool"
        minSdk = 26
        targetSdk = 34
        versionCode = resolvedVersionCode
        versionName = "0.1.$resolvedVersionCode"

        buildConfigField("int", "BUILD_NUMBER", "$ciBuildNumber")

        // Токен для читання приватних релізів GitHub (секрет CI UPDATE_TOKEN), вбудовується лише
        // під час збірки в Actions — у коді репозиторію значення немає.
        val updateToken = System.getenv("UPDATE_TOKEN") ?: ""
        buildConfigField("String", "UPDATE_TOKEN", "\"$updateToken\"")
    }

    buildTypes {
        debug {
            if (ciKeystorePath != null) {
                signingConfig = signingConfigs.getByName("ci")
            }
        }
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            if (ciKeystorePath != null) {
                signingConfig = signingConfigs.getByName("ci")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.14"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.4")
    implementation("androidx.activity:activity-compose:1.9.1")

    implementation(platform("androidx.compose:compose-bom:2024.06.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.navigation:navigation-compose:2.7.7")
    implementation("androidx.compose.material:material-icons-extended")

    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")

    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    debugImplementation("androidx.compose.ui:ui-tooling")
}
