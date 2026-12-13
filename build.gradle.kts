// Root build file: only DECLARES plugins (apply false). Each module applies what it needs.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.room) apply false
    alias(libs.plugins.spotless)
}

// CODING STANDARD: Spotless runs ktlint with the Android Studio code style.
//   ./gradlew spotlessCheck   -> fails the build on style violations (run it in CI)
//   ./gradlew spotlessApply   -> auto-formats everything
val ktlintRules = mapOf(
    "ktlint_code_style" to "android_studio",
    "max_line_length" to "120",
    // Trailing commas give cleaner git diffs when adding parameters (same as Google's Now in Android).
    "ij_kotlin_allow_trailing_comma" to "true",
    "ij_kotlin_allow_trailing_comma_on_call_site" to "true",
    // Composable functions are PascalCase by convention (they behave like UI "types").
    "ktlint_function_naming_ignore_when_annotated_with" to "Composable",
)

spotless {
    kotlin {
        target("**/*.kt")
        targetExclude("**/build/**")
        ktlint(libs.versions.ktlint.get()).editorConfigOverride(ktlintRules)
    }
    kotlinGradle {
        target("**/*.gradle.kts")
        targetExclude("**/build/**")
        ktlint(libs.versions.ktlint.get()).editorConfigOverride(ktlintRules)
    }
}
