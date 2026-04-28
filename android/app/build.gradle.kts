import com.android.build.gradle.internal.api.ApkVariantOutputImpl
import groovy.lang.Closure
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("kotlinx-serialization")
    id("kotlin-parcelize")
    id("dagger.hilt.android.plugin")
    id("com.sensorsdata.analytics.android")
    id("com.github.ben-manes.versions")
    id("com.facebook.react")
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

hilt {
    enableAggregatingTask = false
    enableExperimentalClasspathAggregation = true
}

android {
    compileSdk = rootProject.ext["compileSdk"] as Int

    defaultConfig {
        applicationId = "com.sisyphe.mobile"
        minSdk = rootProject.ext["minSdk"] as Int
        targetSdk = rootProject.ext["targetSdk"] as Int

        versionCode = 135
        versionName = "2.12.1"

        multiDexEnabled = false

        renderscriptTargetApi = rootProject.ext["minSdk"] as Int
        renderscriptSupportModeEnabled = true

        ndk {
            abiFilters.add("arm64-v8a")
        }

        splits {
            abi {
                reset()
                include("arm64-v8a")
                isUniversalApk = true
            }
        }

        vectorDrawables {
            useSupportLibrary = true
        }

        javaCompileOptions {
            annotationProcessorOptions {
                arguments["room.schemaLocation"] = "${layout.buildDirectory.get().asFile.absolutePath}/schemas"
                arguments["room.incremental"] = "true"
                arguments["room.expandProjection"] = "true"
            }
        }
    }

    signingConfigs {
        create("sisyphe") {
            keyAlias = "Consumer"
            keyPassword = "Sisyphe"
            storeFile = project.file("sisyphe-signature.jks")
            storePassword = "Sisyphe"

            enableV1Signing = false
            enableV2Signing = true
            enableV3Signing = true
            enableV4Signing = true
        }
    }

    buildTypes {
        getByName("debug") {
            isMinifyEnabled = false
            isShrinkResources = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.getByName("sisyphe")

            manifestPlaceholders["GETUI_APPID"] = "nHfo7rWjPY7UHVt1KdWdy3"
            manifestPlaceholders["HUAWEI_APP_ID"] = "102010651"
            manifestPlaceholders["HONOR_APP_ID"] = "220552454"
            manifestPlaceholders["XIAOMI_APP_ID"] = "2882303761518360484"
            manifestPlaceholders["XIAOMI_APP_KEY"] = "5981836069484"
            manifestPlaceholders["OPPO_APP_KEY"] = "df4460068a3c44a49f186c37787c438f"
            manifestPlaceholders["OPPO_APP_SECRET"] = "31eba1c7eb7c49109509f8c395f645bd"
            manifestPlaceholders["VIVO_APP_ID"] = "103872527"
            manifestPlaceholders["VIVO_APP_KEY"] = "d2d114179a582eb1125900b80d074e6c"
            manifestPlaceholders["MEIZU_APP_ID"] = "146539"
            manifestPlaceholders["MEIZU_APP_KEY"] = "99ef854e76ae47dab2b64325eb1c3db0"

            android.applicationVariants.all {
                outputs.all {
                    if (this is ApkVariantOutputImpl) {
                        outputFileName = "sisyphe_app-${versionName}-${name}.apk"
                    }
                }
            }

            resValue("string", "growingio_project_id", "80212e28155c17ad")
            resValue("string", "growingio_url_scheme", "growing.2636900fc4b5a187")
        }
        getByName("release") {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.getByName("sisyphe")

            manifestPlaceholders["GETUI_APPID"] = "tzkWw7tCgwAbKnFz2KSxQ4"
            manifestPlaceholders["HUAWEI_APP_ID"] = "102010651"
            manifestPlaceholders["HONOR_APP_ID"] = "220552454"
            manifestPlaceholders["XIAOMI_APP_ID"] = "2882303761518360484"
            manifestPlaceholders["XIAOMI_APP_KEY"] = "5981836069484"
            manifestPlaceholders["OPPO_APP_KEY"] = "df4460068a3c44a49f186c37787c438f"
            manifestPlaceholders["OPPO_APP_SECRET"] = "31eba1c7eb7c49109509f8c395f645bd"
            manifestPlaceholders["VIVO_APP_ID"] = "103872527"
            manifestPlaceholders["VIVO_APP_KEY"] = "d2d114179a582eb1125900b80d074e6c"
            manifestPlaceholders["MEIZU_APP_ID"] = "146539"
            manifestPlaceholders["MEIZU_APP_KEY"] = "99ef854e76ae47dab2b64325eb1c3db0"

            val timeStamp = SimpleDateFormat("yyyyMMddHHmm", Locale.getDefault()).format(Date())

            android.applicationVariants.all {
                outputs.all {
                    if (this is ApkVariantOutputImpl) {
                        outputFileName = "sisyphe_${versionName}_${versionCode}_${timeStamp}_${name.replace("-", "_")}.apk"
                    }
                }
            }

            resValue("string", "growingio_project_id", "98a6e03ef8919b8a")
            resValue("string", "growingio_url_scheme", "growing.1bfd936b2f561148")
        }
    }

    flavorDimensions += listOf("abi")

    productFlavors {
        create("arm64") {
            dimension = "abi"
            ndk {
                abiFilters.add("arm64-v8a")
            }
            splits {
                abi {
                    reset()
                    include("arm64-v8a")
                    isUniversalApk = true
                }
            }
        }
        create("arm32") {
            dimension = "abi"
            ndk {
                abiFilters.add("armeabi-v7a")
            }
            splits {
                abi {
                    reset()
                    include("armeabi-v7a")
                    isUniversalApk = true
                }
            }
        }
    }

    kotlin {
        jvmToolchain(17)
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    sourceSets["main"].apply {
        kotlin.srcDirs(
            "src/main/compose",
            "src/main/reactNative",
        )
    }

    sourceSets["main"].apply {
        kotlin.srcDirs("src/main/compose")
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        viewBinding = true
        buildConfig = true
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
            useLegacyPackaging = true
        }
    }
    lint {
        checkDependencies = true
        abortOnError = false
        disable += "GoogleAppIndexingWarning"

        ignoreWarnings = true
        quiet = true
    }
    namespace = "com.sisyphe.mobile"
}

sensorsAnalytics {
    exclude = mutableListOf()
}

dependencies {
    implementation(files("src/libs/nuisdk-release.aar"))
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.cardview)
    implementation(libs.kotlin.stdlib)
    implementation(libs.kotlin.reflect)

    implementation(libs.coroutines.jdk8)
    implementation(libs.coroutines.android)
    implementation(libs.serialization)

    implementation(libs.core.ktx)
    implementation(libs.activity.ktx)
    implementation(libs.fragment.ktx)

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
    debugImplementation(libs.compose.ui.tooling)

    implementation(libs.constraintlayout)
    implementation(libs.viewmodel.ktx)

    implementation(libs.multidex)

    implementation(libs.arouter)
    kapt(libs.arouter.compiler)

    api(libs.totoro)
    kapt(libs.totoro.compiler)

    implementation(libs.alipay)
    implementation(libs.aliyun)

    implementation(libs.hilt)
    kapt(libs.hilt.compiler)

    implementation(libs.eventbus)

    implementation(project(":framework"))
    implementation(project(":gaea"))

    implementation(libs.getui)
    implementation(libs.getui.oneid)
    implementation(libs.getui.core)
    implementation(libs.huawei.hms)
    implementation(libs.getui.huawei)
    implementation(libs.getui.honor)
    implementation(libs.honor.mcs)
    implementation(libs.getui.xiaomi)
    implementation(libs.getui.meizu) {
        exclude(group = "com.meizu.flyme.internet", module = "push-internal")
    }
    implementation(libs.getui.vivo)
    implementation(libs.getui.oppo)
    implementation(libs.getui.other)

    implementation("me.immortalz:transitionhelper:1.0.6")
    implementation("com.github.bigmanLau:CardviewFix:1.0.3")
    implementation("com.github.mthli:Slice:v1.3")
    implementation("com.yinglan.shadowimageview:shadowimageview:1.0.4")

    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    implementation(libs.compose.markdown)
    ksp(libs.room.compiler)

    kapt(libs.totoro.compiler)

    implementation(libs.troy)

    implementation(libs.js.register)
    kapt(libs.js.compiler)

    implementation("com.facebook.react:react-android")
    implementation("com.facebook.react:hermes-android")

    implementation("androidx.compose.foundation:foundation:1.6.8")
    implementation("androidx.navigation:navigation-compose:2.7.7")

    implementation(libs.bugly)
//    implementation(libs.bugly.pro)

    implementation("io.github.ltttttttttttt:ComposeViews:1.6.11.4")

    /* 来自子模块 */
    implementation("com.haibin:calendarview:3.7.1")
    implementation("com.github.donkingliang:ConsecutiveScroller:4.6.4")
    implementation("com.github.warkiz.widget:indicatorseekbar:2.1.2")
    implementation("com.github.jakhongirmadaminov:glassmorphic-composables:0.0.7")
    implementation("com.chinaums.pppay:qmf-ppplugin-android:3.1.6@aar")
    implementation("com.unionpay:UPPayAssistEx:1.0.0")
    /* 来自子模块 */

//    debugImplementation("io.github.didi.dokit:dokitx:3.7.11")
//    debugImplementation("io.github.didi.dokit:dokitx-ft:3.7.11")
//    debugImplementation("io.github.didi.dokit:dokitx-mc:3.7.11")
//    releaseImplementation("io.github.didi.dokit:dokitx-no-op:3.7.11")
}

apply(file("../../node_modules/@react-native-community/cli-platform-android/native_modules.gradle"))
val applyNativeModulesAppBuildGradle: Closure<Any> = extra.get("applyNativeModulesAppBuildGradle") as Closure<Any>
applyNativeModulesAppBuildGradle(project)