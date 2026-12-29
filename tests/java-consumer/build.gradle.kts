plugins {
  application
}

java {
  toolchain.languageVersion = JavaLanguageVersion.of(file("../../.java-version").readText().trim().toInt())
}

repositories {
  exclusiveContent {
    forRepository {
      mavenLocal {
        metadataSources {
          mavenPom()
          ignoreGradleMetadataRedirection()
        }
      }
    }
    filter { includeGroup("com.budget.buddy") }
  }
  mavenCentral()
}

dependencies {
  implementation(libs.swagger.annotations)
  implementation("com.budget.buddy:budget-buddy-contracts:${project.version}")
}

application {
  mainClass.set("ContractsConsumer")
}
