package foo.starred.ionic.event.impl

import foo.starred.ionic.api.skyblock.fishing.data.creatures.SeaCreatureEntities
import foo.starred.ionic.api.skyblock.fishing.data.creatures.SeaCreatureEntity
import foo.starred.ionic.event.core.IonicEvent
import foo.starred.kbus.base.IReactiveProperty
import foo.starred.kbus.data.event.traits.KBusTrackableTrait
import foo.starred.kontext.api.data.Observable

sealed class FishingEvent {
    data object Cast : IonicEvent()

    sealed class Caught {
        data object Any : IonicEvent()

        data class Creature(
            val type: SeaCreatureEntities,
            val creature: SeaCreatureEntity
        ) : IonicEvent(), KBusTrackableTrait by Companion {
            companion object : KBusTrackableTrait {
                override val active: IReactiveProperty<Boolean> = Observable(false)
            }
        }
    }

    data object Reel : IonicEvent()
}
