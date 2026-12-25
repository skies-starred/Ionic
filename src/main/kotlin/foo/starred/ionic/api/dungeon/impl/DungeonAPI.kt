package foo.starred.ionic.api.dungeon.impl

import foo.starred.ionic.annotation.impl.LoadableIonicModule
import foo.starred.ionic.api.dungeon.data.DungeonFloor
import foo.starred.ionic.api.location.island.impl.PresetSkyBlockIsland
import foo.starred.ionic.event.core.on
import foo.starred.ionic.event.impl.LocationEvent
import foo.starred.ionic.event.impl.MessageEvent
import foo.starred.kbus.extensions.runWhen
import foo.starred.kontext.api.data.Observable

@LoadableIonicModule
object DungeonAPI {
    private val floorRegex = Regex("The Catacombs \\((?<floor>.+)\\)")
    private val bossRegex = Regex("^\\[BOSS] (?<boss>.+?):")

    val floor: Observable<DungeonFloor?> = Observable(null)
    val boss: Observable<Boolean> = Observable(false)

    init {
        on<LocationEvent.Server.Connect> {
            reset()
        }

        on<MessageEvent.Chat.Receive> {
            if (boss.value) return@on
            if (floor.value == DungeonFloor.E) return@on

            val match = bossRegex.find(stripped)?.destructured?.component1() ?: return@on
            if (match == "The Watcher") return@on

            boss.value = floor.value?.boss == match
        }.runWhen(PresetSkyBlockIsland.THE_CATACOMBS.state)

        on<LocationEvent.SkyBlock.Area> {
            val match = floorRegex.find(new.string)?.groupValues?.get(1) ?: return@on

            val old = floor.value
            val new = DungeonFloor.get(match)
            if (old == new) return@on

            floor.value = new
        }.runWhen(PresetSkyBlockIsland.THE_CATACOMBS.state)
    }

    private fun reset() {
        floor.value = null
        boss.value = false
    }
}
