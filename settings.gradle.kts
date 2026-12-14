pluginManagement {
    repositories {
        google {
            content {
                excludeGroup("com.google.devtools.ksp")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google {
            content {
                excludeGroup("com.google.devtools.ksp")
            }
        }
        mavenCentral()
    }
}

rootProject.name = "CardyOzMobile"
include(":app")
