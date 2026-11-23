import dev.bvengo.modkit.target.ModKitTargetExtension

plugins {
    id("dev.bvengo.modkit.target")
}

extensions.configure<ModKitTargetExtension>("modkit") {
    // Keep loader dependency ranges independent of the artifact's game-version suffix.
    metadataProperties.put("version", project.version.toString().substringBefore("-mc"))
}

dependencies {
    // Exercise client helpers without starting a game or loading loader entry points.
    testImplementation(sourceSets["client"].output)
    testImplementation(files(sourceSets["client"].compileClasspath))

    testImplementation(platform("org.junit:junit-bom:5.12.2"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}
