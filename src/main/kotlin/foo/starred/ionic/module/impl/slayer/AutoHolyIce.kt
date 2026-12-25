@file:Suppress("DuplicatedCode")

package foo.starred.ionic.module.impl.slayer

import foo.starred.ionic.annotation.impl.IonicModuleScope
import foo.starred.ionic.annotation.impl.LoadableIonicModule
import foo.starred.ionic.api.location.island.impl.PresetSkyBlockIsland
import foo.starred.ionic.api.player.generic.GenericPlayerAPI
import foo.starred.ionic.api.skyblock.entity.duck.EntityDuck.Companion.parent
import foo.starred.ionic.api.slayer.SlayerAPI
import foo.starred.ionic.api.slayer.enums.type.impl.SlayerBoss
import foo.starred.ionic.api.time.IonicScheduler
import foo.starred.ionic.config.dsl.impl.category.ConfigCategory
import foo.starred.ionic.event.impl.EntityEvent
import foo.starred.ionic.event.impl.SlayerEvent
import foo.starred.ionic.module.base.Module
import foo.starred.kontext.abstraction.client.extension.client
import foo.starred.kontext.abstraction.gui.MinecraftGui
import foo.starred.kontext.abstraction.inventory.MinecraftInventory
import foo.starred.kontext.api.item.extension.get
import foo.starred.kontext.api.item.resolver.impl.GenericKontextItemDataResolver

@LoadableIonicModule
@IonicModuleScope(islands = [PresetSkyBlockIsland.THE_RIFT])
object AutoHolyIce : Module(
    "Auto holy ice",
    "Automatically uses holy ice when you're doing vampire slayer",
    ConfigCategory.SLAYER
) {
    private val delay by config.slider("Use delay", 5, 0, 20, "ticks")
    private val swap by config.slider("Swap delay", 1, 0, 5, "ticks")
    private val variance by config.slider("Delay variance", 1, 0, 5, "ticks")

    private var next = 0

    init {
        on<EntityEvent.Update.Named> {
            if (MinecraftGui.screen != null) return@on
            if ("TWINCLAWS" !in stripped) return@on

            val now = IonicScheduler.ticks.client
            if (now < next) return@on

            val boss = SlayerAPI.slayer?.takeIf { it.type == SlayerBoss.Vampire }?.entity ?: return@on
            if (entity.parent?.id != boss.id) return@on

            val hotbar = MinecraftInventory.hotbar ?: return@on
            val slot = hotbar.indexOfFirst { it.get<GenericKontextItemDataResolver.ID, String>() == "HOLY_ICE" }.takeIf { it != -1 } ?: return@on
            val current = MinecraftInventory.selected.takeIf { it != -1 } ?: return@on

            next = now + 80
            IonicScheduler.sequence {
                client(delay + (0..variance).random(), true)
                MinecraftInventory.selected = slot

                client(swap + (0..variance).random(), true)
                GenericPlayerAPI.use()

                client(swap + (0..variance).random(), true)
                if (MinecraftInventory.selected != slot) return@sequence

                MinecraftInventory.selected = current
            }
        }

        on<SlayerEvent.Boss.Death> {
            if (!slayerInfo.owned) return@on

            next = 0
        }

        on<SlayerEvent.Reset.Any> {
            next = 0
        }
    }
}
