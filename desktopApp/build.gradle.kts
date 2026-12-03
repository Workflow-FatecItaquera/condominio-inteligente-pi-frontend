import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

dependencies {
    implementation(project(":shared"))

    implementation(compose.desktop.currentOs)
    implementation(libs.kotlinx.coroutinesSwing)

    implementation(libs.compose.uiToolingPreview)
}

tasks.processResources { from("icons/lume.png") }

compose.desktop {
    application {
        mainClass = "org.example.condominio.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "org.example.condominio"
            packageVersion = "1.0.0"
            windows { iconFile.set(project.file("icons/lume.ico")) }
            linux { iconFile.set(project.file("icons/lume.png")) }
            macOS { iconFile.set(project.file("icons/lume.icns")) }
        }
    }
}
