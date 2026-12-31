import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.io.File

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

android {
    namespace = "io.github.kynaruniverse.kablamity"
    compileSdk = 36                      // H2

    defaultConfig {
        applicationId = "io.github.kynaruniverse.kablamity"   // permanent (1.1)
        minSdk = 33                                            // H2: the S20 FE is floor and ceiling
        targetSdk = 36
        versionCode = 5
        versionName = "0.0.5"
    }

    // BX-6: the stable debug keystore is committed BEFORE the first build.
    // Debug-only key in a private repo; passwords are not a security boundary (spec 2.4).
    val stableKeystore = rootProject.file("keystore/kablamity-debug.jks")
    if (stableKeystore.exists()) {
        signingConfigs.create("stableDebug") {
            storeFile = stableKeystore
            storePassword = "kablamity"
            keyAlias = "kablamity"
            keyPassword = "kablamity"
        }
    } else {
        logger.warn(
            "Kablamity: keystore/kablamity-debug.jks is missing. Run create-keystore and commit it (BX-6). " +
            "Falling back to default debug signing — do NOT install this APK as your daily build."
        )
    }

    buildTypes {
        getByName("debug") {
            isMinifyEnabled = false
            isShrinkResources = false
            buildConfigField("boolean", "DEBUG_TOOLS", "true")
        }
        getByName("release") {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            buildConfigField("boolean", "DEBUG_TOOLS", "false")   // debug tools compiled out (2.3)
        }
        create("benchmark") {
            initWith(getByName("release"))          // BX-1: release-like, R8 on, not debuggable
            applicationIdSuffix = ".bench"          // separate data (EC-128)
            versionNameSuffix = "-bench"
            buildConfigField("boolean", "DEBUG_TOOLS", "true")
            // profileable-by-shell comes from src/benchmark/AndroidManifest.xml
            // label "Kablamity Bench" comes from src/benchmark/res/values/strings.xml
        }
    }
    if (stableKeystore.exists()) {
        buildTypes.configureEach { signingConfig = signingConfigs.getByName("stableDebug") }
    }

// 2.3 rule 3: one debugtools source set shared by debug + benchmark; release has a no-op stub.
    sourceSets {
        getByName("debug") {
            java.srcDir("src/debugtools/java")
            res.srcDir("src/debugtools/res")
        }
        getByName("benchmark") {
            java.srcDir("src/debugtools/java")
            res.srcDir("src/debugtools/res")
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    packaging { resources.excludes += "/META-INF/{AL2.0,LGPL2.1}" }

    lint {
        // Phase 0 keeps CI lean; lintVital comes back for the V1 accessibility pass (DECISIONS D-013).
        checkReleaseBuilds = false
        abortOnError = false
    }
}

kotlin { compilerOptions { jvmTarget.set(JvmTarget.JVM_17) } }

base { archivesName.set("Kablamity") }   // outputs Kablamity-debug.apk / -benchmark.apk / -release.apk

dependencies {
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.material3)
    implementation(libs.compose.ui.tooling.preview)
    debugImplementation(libs.compose.ui.tooling)

    implementation(libs.core.ktx)
    implementation(libs.activity.compose)
    implementation(libs.splashscreen)
    implementation(libs.coroutines.android)

    // Wired now so R8 keep rules are verified on the first benchmark build (2.3 rule 2).
    implementation(libs.serialization.json)
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.work.runtime.ktx)
}

// H16: every shipped asset needs a manifest entry (source URL, author, licence, date).
// Session 0 ships no assets; the check activates the moment assets/ is non-empty (session 1).
tasks.register("checkAssetManifest") {
    doLast {
        val srcDir = file("src")
        val roots = listOf(
            "main/assets", "main/res/font", "main/res/drawable",
            "main/res/mipmap-anydpi-v26", "debugtools/res/drawable"
        )
        val files = roots.map { File(srcDir, it) }.filter { it.exists() }
            .flatMap { it.walkTopDown().filter { f -> f.isFile && f.name != "manifest.json" } }
        if (files.isEmpty()) return@doLast
        val manifest = File(srcDir, "main/assets/manifest.json")
        if (!manifest.exists()) throw GradleException("H16: assets exist but assets/manifest.json is missing")
        val root = groovy.json.JsonSlurper().parseText(manifest.readText()) as? Map<*, *>
            ?: throw GradleException("H16: manifest.json must be a JSON object")
        val entries = (root["assets"] as? List<*>).orEmpty().filterIsInstance<Map<*, *>>()
        val byPath = entries.associateBy { it["path"] as? String ?: "" }
        val required = listOf("sourceUrl", "author", "licence", "date")
        val problems = files.mapNotNull { f ->
            val rel = f.relativeTo(srcDir).invariantSeparatorsPath
            val entry = byPath[rel] ?: return@mapNotNull "missing manifest entry: $rel"
            val missing = required.filter { (entry[it] as? String).isNullOrBlank() }
            if (missing.isEmpty()) null else "$rel missing fields: ${missing.joinToString()}"
        }
        if (problems.isNotEmpty()) {
            throw GradleException("H16 asset manifest check failed:\n" + problems.joinToString("\n"))
        }
    }
}
tasks.named("preBuild") { dependsOn("checkAssetManifest") }