import org.panteleyev.jpackage.ImageType

plugins {
    application
    id("org.openjfx.javafxplugin") version "0.1.0"
    id("java")
    id("org.panteleyev.jpackageplugin") version "1.7.6"
}

group = "org.example"
version = "1.0.0"

val jacksonVersion = "2.19.2"
var lombokVersion = "1.18.38"
var jnativehookVersion = "2.2.2"

repositories {
    mavenCentral()
}

javafx {
    version = "25-ea+28"
    modules = listOf("javafx.controls", "javafx.fxml")
}

dependencies {
    implementation("com.fasterxml.jackson.core:jackson-databind:$jacksonVersion")
    implementation("com.github.kwhat:jnativehook:$jnativehookVersion")

    compileOnly("org.projectlombok:lombok:$lombokVersion")
    annotationProcessor("org.projectlombok:lombok:$lombokVersion")
}

tasks.named<org.panteleyev.jpackage.JPackageTask>("jpackage").configure {
    type.set(ImageType.MSI)
    appName.set("MouseTranslator")
    vendor.set("ProjectV")
    appVersion.set("1.0.0")

    input.set(layout.buildDirectory.dir("libs"))
    destination.set(layout.buildDirectory.dir("bin"))
    mainJar.set("MouseTranslator-1.0.0.jar")
    mainClass.set("org.example.Main")
    icon.set(layout.projectDirectory.file("src/main/resources/logo.ico"))
    javaOptions.set(listOf("-Xmx512m"))

    winConsole.set(false)
    winMenu.set(true)
    winShortcut.set(true)
    winDirChooser.set(true)
}

tasks.named<Jar>("jar") {
    archiveFileName.set("MouseTranslator-1.0.0.jar")

    duplicatesStrategy = DuplicatesStrategy.EXCLUDE

    from(sourceSets.main.get().output)

    dependsOn(configurations.runtimeClasspath)
    from({
        configurations.runtimeClasspath.get().filter { it.name.endsWith("jar") }.map { zipTree(it) }
    })
}