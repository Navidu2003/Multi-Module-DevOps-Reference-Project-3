plugins {
    application
}

dependencies {
    implementation(project(":core"))
    implementation(libs.bundles.jackson)

    testImplementation(libs.bundles.junit)
    testRuntimeOnly(libs.junit.jupiter.engine)
    testImplementation(libs.assertj.core)
}

application {
    mainClass.set("com.example.taskmanager.app.Main")
}

// `installDist` (from the application plugin) produces build/install/app/
// with a launch script and all runtime dependency jars under lib/ —
// this is what the Docker image copies in, no extra shadow/fat-jar plugin needed.
tasks.named("build") {
    dependsOn("installDist")
}

tasks.named("preBuild") {
    dependsOn(rootProject.tasks.named("startApi"))
}
