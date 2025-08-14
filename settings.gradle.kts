pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        maven {
            url  = uri("https://artifact.bytedance.com/repository/Volcengine/")
        }
        maven {
            url  = uri("https://artifact.byteplus.com/repository/public/")
        }
        mavenCentral()

        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.PREFER_SETTINGS)
    repositories {
        maven {
            url  = uri("https://artifact.bytedance.com/repository/Volcengine/")
        }
        maven {
            url  = uri("https://artifact.byteplus.com/repository/public/")
        }
        google()
        mavenCentral()


    }

}


rootProject.name = "Cinemind - Short Drama Series"
include(":app")
//include (":component:avatars")
//include (":component:solution-base")
//include (":component:loginkit")
//include (":component:rtc-toolkit")
//// vod
//include (":solutions:vod:vod-common")
//include (":solutions:vod:vod-demo")
//include (":solutions:vod:vod-input-media")
//// vod-playerkit
//include (":solutions:vod:vod-playerkit")
//include (":solutions:vod:vod-playerkit:vod-player-utils")
//include (":solutions:vod:vod-playerkit:vod-player")
//include (":solutions:vod:vod-playerkit:vod-player-ve")
//// vod-scenekit
//include (":solutions:vod:vod-scenekit")
//include (":solutions:vod:vod-settingskit")
//
//include (":solutions:vod-mini-drama")



