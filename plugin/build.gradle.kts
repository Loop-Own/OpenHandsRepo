plugins {
    id("java")
    id("org.jetbrains.intellij") version "1.17.4"
}

group = "com.flowplugin"
version = "1.0.0"

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.jdom:jdom2:2.0.6.1")
}

intellij {
    pluginName.set("FlowPlugin")
    version.set("2024.1")
    type.set("IC")
    
    patchPluginXml {
        sinceBuild.set("241")
        untilBuild.set("243")
    }
}

tasks.buildSearchableOptions {
    enabled = false
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}