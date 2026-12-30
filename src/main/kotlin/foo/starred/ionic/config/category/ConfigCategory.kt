package foo.starred.ionic.config.category

import foo.starred.konfig.dsl.category.base.IKonfigCategory

enum class ConfigCategory(override val display: String) : IKonfigCategory {
    GENERAL("General"),
    RENDER("Render"),
    SLAYER("Slayer"),
    DUNGEON("Dungeons")
}
