plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.detekt) apply false
}

// One command for the whole quality bar: static analysis on every module plus the layer-boundary rules.
//   ./gradlew qualityGate          (analysis only)
//   ./gradlew qualityGate -PwithTests   (also runs every module's unit tests)
tasks.register("qualityGate") {
    group = "verification"
    description = "Runs detekt on every module, the layer-boundary checks and, with -PwithTests, all unit tests"
    val analysed = subprojects.filter { it.path.startsWith(":core:") || it.path.startsWith(":feature:") } .map { it.path } + ":app"
    dependsOn(analysed.map { "$it:detekt" })
    dependsOn(":app:detektLayerUi")
    dependsOn("checkModuleGraph")
    if (providers.gradleProperty("withTests").isPresent) {
        val unitTests = analysed.map { path ->
            if (path == ":core:domain") "$path:test" else "$path:testDebugUnitTest"
        }
        dependsOn(unitTests)
    }
}

// Module-graph rules, checked against the declared project dependencies of every module:
//   - a :feature:* module never depends on another :feature:* module (features only meet in :app);
//   - a :core:* module never depends on a :feature:* module or on :app (dependencies point downwards).
tasks.register("checkModuleGraph") {
    group = "verification"
    description = "Fails when a feature depends on another feature, or a core module depends on a feature or on :app"
    val root = project
    doLast {
        val edges: List<Pair<String, String>> = root.subprojects.flatMap { sub ->
            sub.configurations
                .matching { it.name in setOf("api", "implementation") }
                .flatMap { configuration -> configuration.dependencies.withType<ProjectDependency>().toList() }
                .map { dependency -> sub.path to dependency.dependencyProject.path }
        }
        val violations = edges.filter { (from, to) ->
            val featureToFeature = from.startsWith(":feature:") && to.startsWith(":feature:")
            val coreToUpper = from.startsWith(":core:") && (to.startsWith(":feature:") || to == ":app")
            featureToFeature || coreToUpper
        }
        check(violations.isEmpty()) {
            "Forbidden module dependencies:\n" + violations.joinToString("\n") { (from, to) -> "  $from -> $to" }
        }
        logger.lifecycle("Module graph OK (${edges.size} project dependencies checked)")
    }
}
