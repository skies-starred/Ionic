package foo.starred.ionic.module.impl.slayer

import foo.starred.ionic.annotation.impl.IonicModuleScope
import foo.starred.ionic.annotation.impl.LoadableIonicModule
import foo.starred.ionic.api.location.island.impl.PresetSkyBlockIsland
import foo.starred.ionic.api.player.generic.GenericPlayerAPI
import foo.starred.ionic.api.time.IonicScheduler
import foo.starred.ionic.config.dsl.impl.category.ConfigCategory
import foo.starred.ionic.event.impl.TickEvent
import foo.starred.ionic.module.base.Module
import foo.starred.kontext.abstraction.client.extension.client
import foo.starred.kontext.abstraction.gui.MinecraftGui
import foo.starred.kontext.abstraction.inventory.MinecraftInventory
import foo.starred.kontext.api.item.extension.get
import foo.starred.kontext.api.item.resolver.impl.GenericKontextItemDataResolver

@LoadableIonicModule
@IonicModuleScope(islands = [PresetSkyBlockIsland.THE_RIFT])
object AutoMelonHeal : Module(
    "Auto melon heal",
    "Automatically uses the melon to heal",
    ConfigCategory.SLAYER
) {
    private val health by config.slider("Health to use at", 30, 0, 100, "percent")
    private val delay by config.slider("Swap delay", 1, 0, 5, "ticks")
    private val variance by config.slider("Delay variance", 1, 0, 5, "ticks")

    private val ids = setOf("LUSCIOUS_HEALING_MELON", "JUICY_HEALING_MELON", "HEALING_MELON")
    private var next = 0

    init {
        on<TickEvent.Client.Start> {
            if (MinecraftGui.screen != null) return@on

            val now = IonicScheduler.ticks.client
            if (now < next) return@on

            val player = client.player ?: return@on
            if (player.health > player.maxHealth * (health / 100f)) return@on

            val hotbar = MinecraftInventory.hotbar ?: return@on
            val slot = hotbar.indexOfFirst { it.get<GenericKontextItemDataResolver.ID, String>() in ids }.takeIf { it != -1 } ?: return@on
            if (player.cooldowns.isOnCooldown(hotbar[slot])) return@on

            val current = MinecraftInventory.selected.takeIf { it != -1 } ?: return@on
            next = now + 40

            IonicScheduler.sequence {
                MinecraftInventory.selected = slot

                client(delay + (0..variance).random(), true)
                GenericPlayerAPI.use()

                client(delay + (0..variance).random(), true)
                if (MinecraftInventory.selected != slot) return@sequence

                MinecraftInventory.selected = current
            }
        }
    }
}
