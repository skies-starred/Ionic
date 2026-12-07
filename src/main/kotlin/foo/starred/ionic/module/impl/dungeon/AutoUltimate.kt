@file:Suppress("ObjectPrivatePropertyName")

package foo.starred.ionic.module.impl.dungeon

import foo.starred.ionic.annotation.impl.IonicModuleScope
import foo.starred.ionic.annotation.impl.LoadableIonicModule
import foo.starred.ionic.api.dungeon.impl.DungeonAPI
import foo.starred.ionic.api.location.island.impl.PresetSkyBlockIsland
import foo.starred.ionic.api.player.generic.GenericPlayerAPI
import foo.starred.ionic.api.time.IonicScheduler
import foo.starred.ionic.config.dsl.impl.category.ConfigCategory
import foo.starred.ionic.event.impl.MessageEvent
import foo.starred.ionic.module.base.Module

@LoadableIonicModule
@IonicModuleScope(islands = [PresetSkyBlockIsland.THE_CATACOMBS])
object AutoUltimate : Module(
    "Auto ultimate",
    "Automatically uses your ultimate ability",
    ConfigCategory.DUNGEON
) {
    private val f6 by config.group("Floor 6", false)
    private val `f6$message` by f6.input("Floor 6 message", "[BOSS] Sadan: My giants! Unleashed")
    private val `f6$delay` by f6.slider("Floor 6 delay", 25, 0, 100, "ticks")

    private val f7 by config.group("Floor 7", false)
    private val `f7$message$0` by f7.input("Floor 7 message 1", "⚠ Maxor is enraged! ⚠")
    private val `f7$message$1` by f7.input("Floor 7 message 2", "[BOSS] Goldor: You have done it, you destroyed the factory…")
    private val `f7$delay` by f7.slider("Floor 7 delay", 1, 0, 100, "ticks")

    init {
        on<MessageEvent.Chat.Receive> {
            val delay = when (DungeonAPI.floor.value?.floor) {
                6 if (stripped == `f6$message`) -> `f6$delay`
                7 if (stripped == `f7$message$0` || stripped == `f7$message$1`) -> `f7$delay`
                else -> return@on
            }

            IonicScheduler.client(delay + (0..2).random(), true) {
                GenericPlayerAPI.drop(false)
            }
        }
    }
}
