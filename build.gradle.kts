buildscript {
    configurations.all {
        resolutionStrategy {
            // Must match the Kotlin version in libs.versions.toml
            val kotlinVersion = "2.3.21"
            force("org.jetbrains.kotlin:kotlin-gradle-plugin:$kotlinVersion")
            force("org.jetbrains.kotlin:kotlin-native-utils:$kotlinVersion")
            force("org.jetbrains.kotlin:kotlin-tooling-core:$kotlinVersion")
            force("org.jetbrains.kotlin:kotlin-build-tools-api:$kotlinVersion")
            force("org.jetbrains.kotlin:kotlin-util-klib:$kotlinVersion")
            force("org.jetbrains.kotlin:kotlin-util-io:$kotlinVersion")
            force("org.jetbrains.kotlin:kotlin-daemon-client:$kotlinVersion")
            force("org.jetbrains.kotlin:kotlin-compiler-embeddable:$kotlinVersion")
            force("org.jetbrains.kotlin:kotlin-gradle-plugin-api:$kotlinVersion")
            force("org.jetbrains.kotlin:kotlin-gradle-plugin-model:$kotlinVersion")
        }
    }
}

// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.room) apply false
}

subprojects {
    configurations.all {
        resolutionStrategy {
            force("androidx.appcompat:appcompat:1.7.1")
            force("androidx.appcompat:appcompat-resources:1.7.1")

            // Compose versions are managed by the Compose BOM — no individual forces needed.

            // AndroidX transitive dependency alignment
            force("androidx.fragment:fragment:1.5.7")
            force("androidx.customview:customview:1.2.0")
            force("androidx.dynamicanimation:dynamicanimation:1.1.0")
            force("androidx.documentfile:documentfile:1.1.0")
            force("androidx.lifecycle:lifecycle-livedata:2.6.2")
            force("androidx.lifecycle:lifecycle-livedata-core:2.6.2")
            force("androidx.lifecycle:lifecycle-viewmodel-compose:2.10.0")
            force("androidx.lifecycle:lifecycle-viewmodel-compose-android:2.10.0")
            force("androidx.lifecycle:lifecycle-runtime-compose:2.10.0")
            force("androidx.lifecycle:lifecycle-runtime-compose-android:2.10.0")
        }

        // Exclude missing legacy libraries
        exclude(group = "androidx.legacy", module = "legacy-support-core-utils")
        exclude(group = "androidx.localbroadcastmanager", module = "localbroadcastmanager")
        exclude(group = "androidx.print", module = "print")
    }
}