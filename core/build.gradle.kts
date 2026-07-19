plugins {
    `java-library`
}

dependencies {
    testImplementation(libs.bundles.junit)
    testRuntimeOnly(libs.junit.jupiter.engine)
    testImplementation(libs.assertj.core)
}
