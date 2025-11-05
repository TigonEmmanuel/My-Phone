// Top-level build file.
plugins {
    // Declare the main plugins for sub-modules to use.
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false

    // CORRECT: The compose plugin is NOT applied here.
}
