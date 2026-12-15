import java.text.SimpleDateFormat
import java.util.Date
import java.util.TimeZone
import net.labymod.labygradle.common.extension.LabyModAnnotationProcessorExtension.ReferenceType

dependencies {
    labyProcessor()
    api(project(":api"))
}

labyModAnnotationProcessor {
    referenceType = ReferenceType.DEFAULT
}

// Stempel (tidspunkt) i jar'en, så opdatereren kan se, om en release er nyere end den installerede.
val buildInfoDir = layout.buildDirectory.dir("generated/buildinfo")
val buildStamp = SimpleDateFormat("yyyyMMddHHmmss").apply { timeZone = TimeZone.getTimeZone("UTC") }.format(Date())
val generateBuildInfo = tasks.register("generateBuildInfo") {
    outputs.dir(buildInfoDir)
    outputs.upToDateWhen { false }
    doLast {
        val file = buildInfoDir.get().asFile.resolve("mecraftplus-build.txt")
        file.parentFile.mkdirs()
        file.writeText(buildStamp)
    }
}
tasks.named<Copy>("processResources") {
    dependsOn(generateBuildInfo)
    from(buildInfoDir) { include("mecraftplus-build.txt") }
}
