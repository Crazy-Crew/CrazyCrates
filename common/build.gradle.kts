plugins {
    `java-plugin`
}

dependencies {
    compileOnly(libs.bundles.adventure)
    compileOnly(libs.fusion.core)

    implementation(libs.hikari.cp) {
        exclude("org.slf4j")
    }

    api(project(":api"))
}