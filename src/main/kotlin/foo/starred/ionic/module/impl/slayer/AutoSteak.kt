package foo.starred.ionic.module.impl.slayer

import foo.starred.ionic.annotation.impl.IonicModuleScope
import foo.starred.ionic.annotation.impl.LoadableIonicModule
import foo.starred.ionic.api.location.island.impl.PresetSkyBlockIsland
import foo.starred.ionic.api.player.generic.GenericPlayerAPI
import foo.starred.ionic.api.slayer.SlayerAPI
import foo.starred.ionic.api.slayer.enums.type.impl.SlayerBoss
import foo.starred.ionic.api.time.IonicScheduler
import foo.starred.ionic.config.dsl.impl.category.ConfigCategory
import foo.starred.ionic.event.impl.LocationEvent
import foo.starred.ionic.event.impl.SlayerEvent
import foo.starred.ionic.event.impl.TickEvent
import foo.starred.ionic.module.base.Module
import foo.starred.kontext.abstraction.client.extension.client
import foo.starred.kontext.abstraction.gui.MinecraftGui
import foo.starred.kontext.abstraction.inventory.MinecraftInventory
import foo.starred.kontext.api.entity.extension.serverHealth
import foo.starred.kontext.api.entity.extension.serverMaxHealth
import foo.starred.kontext.api.item.extension.get
import foo.starred.kontext.api.item.resolver.impl.GenericKontextItemDataResolver
import foo.starred.kontext.api.scheduling.scheduler.data.tasks.base.SchedulerTask
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.phys.EntityHitResult

@LoadableIonicModule
@IonicModuleScope(islands = [PresetSkyBlockIsland.THE_RIFT])
object AutoSteak : Module(
    "Auto steak",
    "Automatically uses steak stake when the bloodfiend is low",
    ConfigCategory.SLAYER
) {
    private val delay by config.slider("Swap delay", 1, 0, 5, "ticks")
    private val variance by config.slider("Delay variance", 1, 0, 5, "ticks")
    private val attack by config.switch("Auto attack", true)

    private val ids = setOf("SHARP_STEAK_STAKE", "STEAK_STAKE")
    private var task: SchedulerTask? = null

    init {
        on<TickEvent.Client.Start> {
            if (MinecraftGui.screen != null) return@on
            val boss = SlayerAPI.slayer?.takeIf { it.type == SlayerBoss.Vampire }?.entity as? LivingEntity ?: return@on

            val max = boss.serverMaxHealth
            if (boss.serverHealth > max * 0.2f) {
                reset()
                return@on
            }

            if (task != null) {
                return@on
            }

            val slot = MinecraftInventory.hotbar?.indexOfFirst { it.get<GenericKontextItemDataResolver.ID, String>() in ids }?.takeIf { it != -1 } ?: return@on
            task = IonicScheduler.sequence {
                client(delay + (0..variance).random(), true)
                MinecraftInventory.selected = slot

                if (!attack) return@sequence
                while (enabled && boss.isAlive && boss.serverHealth <= boss.serverMaxHealth * 0.2f) {
                    client(1, true)
                    if (MinecraftGui.screen != null) continue
                    if (MinecraftInventory.selected != slot) continue

                    val hit = client.hitResult as? EntityHitResult ?: continue
                    if (hit.entity.id != boss.id) continue

                    GenericPlayerAPI.attack()
                    client(4, true)
                }
            }
        }

        on<SlayerEvent.Boss.Spawn> {
            if (!slayerInfo.owned) return@on

            reset()
        }

        on<SlayerEvent.Boss.Death> {
            if (!slayerInfo.owned) return@on

            reset()
        }

        on<LocationEvent.Server.Connect> {
            reset()
        }
    }

    private fun reset() {
        task?.cancel()
        task = null
    }
}
