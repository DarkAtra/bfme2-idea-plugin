import org.jetbrains.intellij.platform.gradle.TestFrameworkType

plugins {
    id("org.jetbrains.kotlin.jvm")
    id("org.jetbrains.changelog")
    id("org.jetbrains.intellij.platform")
}

dependencies {
    // the IDE provides the Kotlin standard library and Guava, which the reader of archive contents uses
    implementation(libs.bfme2.big) {
        exclude(group = "org.jetbrains.kotlin")
        exclude(group = "com.google.guava")
    }

    testImplementation(libs.assertj)
    testImplementation(libs.junit)

    intellijPlatform {
        intellijIdea("2026.1.3")
        testFramework(TestFrameworkType.Platform)
    }
}

tasks.test {
    // opt-in corpus for SageEngineIniCorpusTest, declared as input so that changing it reruns the tests
    val iniCorpus = providers.environmentVariable("BFME2_INI_CORPUS").orElse("")
    inputs.property("iniCorpus", iniCorpus)
    environment("BFME2_INI_CORPUS", iniCorpus.get())

    // opt-in game folders for SageEngineIniGameAssetsTest
    val gameDirectories = providers.environmentVariable("BFME2_GAME_DIRECTORIES").orElse("")
    inputs.property("gameDirectories", gameDirectories)
    environment("BFME2_GAME_DIRECTORIES", gameDirectories.get())
}
