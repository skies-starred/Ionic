package foo.starred.ionic.module.impl.general

import foo.starred.ionic.annotation.impl.LoadableIonicModule
import foo.starred.ionic.config.dsl.impl.category.ConfigCategory
import foo.starred.ionic.event.impl.LocationEvent
import foo.starred.ionic.module.base.Module
import foo.starred.kontext.abstraction.chat.command.MinecraftCommands
import net.hypixel.data.type.GameType

@LoadableIonicModule
object AutoJoinSkyBlock : Module(
    "Auto join skyblock",
    "Automatically joins skyblock when you join Hypixel!",
    ConfigCategory.GENERAL
) {
    private var handled = false

    init {
        on<LocationEvent.Hypixel.Server> {
            if (handled) return@on
            handled = true

            if (type == GameType.SKYBLOCK) return@on
            MinecraftCommands.client("skyblock")
        }

        on<LocationEvent.Server.Disconnect> {
            handled = false
        }
    }
}
