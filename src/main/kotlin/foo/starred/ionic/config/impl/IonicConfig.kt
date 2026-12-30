package foo.starred.ionic.config.impl

import foo.starred.ionic.Ionic
import foo.starred.konfig.config.AbstractKonfig
import foo.starred.kontext.abstraction.identifier.MinecraftIdentifier

object IonicConfig : AbstractKonfig(
    Ionic.Data.name,
    Ionic.Data.id,
    Ionic.Data.version
) {
    override val icon = MinecraftIdentifier.identify(Ionic.Data.id, "mod/icon.png")

    init {
        link("Discord", "https://discord.gg/starred")
        link("Patreon", "https://patreon.com/starredskies")
    }
}
