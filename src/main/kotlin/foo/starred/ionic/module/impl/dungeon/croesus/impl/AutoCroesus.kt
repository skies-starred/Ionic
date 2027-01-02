@file:Suppress("ObjectPropertyName", "Unused")

package foo.starred.ionic.module.impl.dungeon.croesus.impl

import foo.starred.ionic.annotation.impl.IonicModuleScope
import foo.starred.ionic.annotation.impl.LoadableIonicModule
import foo.starred.ionic.api.dungeon.data.DungeonFloor
import foo.starred.ionic.api.location.island.impl.PresetSkyBlockIsland
import foo.starred.ionic.api.messaging.impl.MessagingAPI.displayAsMod
import foo.starred.ionic.api.time.IonicScheduler
import foo.starred.ionic.config.category.ConfigCategory
import foo.starred.ionic.event.impl.InputEvent
import foo.starred.ionic.event.impl.LocationEvent
import foo.starred.ionic.module.base.Module
import foo.starred.ionic.module.impl.dungeon.croesus.task.impl.AutoCroesusChestTask
import foo.starred.ionic.module.impl.dungeon.croesus.task.impl.AutoCroesusMaintainTask
import foo.starred.ionic.module.impl.dungeon.croesus.task.impl.AutoCroesusRunTask
import foo.starred.kontext.abstraction.gui.MinecraftGui
import foo.starred.kontext.api.format.extension.string.stripped
import foo.starred.kontext.api.item.extension.get
import foo.starred.kontext.api.item.resolver.impl.GenericKontextItemDataResolver
import foo.starred.kontext.api.scheduling.scheduler.data.tasks.base.SchedulerTask
import net.minecraft.network.chat.Component
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.item.ItemStack

@LoadableIonicModule
@IonicModuleScope(islands = [PresetSkyBlockIsland.DUNGEON_HUB])
object AutoCroesus : Module(
    "Auto croesus",
    "Automatically claims profitable Croesus chests",
    ConfigCategory.DUNGEON
) {
    private val delay by config.slider("Click delay", 4, 1, 20, "ticks")
    private val variance by config.slider("Delay variance", 2, 0, 5, "ticks")
    private val keybind by config.keybind("Toggle keybind")
    val bazaar by config.selector("Bazaar price", listOf("Insta sell", "Sell offer"), 0)

    private val kismet by config.group("Kismet")
    val `kismet$enabled` by kismet.switch("Use kismet feather")
    val `kismet$profit` by kismet.slider("Minimum bedrock profit", 2000, 0, 10000, "k")
    val `kismet$floors` by kismet.multiSelector("Kismet floors", DungeonFloor.entries.drop(1).map { it.name })

    private val tasks = listOf(AutoCroesusMaintainTask, AutoCroesusRunTask, AutoCroesusChestTask)
    private var task: SchedulerTask? = null

    init {
        on<InputEvent.Keyboard.Press> {
            if (MinecraftGui.screen != null) return@on
            if (keybind.value != keyEvent.key) return@on

            cancel()

            if (task != null) {
                reset()
                "Stopped auto croesus!".displayAsMod()
                return@on
            }

            reset()
            "Started auto croesus!".displayAsMod()

            task = IonicScheduler.sequence {
                while (enabled) {
                    val active = tasks.firstOrNull { it.active() } ?: break
                    if (with(active) { run() }) continue

                    break
                }

                reset()
            }
        }

        on<LocationEvent.Server.Connect> {
            reset()
        }
    }

    fun delay(): Int {
        return delay + (0..variance).random()
    }

    fun Regex.tryFindMenu(): AbstractContainerMenu? {
        val screen = MinecraftGui.container ?: return null
        if (!matches(screen.title.stripped())) return null

        return screen.menu
    }

    fun ItemStack.nonNullLore(): List<Component> {
        return get<GenericKontextItemDataResolver.LORE, List<Component>>() ?: emptyList()
    }

    private fun reset() {
        task?.cancel()
        task = null

        for (task in tasks) {
            task.reset()
        }
    }
}
