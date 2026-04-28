import groovy.lang.Closure

pluginManagement {
    repositories {
        mavenCentral()
        maven { url = uri("https://nexus.sisyphe.tech/repository/mobile-group/") }
        maven { url = uri("https://maven.aliyun.com/repository/public") }
        maven { url = uri("https://jitpack.io") }
        maven { url = uri("https://mvn.getui.com/nexus/content/repositories/releases/") }
        maven { url = uri("https://developer.huawei.com/repo/") }
        maven { url = uri("https://developer.hihonor.com/repo/") }
        google()
        gradlePluginPortal()
    }
}

@Suppress("UnstableApiUsage")
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.PREFER_SETTINGS)
    repositories {
        mavenCentral()
        maven { url = uri("https://nexus.sisyphe.tech/repository/mobile-group/") }
        maven { url = uri("https://maven.aliyun.com/repository/public") }
        maven { url = uri("https://jitpack.io") }
        maven { url = uri("https://mvn.getui.com/nexus/content/repositories/releases/") }
        maven { url = uri("https://developer.huawei.com/repo/") }
        maven { url = uri("https://developer.hihonor.com/repo/") }
        google()
        gradlePluginPortal()
    }
}

rootProject.name = "sisyphe-app-android"
apply(file("../node_modules/@react-native-community/cli-platform-android/native_modules.gradle"))
val applyNativeModulesSettingsGradle: Closure<Any> = extra.get("applyNativeModulesSettingsGradle") as Closure<Any>
applyNativeModulesSettingsGradle(settings)

include(":app")
include(":framework")
include(":gaea")
includeBuild("../node_modules/@react-native/gradle-plugin")
