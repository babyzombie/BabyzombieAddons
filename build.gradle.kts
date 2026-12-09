plugins {
    id("net.fabricmc.fabric-loom") version "1.17-SNAPSHOT"
    `maven-publish`
}

// 该脚本会被每个 Minecraft 版本节点各执行一次：
// sc.current.version = 当前节点版本（26.2 / 26.3）
// sc.properties[...] = 来自 stonecutter.properties.toml 的该节点依赖版本
fun dep(name: String): String = sc.properties["deps.$name"] as String

val versionPrefix = (findProperty("version_prefix") as String?) ?: property("mod_version") as String
version = "$versionPrefix-mc${sc.current.version}"
group = property("maven_group") as String

base {
    archivesName = property("archives_base_name") as String
}

loom {
    splitEnvironmentSourceSets()

    mods {
        create("babyzombieaddons") {
            sourceSet(sourceSets["client"])
        }
    }

    runs {
        named("client") {
            configName = "Minecraft ${sc.current.version}"
            runDirectory.set(file("run-${sc.current.version}"))
        }
        create("clientWorld") {
            configName = "Minecraft ${sc.current.version} (World)"
            runDirectory.set(file("run-${sc.current.version}"))
            client()
            programArgs("--quickPlaySingleplayer")
        }
    }
}

repositories {
    maven { url = uri("https://repo.hypixel.net/repository/Hypixel/") }

    // Modrinth
    maven {
        name = "Modrinth"
        url = uri("https://api.modrinth.com/maven")
    }

    // ModMenu
    maven {
        url = uri("https://maven.terraformersmc.com/releases")
        content { includeGroup("com.terraformersmc") }
    }

    // MoulConfig
    maven { url = uri("https://maven.notenoughupdates.org/releases/") }

    // REI
    maven { url = uri("https://maven.shedaniel.me/") }

    // RRV (Reliable Recipe Viewer)
    maven { url = uri("https://maven.cassian.cc/") }
}

dependencies {
    minecraft("com.mojang:minecraft:${sc.current.version}")

    "clientImplementation"("net.fabricmc:fabric-loader:${dep("fabric_loader")}")

    "clientImplementation"("net.fabricmc.fabric-api:fabric-api:${dep("fabric_api")}")

    // Hypixel Mod Api（Fabric wrapper 内嵌，核心库随其提供）
    include("clientImplementation"("maven.modrinth:hypixel-mod-api:${dep("hypixel_mod_api")}")!!)
    // 核心 API — 仅编译期，运行时由上面的 wrapper 提供
    "clientImplementation"("net.hypixel:mod-api:${dep("hypixel_core_api")}")

    // MixinExtras
    include("clientImplementation"("io.github.llamalad7:mixinextras-fabric:${dep("mixinextras")}")!!)

    // MoulConfig（配置界面）
    include("clientImplementation"("org.notenoughupdates.moulconfig:${dep("moulconfig")}")!!)

    // ModMenu
    "clientImplementation"("maven.modrinth:modmenu:${dep("mod_menu")}")

    // Fabric Language Kotlin（MoulConfig 依赖）
    "clientImplementation"("net.fabricmc:fabric-language-kotlin:${dep("flk")}")

    // ModernUI — 仅编译期（Pseudo mixin 目标类签名校验；运行时由用户自行安装）
    compileOnly("maven.modrinth:modern-ui:${dep("modern_ui")}")

    // Gson（配置持久化）
    "clientImplementation"("com.google.code.gson:gson:2.10.1")

    // JNA — Win32 窗口钩子 / 系统托盘（运行时由 MC 自带，仅编译期引用）
    "clientCompileOnly"("net.java.dev.jna:jna:5.17.0")

    // REI（可选）
    "clientCompileOnly"("me.shedaniel:RoughlyEnoughItems-api-fabric:${dep("rei")}")

    // RRV Reliable Recipe Viewer（可选）
    "clientCompileOnly"("cc.cassian.rrv:reliable-recipe-viewer-fabric:${dep("rrv")}")

    // Skyblocker LIAP（可选）
    "clientCompileOnly"("maven.modrinth:skyblocker-liap:${dep("skyblocker_liap")}")

    // Sodium（可选，视频设置按钮跳转兼容）
    "clientCompileOnly"("maven.modrinth:sodium:${dep("sodium")}")
}

// fabric.mod.json 的占位符取值（每个节点一份）
val fabricModJsonProps = mapOf(
    "version" to project.version,
    "minecraft_version" to sc.current.version,
    "loader_version" to dep("fabric_loader"),
    "fabric_version" to dep("fabric_api"),
    "mod_menu_mod_version" to dep("mod_menu").split('-')[0],
    "rei_version" to dep("rei"),
    "rrv_version" to dep("rrv"),
    // suggests 下限从 liap 版本派生：剥 v 前缀、去掉 build metadata，
    // 带 v 的版本比较会退化为字符串比较（误拒 v6.10.0 这类更高版本）
    "skyblocker_suggests_version" to dep("skyblocker_liap").replaceFirst(Regex("^v"), "").split('+')[0]
)

// 26.3 才有的 @Accessor mixin：只在 >=26.3 的 mixins.json 里追加条目
val extraMixinsJson = if (sc.current.parsed >= "26.3") {
    ",\n    \"entity.LivingEntitySwingAccessor\",\n    \"entity.SwingStateAccessor\"," +
        "\n    \"window.WindowCloseAccessor\",\n    \"window.WindowSdlEventMixin\"," +
        "\n    \"render.InputConstantsGuardMixin\",\n    \"chat.KeyboardHandlerCharTypedMixin\"," +
        "\n    \"render.GlowOutlinePassMixin\",\n    \"render.FirstPersonHandsSwapMixin\"," +
        "\n    \"compat.MoulKeybindEditorMixin\",\n    \"compat.MoulKeybindDisplayMixin\""
} else {
    ""
}

// 26.3 才存在的 mixin：低版本直接排除出构建（Stonecutter 会注释掉文件）
stonecutter {
    files {
        disable(sc.current.parsed < "26.3", "top/babyzombie/addons/mixin/entity/LivingEntitySwingAccessor.java")
        disable(sc.current.parsed < "26.3", "top/babyzombie/addons/mixin/entity/SwingStateAccessor.java")
        disable(sc.current.parsed < "26.3", "top/babyzombie/addons/mixin/window/WindowCloseAccessor.java")
        disable(sc.current.parsed < "26.3", "top/babyzombie/addons/mixin/window/WindowSdlEventMixin.java")
        disable(sc.current.parsed < "26.3", "top/babyzombie/addons/mixin/render/InputConstantsGuardMixin.java")
        disable(sc.current.parsed < "26.3", "top/babyzombie/addons/mixin/chat/KeyboardHandlerCharTypedMixin.java")
        disable(sc.current.parsed < "26.3", "top/babyzombie/addons/mixin/render/GlowOutlinePassMixin.java")
        disable(sc.current.parsed < "26.3", "top/babyzombie/addons/mixin/render/FirstPersonHandsSwapMixin.java")
        disable(sc.current.parsed < "26.3", "top/babyzombie/addons/mixin/compat/MoulKeybindEditorMixin.java")
        disable(sc.current.parsed < "26.3", "top/babyzombie/addons/mixin/compat/MoulKeybindDisplayMixin.java")
    }
}

tasks.processResources {
    inputs.property("version", project.version)
    inputs.property("minecraft_version", sc.current.version)
    inputs.property("extra_mixins", extraMixinsJson)
    filteringCharset = "UTF-8"
    filesMatching("fabric.mod.json") { expand(fabricModJsonProps) }
    filesMatching("*.mixins.json") { expand(mapOf("extra_mixins" to extraMixinsJson)) }
}

tasks.named<ProcessResources>("processClientResources") {
    inputs.property("version", project.version)
    inputs.property("minecraft_version", sc.current.version)
    inputs.property("extra_mixins", extraMixinsJson)
    filteringCharset = "UTF-8"
    filesMatching("fabric.mod.json") { expand(fabricModJsonProps) }
    filesMatching("*.mixins.json") { expand(mapOf("extra_mixins" to extraMixinsJson)) }
}

val targetJavaVersion = 25
tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    // 多版本移植期：让 javac 一次报完，别在 100 个错误处截断
    options.compilerArgs.addAll(listOf("-Xmaxerrs", "500"))
    options.release.set(targetJavaVersion)
}

java {
    toolchain.languageVersion = JavaLanguageVersion.of(targetJavaVersion)
    withSourcesJar()
}

tasks.jar {
    from("LICENSE") {
        rename { "${it}_${property("archives_base_name")}" }
    }
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            artifactId = property("archives_base_name") as String
            from(components["java"])
        }
    }
}
