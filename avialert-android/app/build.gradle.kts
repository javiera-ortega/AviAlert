import java.io.FileInputStream
import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.google.dagger.hilt.android")
    id("com.google.devtools.ksp")
    jacoco
}

// ---------- Firma del APK release ----------
// Los datos de la llave (.jks) se leen desde keystore.properties (en la raiz del proyecto).
val keystorePropertiesFile = rootProject.file("keystore.properties")
val keystoreProperties = Properties().apply {
    if (keystorePropertiesFile.exists()) load(FileInputStream(keystorePropertiesFile))
}

// URL de los microservicios. 10.0.2.2 = "localhost" del PC visto desde el emulador.
// Para un celular fisico, cambia estos valores en gradle.properties por la IP de tu PC.
val msGalponesUrl = (project.findProperty("avialert.msGalponesUrl") as String?) ?: "http://10.0.2.2:8081/"
val msAlertasUrl = (project.findProperty("avialert.msAlertasUrl") as String?) ?: "http://10.0.2.2:8082/"
val msUsuariosUrl = (project.findProperty("avialert.msUsuariosUrl") as String?) ?: "http://10.0.2.2:8083/"

android {
    // El analisis de lint no debe bloquear la generacion del APK firmado
    lint {
        checkReleaseBuilds = false
        abortOnError = false
    }
    namespace = "com.avialert"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.avialert"
        minSdk = 24
        targetSdk = 34
        versionCode = 4
        versionName = "4.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField("String", "MS_GALPONES_URL", "\"$msGalponesUrl\"")
        buildConfigField("String", "MS_ALERTAS_URL", "\"$msAlertasUrl\"")
        buildConfigField("String", "MS_USUARIOS_URL", "\"$msUsuariosUrl\"")
        buildConfigField("String", "OPEN_METEO_URL", "\"https://api.open-meteo.com/\"")
    }

    signingConfigs {
        create("release") {
            if (keystorePropertiesFile.exists()) {
                storeFile = rootProject.file(keystoreProperties["storeFile"] as String)
                storePassword = keystoreProperties["storePassword"] as String
                keyAlias = keystoreProperties["keyAlias"] as String
                keyPassword = keystoreProperties["keyPassword"] as String
            }
        }
    }

    buildTypes {
        debug {
            // Genera el archivo .exec que usa Jacoco para medir la cobertura de las pruebas
            enableUnitTestCoverage = true
        }
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.getByName("release")
        }
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
        unitTests.all {
            // Evita el aviso de Java 21 cuando MockK carga su agente
            it.jvmArgs("-XX:+EnableDynamicAgentLoading")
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
    // Core / Compose
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.4")
    implementation("androidx.activity:activity-compose:1.9.1")
    implementation(platform("androidx.compose:compose-bom:2024.06.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.navigation:navigation-compose:2.7.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.4")

    // Hilt (inyeccion de dependencias)
    implementation("com.google.dagger:hilt-android:2.51.1")
    ksp("com.google.dagger:hilt-compiler:2.51.1")
    implementation("androidx.hilt:hilt-navigation-compose:1.2.0")

    // Room (persistencia local)
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")

    // Recurso nativo: ubicacion (FusedLocation) + carga de imagenes de la camara
    implementation("com.google.android.gms:play-services-location:21.3.0")
    implementation("io.coil-kt:coil-compose:2.6.0")

    // Red: Retrofit (microservicios propios + API externa Open-Meteo)
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // Tareas en segundo plano: revisa los galpones cada 15 min y envia notificaciones
    implementation("androidx.work:work-runtime-ktx:2.9.1")

    // Testing
    testImplementation("junit:junit:4.13.2")
    testImplementation("io.mockk:mockk:1.13.12")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.8.1")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation(platform("androidx.compose:compose-bom:2024.06.00"))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")

    debugImplementation("androidx.compose.ui:ui-tooling")
}

// ---------- Cobertura de pruebas (Jacoco) ----------
// Ejecutar:  ./gradlew jacocoTestReport
// Reporte:   app/build/reports/jacoco/jacocoTestReport/html/index.html
// Se mide la LOGICA (ViewModels, repositorios, mappers y dominio), no las pantallas Compose.
tasks.register<JacocoReport>("jacocoTestReport") {
    dependsOn("testDebugUnitTest")
    group = "verification"
    description = "Reporte de cobertura de las pruebas unitarias de la logica"

    reports {
        html.required.set(true)
        xml.required.set(true)
    }

    val incluidos = listOf(
        "**/presentation/**/*ViewModel.class",
        "**/presentation/**/*ViewModel\$*.class",
        "**/data/repository/**",
        "**/data/remote/mapper/**",
        "**/domain/validation/**",
        "**/domain/model/EstadoGalpon*",
        "**/domain/model/Rol*",
        "**/domain/model/Permiso*",
        "**/domain/model/Usuario*",
        "**/domain/error/**",
        "**/data/remote/error/**",
        "**/domain/model/DescripcionClima*",
        "**/domain/reporte/**",
        "**/domain/notificacion/**"
    )
    val excluidos = listOf(
        "**/R.class", "**/R\$*.class", "**/BuildConfig.*", "**/Manifest*.*",
        "**/*_Factory*", "**/*_HiltModules*", "**/Hilt_*", "**/*_MembersInjector*"
    )

    classDirectories.setFrom(
        fileTree(layout.buildDirectory.dir("tmp/kotlin-classes/debug")) {
            include(incluidos)
            exclude(excluidos)
        }
    )
    sourceDirectories.setFrom(files("src/main/java"))
    executionData.setFrom(
        fileTree(layout.buildDirectory) {
            include("outputs/unit_test_code_coverage/debugUnitTest/*.exec")
        }
    )
}
// Al terminar las pruebas unitarias se genera solo el reporte de cobertura
tasks.matching { it.name == "testDebugUnitTest" }.configureEach {
    finalizedBy("jacocoTestReport")
}
