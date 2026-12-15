plugins {
    id("net.labymod.labygradle")
    id("net.labymod.labygradle.addon")
}

val versions = providers.gradleProperty("net.labymod.minecraft-versions").get().split(";")

group = "dk.nydt.mecraftplus"
version = "1.0.0"

labyMod {
    defaultPackageName = "dk.nydt.mecraftplus"
    minecraft {
        registerVersion(versions.toTypedArray()) {
            runs {
                getByName("client") {}
            }
        }
    }
    addonInfo {
        namespace = "mecraftplus"
        displayName = "MeCraft+"
        author = "Nydt"
        description = "MeCraft+ til MeCraft.dk: AutoFish og mere"
        minecraftVersion = "*"
        version = rootProject.version.toString()
        iconUrl = "https://i.imgur.com/buJ8N6H.png"
    }
}

subprojects {
    plugins.apply("net.labymod.labygradle")
    plugins.apply("net.labymod.labygradle.addon")

    group = rootProject.group
    version = rootProject.version
    extensions.findByType(JavaPluginExtension::class.java)?.apply {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
}

// Kopierer den byggede jar til LabyMods addons-mappe, så du ikke skal flytte den selv.
// Spillet skal genstartes bagefter. Er jar'en låst (spillet kører), springes kopien over.
val installAddon = tasks.register("installAddon") {
    description = "Kopierer mecraftplus-release.jar til .minecraft/labymod-neo/addons."
    doLast {
        val jar = layout.buildDirectory.file("libs/mecraftplus-release.jar").get().asFile
        val appData = System.getenv("APPDATA") ?: return@doLast
        val target = File(appData, ".minecraft/labymod-neo/addons")
        if (!jar.exists() || !target.isDirectory) return@doLast
        try {
            jar.copyTo(File(target, jar.name), overwrite = true)
            println("MeCraft+: kopieret til " + File(target, jar.name))
        } catch (e: Exception) {
            println("MeCraft+: kunne ikke kopiere jar'en (kører spillet?): " + e.message)
        }
    }
}
tasks.matching { it.name == "createReleaseJar" }.configureEach { finalizedBy(installAddon) }
