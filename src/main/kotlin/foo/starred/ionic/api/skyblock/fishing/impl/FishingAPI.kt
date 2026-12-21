package foo.starred.ionic.api.skyblock.fishing.impl

import foo.starred.ionic.annotation.impl.LoadableIonicModule
import foo.starred.ionic.api.location.island.impl.PresetSkyBlockIsland
import foo.starred.ionic.api.skyblock.fishing.data.creatures.SeaCreatureEntities
import foo.starred.ionic.event.core.on
import foo.starred.ionic.event.impl.EntityEvent
import foo.starred.ionic.event.impl.FishingEvent
import foo.starred.ionic.event.impl.MessageEvent
import foo.starred.kbus.extensions.runWhen
import foo.starred.kontext.abstraction.client.extension.client
import foo.starred.kontext.api.item.extension.get
import foo.starred.kontext.api.item.resolver.impl.GenericKontextItemDataResolver
import net.minecraft.world.entity.projectile.FishingHook
import net.minecraft.world.item.Items

@LoadableIonicModule
object FishingAPI {
    private val blacklist = setOf("SOUL_WHIP", "FLAMING_FLAY", "GRAPPLING_HOOK")

    var hook: FishingHook? = null
        private set

    init {
        on<EntityEvent.Load> {
            val entity = entity as? FishingHook ?: return@on
            val player = client.player ?: return@on

            if (entity.owner != player) return@on
            if (!valid()) return@on

            hook = entity
            FishingEvent.Cast.post()
        }

        on<EntityEvent.Update.Named> {
            val hook = hook ?: return@on
            if (stripped != "!!!") return@on
            if (entity.distanceTo(hook) > 2f) return@on

            FishingEvent.Caught.Any.post()
        }

        on<MessageEvent.Chat.Receive> {
            val (type, creature) = SeaCreatureEntities.find(stripped) ?: return@on

            FishingEvent.Caught.Creature(type, creature).post()
        }.runWhen(FishingEvent.Caught.Creature.active)

        on<EntityEvent.Unload> {
            val entity = entity as? FishingHook ?: return@on
            if (entity != hook) return@on

            hook = null
            FishingEvent.Reel.post()
        }
    }

    fun valid(): Boolean {
        if (PresetSkyBlockIsland.THE_CATACOMBS.active) return false
        if (PresetSkyBlockIsland.KUUDRA.active) return false

        val player = client.player ?: return false
        val held = player.mainHandItem.takeIf { !it.isEmpty } ?: return false
        if (held.item != Items.FISHING_ROD) return false

        val id = held.get<GenericKontextItemDataResolver.ID, String>() ?: return false
        if (id in blacklist) return false

        return true
    }
}
