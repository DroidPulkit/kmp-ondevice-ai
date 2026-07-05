plugins {
    alias(libs.plugins.kotlin.multiplatform) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.ktlint) apply false
    alias(libs.plugins.detekt) apply false
    alias(libs.plugins.kover) apply false
}

// Aggregate quality gate used by CI / Bitrise
tasks.register("qualityCheck") {
    group = "verification"
    description = "Run unit tests, ktlint, detekt, and coverage on the library"
    dependsOn(
        ":ondevice-ai:testDebugUnitTest",
        ":ondevice-ai:ktlintCheck",
        ":ondevice-ai:detektMetadataCommonMain",
        ":ondevice-ai:detekt",
        ":ondevice-ai:koverXmlReport",
    )
}
