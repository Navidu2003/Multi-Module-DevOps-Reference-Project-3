rootProject.name = "java-gradle-devops-project"

include("core", "app")

dependencyResolutionManagement {
    repositories {
        mavenCentral()
    }
}
