plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
    id("kotlinx-serialization")
    id("kotlin-parcelize")
    id("dagger.hilt.android.plugin")
    alias(libs.plugins.kapt)
    alias(libs.plugins.ksp)
    alias(libs.plugins.compose.compiler)
}

kapt {
    correctErrorTypes = true
    includeCompileClasspath = true
    arguments {
        arg("AROUTER_MODULE_NAME", project.name)
        arg("kapt.js.register.module.name", project.name)
    }
}

android {
    namespace = "com.sisyphe.framework"

    compileSdk = rootProject.ext["compileSdk"] as Int

    resourcePrefix = "lib_framework_"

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

    sourceSets["main"].apply {
        kotlin.srcDirs("src/main/compose")
    }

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
        abortOnError = false
    }
    namespace = "com.sisyphe.framework"
}

dependencies {
    api(fileTree("libs"))
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.cardview)
    api(libs.coordinatorlayout)

    implementation(libs.compose.ui)
    implementation(libs.compose.runtime)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.activity.compose)
    implementation(libs.constraintlayout.compose)
    implementation(libs.compose.material3)
    debugImplementation(libs.compose.ui.tooling)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.compose.runtime.livedata)

    implementation(libs.kotlin.stdlib)
    implementation(libs.kotlin.reflect)
    implementation(libs.coroutines.jdk8)
    implementation(libs.coroutines.android)
    implementation(libs.serialization)

    implementation(libs.core.ktx)
    implementation(libs.activity.ktx)
    implementation(libs.fragment.ktx)

    implementation(libs.viewmodel.ktx)
    implementation(libs.constraintlayout)

    implementation(libs.multidex)

    implementation(libs.livedata.ktx)

    implementation(libs.arouter)
    kapt(libs.arouter.compiler)

    implementation(libs.hilt)
    kapt(libs.hilt.compiler)

    implementation(libs.totoro)
    kapt(libs.totoro.compiler)

    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)

    implementation(libs.eventbus)

    implementation(project(":gaea"))

    api(libs.web.view)

    implementation(libs.js.register)
    kapt(libs.js.compiler)

    api("com.github.hackware1993:MagicIndicator:1.7.0")
    api("com.makeramen:roundedimageview:2.3.0")
    api("com.ms:Banner-androidx:2.3.20")
    api(libs.refresh.vertical)
    api(libs.horizontal.refresh.layout)
    api("com.hyman:flowlayout-lib:1.1.2")

    api("com.tencent.mm.opensdk:wechat-sdk-android:6.8.30")

    api("com.github.bumptech.glide:glide:4.16.0")
    kapt("com.github.bumptech.glide:compiler:4.16.0")

    kapt("android.arch.lifecycle:compiler:1.1.1")

    api("jp.wasabeef:glide-transformations:4.3.0")
    api("com.github.florent37:glidepalette:2.1.2")

    api(libs.ucksiege.pictureselector)
    api(libs.ucksiege.compress)
    api(libs.ucksiege.ucrop)
    api(libs.ucksiege.camerax)

    api("rouchuan.viewpagerlayoutmanager:viewpagerlayoutmanager:2.0.22")
    implementation("com.king.zxing:zxing-lite:2.0.3")

    api(libs.coil.compose)
    api(libs.coil.okhttp)
    api(libs.coil.gif)

    api(libs.lottie)
    api(libs.lottie.compose)

    //SVGA动画加载
    api("com.github.yyued:SVGAPlayer-Android:2.6.1")

    //高德相关
    api(libs.amap.xdmap)
    api(libs.amap.search)

    implementation("com.github.warkiz.widget:indicatorseekbar:2.1.2")

    api(libs.dkplayer.java)
    api(libs.dkplayer.ui)
    api(libs.dkplayer.ijk)
    api(libs.dkplayer.cache)

    api(libs.media3.exoplayer)
    api(libs.media3.exoplayer.dash)
    api(libs.media3.ui)
    api(libs.media3.common)
    api(libs.media3.session)

    // 布局阴影
    api("com.github.lihangleo2:ShadowLayout:3.4.0")
    api("com.github.xiaohaibin:XBanner:androidx_v1.2.8")
    api("io.github.sinaweibosdk:core:13.10.5@aar")

    // 实现流式布局
    api("com.google.android.flexbox:flexbox:3.0.0")
    api("com.haibin:calendarview:3.7.1")

    // TinyPinyin核心包，约80KB
    api("com.github.promeg:tinypinyin:2.0.3")
    api("com.github.promeg:tinypinyin-lexicons-android-cncity:2.0.3")
    // emoji库,用于过滤emoji表情
    api("com.vdurmont:emoji-java:5.1.1")

    api(libs.geetest.oneLogin)
    api(libs.geetest.sensebot)

    implementation("com.github.stfalcon:multiimageview:0.1")
    implementation("com.wang.avi:library:2.1.3")
    implementation("cn.dreamtobe.kpswitch:library:1.6.2")

    implementation("androidx.lifecycle:lifecycle-extensions:2.2.0")

    /*骨架屏*/
    api("com.ethanhua:skeleton:1.1.2")

    api("com.sobot.chat:sobotsupport-glidev4:3.1") {
        exclude(group = "com.sobot.chat", module = "sobotsdk-imageloader")
    }

    /*蒙层高斯模糊（可以将蒙层下的控件高斯模糊处理）*/
    api("com.github.Dimezis:BlurView:version-2.0.4")
    api("com.eightbitlab:supportrenderscriptblur:1.0.2")
    api("com.github.centerzx:ShapeBlurView:1.0.5")

    //翻页效果
    api("com.github.FantasticPornTaiQiang:PTQFlipper:1.1.0")

    api("com.sisyphe:blur:0.0.1-20240115.040533-1")

    api("io.github.loren-moon:composesmartrefresh:2.1.0")

    api(libs.lego)

    api(libs.sensors) {
        exclude(group = "com.amap.api", module = "*")
    }

//    api(libs.compose.cloudy)

    implementation(libs.troy)

//    api ("com.alexstyl.swipeablecard:swipeablecard:0.1.0")
}