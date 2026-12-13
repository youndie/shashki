rootProject.name = "shashki"

// `projects.protocol` instead of `project(":protocol")`: a typo in the second is a runtime failure
// naming a path, in the first it is a compile error naming a symbol.
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    repositories {
        // First, and filtered: an error from any repository in front of it (Central answers GitHub
        // runners 429) fails the plugin lookup as "was not found", with no status code, though the
        // plugin is right here. See sborka's docs/migration.md.
        // Written out by hand, and it has to be: `pluginManagement` is evaluated before any settings
        // plugin is applied — including the sborka one, which is fetched through it, and which is
        // published here rather than to the plugin portal.
        //
        // Filtered, because an unfiltered repository takes part in resolving *every* plugin: it is
        // asked for coordinates it has never held, and the day its host is unreachable Gradle
        // disables it and fails plugins that live elsewhere.
        //
        // One group and not two. The portfolio's move to `io.github.youndie` is done: nothing this
        // build resolves is under `ru.workinprogress` any more, and a filter matching a group the
        // server is never asked for reads as a dependency that is not there. viddik is not in this
        // list either — 0.4.0 is on Maven Central, and this server answers 404 for it.
        maven("https://reposilite.kotlin.website/snapshots") {
            name = "wip-snapshots"
            content { includeGroupByRegex("io\\.github\\.youndie.*") }
        }
        gradlePluginPortal()
        mavenCentral()
    }
}

plugins {
    // Lets Gradle fetch the JDK 25 toolchain itself, so the build does not depend on somebody having
    // installed 25 by hand on the machine it runs on.
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
    // mavenCentral() with its content filters, the shared `wip` catalog, and the check that this
    // repository's `.editorconfig` is the one the rest of them use.
    id("io.github.youndie.sborka.settings") version "0.5.0.142"
}

// The protocol both halves read, the server that speaks it, and the rider that speaks to it.
//
// The clients waited on B-01 deliberately — a module whose target list is a guess is a module that
// gets rewritten — and D1 answered it: `wasmJs`, with a desktop target beside it because viddik
// photographs JVM targets and a screen nobody can see is a screen nobody can review.
include(":protocol")
include(":server")
include(":shared-ui")
// The browser half of sign-in. Not in :protocol, which is the contract with *this* server — the
// identity provider is a different service with its own wire format. See B-09.
include(":auth-client")
// The browser half of crash reporting. Separate from :auth-client because it needs an HTTP client
// and that module deliberately has none. See B-10.
include(":crash-client")
// The rider application: the shell every other module's work hangs in. See B-28.
include(":rider")
// The driver application: the second bundle D10 chose, and the test of whether the rider's shell was
// made of ports. See B-29.
include(":driver")
