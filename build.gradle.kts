import com.github.gradle.node.pnpm.task.PnpmTask
import groovy.json.JsonSlurper

buildscript {
  dependencies {
    // Align the Node plugin's Jackson dependencies without changing the published library.
    classpath(platform("com.fasterxml.jackson:jackson-bom:2.21.10"))
  }
}

plugins {
  id("com.github.node-gradle.node") version "7.1.0"
  `java-library`
  `maven-publish`
}

group = "com.budget.buddy"

val manifest = JsonSlurper().parse(file("package.json")) as Map<*, *>

node {
  download.set(true)
  version.set(file(".node-version").readText().trim())
  pnpmVersion.set(manifest["packageManager"].toString().substringAfter("@"))
}

repositories {
  mavenCentral()
}

dependencyLocking {
  lockAllConfigurations()
}

java {
  toolchain {
    languageVersion = JavaLanguageVersion.of(file(".java-version").readText().trim().toInt())
  }
  withSourcesJar()
}

val generateJavaContracts = tasks.register<PnpmTask>("generateJavaContracts") {
  group = "build"
  description = "Generate Java contracts from the OpenAPI specification."
  inputs.dir("specs")
  inputs.files("config/spring-server.yaml", "openapitools.json", "package.json", "pnpm-lock.yaml")
  outputs.dir("generated/java/src/main/java")
  dependsOn("pnpmInstall")
  args.set(listOf("run", "generate:java"))
}

sourceSets {
  main {
    java.srcDir(generateJavaContracts)
  }
}

dependencies {
  api(libs.spring.context)
  api(libs.spring.core)
  api(libs.spring.web)
  api(libs.jakarta.validation)
  api(libs.jspecify)
  api(libs.jackson.annotations)

  compileOnly(libs.jakarta.annotation)
  compileOnly(libs.jakarta.servlet)
  compileOnly(libs.swagger.annotations)
}

publishing {
  publications {
    create<MavenPublication>("mavenJava") {
      from(components["java"])

      pom {
        name.set("budget-buddy-contracts")
        description.set("Generated Spring API contracts for Budget Buddy")
        url.set("https://github.com/budget-buddy-org/budget-buddy-contracts")
      }
    }
  }

  repositories {
    maven {
      name = "GitHubPackages"
      url = uri("https://maven.pkg.github.com/budget-buddy-org/budget-buddy-contracts")
      credentials {
        username = providers.environmentVariable("GITHUB_ACTOR").orNull ?: ""
        password = providers.environmentVariable("GITHUB_TOKEN").orNull ?: ""
      }
    }
  }
}
