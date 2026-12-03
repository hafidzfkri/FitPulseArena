import java.nio.file.FileVisitResult
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.SimpleFileVisitor
import java.nio.file.attribute.BasicFileAttributes
import java.nio.file.attribute.DosFileAttributeView
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.ksp)
}

val localProps = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) {
        file.inputStream().use { load(it) }
    }
}

project.findProperty("cliBuildDir")?.toString()?.takeIf { it.isNotBlank() }?.let { customDir ->
    layout.buildDirectory.set(file(customDir))
}

val isWindowsHost = System.getProperty("os.name").lowercase().contains("win")
if (isWindowsHost) {
    fun clearDosReadOnly(root: File) {
        if (!root.exists()) return
        runCatching {
            Files.walkFileTree(
                root.toPath(),
                object : SimpleFileVisitor<Path>() {
                    override fun preVisitDirectory(
                        dir: Path,
                        attrs: BasicFileAttributes
                    ): FileVisitResult {
                        runCatching {
                            Files.getFileAttributeView(
                                dir,
                                DosFileAttributeView::class.java
                            )?.setReadOnly(false)
                        }
                        return FileVisitResult.CONTINUE
                    }

                    override fun visitFile(
                        file: Path,
                        attrs: BasicFileAttributes
                    ): FileVisitResult {
                        runCatching {
                            Files.getFileAttributeView(
                                file,
                                DosFileAttributeView::class.java
                            )?.setReadOnly(false)
                        }
                        return FileVisitResult.CONTINUE
                    }
                }
            )
        }
    }

    val appBuildRoot = layout.buildDirectory.asFile.get()
    tasks.configureEach {
        if (name == "preBuild") {
            doFirst { clearDosReadOnly(appBuildRoot) }
        } else if (
            name.startsWith("merge") ||
            name.startsWith("package") ||
            name.startsWith("compile") ||
            name.startsWith("ksp")
        ) {
            doFirst {
                outputs.files.files.forEach { outFile -> clearDosReadOnly(outFile) }
            }
        }
    }
}

android {
    namespace = "com.example.fitpulsearena"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.fitpulsearena"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        manifestPlaceholders["MAPS_API_KEY"] = localProps.getProperty("MAPS_API_KEY", "")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        viewBinding = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    // Default Empty Views Activity dependencies
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)

    // UAS Curriculum dependencies (Fragment, RecyclerView, Room, Retrofit, Maps & GPS)
    implementation(libs.androidx.fragment.ktx)
    implementation(libs.androidx.recyclerview)
    implementation(libs.androidx.lifecycle.runtime.ktx)

    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp.logging)
    implementation(libs.kotlinx.coroutines.android)

    implementation(libs.play.services.maps)
    implementation(libs.play.services.location)

    // Default Empty Views Activity test & androidTest dependencies
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
