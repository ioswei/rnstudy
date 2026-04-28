buildscript {
    repositories {
        maven { url = uri("https://developer.huawei.com/repo/") }
    }
    dependencies {
        classpath(kotlin("gradle-plugin", version = "2.0.21"))
        classpath("com.huawei.agconnect:agcp:1.6.0.300")
        classpath("com.github.ben-manes:gradle-versions-plugin:0.51.0")
        classpath("com.facebook.react:react-native-gradle-plugin:0.20.1")
    }
}

@Suppress("DSL_SCOPE_VIOLATION")
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.compose.compiler) apply false
    alias(libs.plugins.sensors.gradle.plugin) apply false
    alias(libs.plugins.kapt) apply false
    alias(libs.plugins.room) apply false
    alias(libs.plugins.jetbrainsKotlinAndroid) apply false
    id("com.facebook.react") version "0.20.1" apply false
}

tasks.register("clean", Delete::class.java) {
    delete(rootProject.layout.buildDirectory)
    rootProject.childProjects.forEach { (_, project) ->
        delete(project.layout.buildDirectory)
    }
}

tasks.withType(JavaCompile::class.java).forEach {
    it.options.apply {
        encoding = Charsets.UTF_8.name()
    }
}

configurations.configureEach {
    resolutionStrategy.apply {
        cacheChangingModulesFor(0, TimeUnit.MINUTES)
        cacheDynamicVersionsFor(0, TimeUnit.HOURS)
    }
}

rootProject.ext {
    set("minSdk", 28)
    set("targetSdk", 33)
//    set("targetSdk", 35)
    set("compileSdk", 34)
//    set("compileSdk", 35)
}
