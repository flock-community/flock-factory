import org.jetbrains.kotlin.gradle.tasks.KotlinCompilationTask

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.detekt)
    alias(libs.plugins.byterails)
    alias(libs.plugins.kover)
    application
}

kotlin { jvmToolchain(21) }

application { mainClass = "com.example.app.MainKt" }

tasks.withType<KotlinCompilationTask<*>>().configureEach { compilerOptions.allWarningsAsErrors = true }

// No dependency on `main`: these tests know the app only as a process.
val acceptanceTest: SourceSet by sourceSets.creating

dependencies {
    testImplementation(kotlin("test"))
    "acceptanceTestImplementation"(kotlin("test-junit5"))

    detektPlugins(libs.detekt.ktlint)
    detektPlugins(libs.flock.detekt.kotlin.idiom)
}

tasks.withType<Test>().configureEach { useJUnitPlatform() }

val acceptanceTestTask = tasks.register<Test>("acceptanceTest") {
    description = "Runs the app as its own process and checks what a user sees."
    group = "verification"
    testClassesDirs = acceptanceTest.output.classesDirs
    classpath = acceptanceTest.runtimeClasspath
    val app = sourceSets.main.get().runtimeClasspath
    inputs.files(app).withNormalizer(ClasspathNormalizer::class)
    val mainClass = application.mainClass
    doFirst {
        systemProperty("app.classpath", app.asPath)
        systemProperty("app.mainClass", mainClass.get())
    }
}

byterails { rulesFile = file("byterails.dsl") }

detekt {
    buildUponDefaultConfig = true
    config.setFrom(file("config/detekt/detekt.yml"))
    source.setFrom("src")
}

// detekt refuses a Kotlin compiler other than the one it was built with.
configurations.named("detekt") {
    resolutionStrategy.eachDependency {
        if (requested.group == "org.jetbrains.kotlin") useVersion(libs.versions.detekt.engine.kotlin.get())
    }
}

// No threshold on purpose: over a whole code base it lets new code hide behind old; the factory looks at
// the lines of each change.
kover { currentProject { sources { excludedSourceSets.add(acceptanceTest.name) } } }

tasks.check {
    // `detekt` knows no types, so rules such as UnsafeCallOnNullableType run only in the other three.
    dependsOn(acceptanceTestTask, "detektMain", "detektTest", "detektAcceptanceTest", "koverXmlReport")
}

dependencyLocking { lockAllConfigurations() }
