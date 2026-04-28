plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
    id("kotlinx-serialization")
    id("kotlin-parcelize")
    id("dagger.hilt.android.plugin")
    alias(libs.plugins.kapt)
    alias(libs.plugins.ksp)
    alias(libs.plugins.room)
    alias(libs.plugins.compose.compiler)
}

kapt {
    correctErrorTypes = true
    includeCompileClasspath = true
    arguments {
        arg("AROUTER_MODULE_NAME", project.name)
    }
}

android {
    compileSdk = rootProject.ext["compileSdk"] as Int

    resourcePrefix = "lib_gaea_"

    defaultConfig {
        minSdk = rootProject.ext["minSdk"] as Int

        vectorDrawables {
            useSupportLibrary = true
        }
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    kotlin {
        jvmToolchain(17)
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    sourceSets["main"].kotlin.srcDirs("src/main/kotlinX", "src/main/apt")

    buildFeatures {
        viewBinding = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
            excludes += "META-INF/**"
            excludes += "javax/annotation/**"
        }
        jniLibs {
            excludes += "META-INF/**"
            excludes += "javax/annotation/**"
        }
    }
    lint {
        checkDependencies = true
        abortOnError = true
    }
    namespace = "com.sisyphe.gaea"
    room {
        schemaDirectory("${layout.buildDirectory.get().asFile.absolutePath}/schemas")
    }
}

//tasks.register("generateBuildInfo") {
//    doLast {
//        // 定义保存Build信息的文件路径
//        val buildInfoFile = file(project.projectDir.absolutePath + "/src/main/assets/build_info.properties")
//        // 确保assets目录存在
//        buildInfoFile.parentFile.mkdirs()
//
//        // 执行Git命令获取当前分支名称
//        val stream = ByteArrayOutputStream()
//
//        exec {
//            commandLine = listOf("git", "rev-parse", "--abbrev-ref", "HEAD")
//            standardOutput = stream
//        }
//        val branchName = stream.toString().trim()
//        stream.reset()
//
//        val latestTag = stream.toString().trim()
//        stream.reset()
//
//        // 执行Git命令获取最新的5条提交信息,不需要MD5值,不要merge commit
//        exec {
//            commandLine = listOf("git", "log", "--pretty=format:%s", "-10", "--no-merges")
//            standardOutput = stream
//        }
//
//        val commitLogs = stream.toString().trim()
//        stream.reset()
//
//        // 执行Git命令获取还没提交的本地修改
//        exec {
//            commandLine = listOf("git", "status", "--porcelain")
//            standardOutput = stream
//        }
//
//        val uncommittedChanges = stream.toString().trim()
//
//        // 获取此次编译开始时间，格式为2024.07.05 10:36
//        val buildTime = SimpleDateFormat("yyyy.MM.dd HH:mm", Locale.getDefault()).format(Date())
//
//        // 获取Android Studio版本，gradle版本，jvm版本
//        val androidStudioVersion = System.getenv("ANDROID_STUDIO_VERSION") ?: System.getProperty("idea.version") ?: "Unknown"
//        val gradleVersion = project.gradle.gradleVersion
//        val jvmVersion = System.getProperty("java.version")
//
//        // 获取电脑名称和系统版本，区分mac和windows
//        val osName = System.getProperty("os.name")
//        val osVersion = System.getProperty("os.version")
//        val computerName = if (osName.startsWith("Mac")) {
//            System.getProperty("user.name")
//        } else {
//            System.getenv("COMPUTERNAME")
//        }
//
//        // 将获取的信息写入文件,转义换行，空格等特殊字符
//        buildInfoFile.writeText(
//            """
//            branchName=${branchName.replace("\n", "\\n")}
//            latestTag=${latestTag.replace("\n", "\\n")}
//            commitLogs=${commitLogs.replace("\n", "\\n")}
//            uncommittedChanges=${uncommittedChanges.replace("\n", "\\n")}
//            buildTime=${buildTime.replace("\n", "\\n")}
//            androidStudioVersion=${androidStudioVersion.replace("\n", "\\n")}
//            gradleVersion=${gradleVersion.replace("\n", "\\n")}
//            jvmVersion=${jvmVersion.replace("\n", "\\n")}
//            osName=${osName.replace("\n", "\\n")}
//            osVersion=${osVersion.replace("\n", "\\n")}
//            computerName=${computerName.replace("\n", "\\n")}
//        """.trimIndent(),
//        )
//
//        println("BuildInfo: $branchName, $latestTag, $commitLogs, $uncommittedChanges")
//    }
//}
//
//// preBuild任务前执行generateBuildInfo任务
//tasks.named("preBuild") {
//    dependsOn("generateBuildInfo")
//}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.cardview)
    implementation(libs.palette)

    implementation(libs.kotlin.stdlib)
    implementation(libs.kotlin.reflect)
    implementation(libs.coroutines.jdk8)
    implementation(libs.coroutines.android)
    implementation(libs.serialization)

    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)

    implementation(libs.viewmodel.ktx)
    api(libs.compose.runtime.livedata)

    implementation(libs.core.ktx)
    implementation(libs.constraintlayout)

    implementation(libs.multidex)

    implementation(libs.arouter)
    kapt(libs.arouter.compiler)

    implementation(libs.hilt)
    kapt(libs.hilt.compiler)

    api(libs.gaea)
    kapt(libs.gaea.compiler)

    implementation(libs.eventbus)

    api(libs.okhttp)
    api(libs.okhttp.logging)
    api(libs.retrofit)
    implementation(libs.retrofit.serialization)
    implementation("com.localebro:okhttpprofiler:1.0.8")

    /* POJO侵入，尽快去除 */
    api("com.github.CymChad:BaseRecyclerViewAdapterHelper:2.9.44")

    debugImplementation("com.github.chuckerteam.chucker:library:4.0.0")
    releaseImplementation("com.github.chuckerteam.chucker:library-no-op:4.0.0")

    api("com.king.zxing:zxing-lite:2.0.3")

    api("com.geyifeng.immersionbar:immersionbar:3.2.2")

    api("io.supercharge:shimmerlayout:2.1.0")

    api("com.sisyphe:doraemon:3.0.1-20230427.035313-3")
    api(libs.sisyphe.doraemon)

    api(libs.poseidon)

    implementation(libs.troy)

    implementation(libs.compose.material3)
    implementation(libs.compose.foundation)
    implementation(libs.google.accompanist)
    implementation(libs.compose.ui)
    implementation(libs.compose.runtime)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.compose.runtime.livedata)
    implementation(libs.constraintlayout.compose)
    implementation(libs.activity.compose)
    implementation(libs.compose.ui.graphics)

    debugImplementation(libs.process.phoenix)
}