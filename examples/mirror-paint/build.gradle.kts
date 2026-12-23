plugins {
    kotlin("jvm") version "2.4.20"
    id("org.jetbrains.dokka") version "2.3.0"
}

repositories { mavenCentral() }

val samples = sourceSets.create("samples") {
    kotlin.srcDir("samples")
    compileClasspath += sourceSets.main.get().output
    runtimeClasspath += sourceSets.main.get().output
}

tasks.register<JavaExec>("runSample") {
    classpath = samples.runtimeClasspath
    mainClass.set("samples.MirrorStrokeKt")
    systemProperty("stdout.encoding", "UTF-8")
}

dokka {
    dokkaSourceSets.configureEach {
        includes.from("Module.md")
        samples.from("samples")
        reportUndocumented.set(true)
    }
}

tasks.register<Zip>("apiDocs") {
    dependsOn("dokkaGeneratePublicationHtml")
    from(layout.buildDirectory.dir("dokka/html"))
    destinationDirectory.set(layout.buildDirectory.dir("distributions"))
    archiveFileName.set("mirror-paint-api.zip")
}
