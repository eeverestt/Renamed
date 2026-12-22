plugins {
    id("me.modmuss50.mod-publish-plugin") version "2.2.1" apply false
    alias(ft.plugins.default) apply false
    alias(ft.plugins.fabric) apply false
    id("co.uzzu.dotenv.gradle") version "4.0.0"
}

stonecutter active "1.21.1"

// See https://stonecutter.kikugie.dev/wiki/config/params
stonecutter parameters {
    swaps["mod_version"] = "\"${properties["mod.version"]}\";"
    swaps["minecraft"] = "\"${current.version}\";"

    replacements {
        string(current.parsed >= "1.21.11") {
            replace("ResourceLocation", "Identifier")
        }

        string(current.parsed >= "26.1") {
            replace("classTweaker v2 named", "classTweaker v2 official")
        }
    }
}

stonecutter tasks {
    order("publishModrinth")
}
