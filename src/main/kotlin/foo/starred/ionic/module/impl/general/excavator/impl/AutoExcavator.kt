@file:Suppress("ObjectPrivatePropertyName", "Unused")

package foo.starred.ionic.module.impl.general.excavator.impl

import foo.starred.ionic.annotation.impl.IonicModuleScope
import foo.starred.ionic.annotation.impl.LoadableIonicModule
import foo.starred.ionic.api.location.island.impl.PresetSkyBlockIsland
import foo.starred.ionic.config.dsl.impl.category.ConfigCategory
import foo.starred.ionic.event.impl.GuiEvent
import foo.starred.ionic.event.impl.TickEvent
import foo.starred.ionic.module.base.Module
import foo.starred.ionic.module.impl.general.excavator.solver.AutoExcavatorSolver
import foo.starred.kbus.extensions.runWhen
import foo.starred.kontext.abstraction.gui.MinecraftGui
import foo.starred.kontext.api.data.Observable
import foo.starred.kontext.api.format.extension.string.stripped
import foo.starred.kontext.api.item.extension.get
import foo.starred.kontext.api.item.resolver.impl.GenericKontextItemDataResolver
import net.minecraft.network.chat.Component
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.ContainerInput
import net.minecraft.world.inventory.MenuType
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items

@LoadableIonicModule
@IonicModuleScope(islands = [PresetSkyBlockIsland.DWARVEN_MINES])
object AutoExcavator : Module(
    "Auto excavator",
    "Automatically solves Fossil Excavations",
    ConfigCategory.GENERAL
) {
    private val `delay$min` by config.slider("Min click delay", 150, 50, 1000, "ms")
    private val `delay$max` by config.slider("Max click delay", 220, 50, 1000, "ms")
    private val loot by config.switch("Get remaining dirt", true)

    private val left = Regex("Chisel Charges Remaining: (\\d+)")
    private val percent = Regex("Fossil Excavation Progress: ([\\d.]+)%")

    private val open = Observable(false)

    private var max = 0
    private var hash = 0
    private var last = 0L
    private var next = 0L

    init {
        on<GuiEvent.Open.Container> {
            if (stripped != "Fossil Excavator") return@on
            if (screen.menu.type != MenuType.GENERIC_9x6) return@on

            max = 0
            hash = 0
            last = 0L
            next = 0L
            open.value = true
        }

        on<GuiEvent.Close.Any> {
            open.value = false
        }

        on<TickEvent.Client.Start> {
            val menu = MinecraftGui.container?.menu ?: return@on
            val now = System.currentTimeMillis()
            if (now - last < next) return@on

            var hash0 = 0
            for (index in 0 until 54) {
                val stack = menu.slots.getOrNull(index)?.item ?: continue

                hash0 = 31 * hash0 + stack.item.hashCode() * 31 + stack.count
            }

            if (hash == hash0) {
                return@on
            }

            val slot = solve(menu) ?: return@on
            if (slot == -1) {
                hash = hash0
                return@on
            }

            MinecraftGui.click(menu.containerId, slot, clickType = ContainerInput.CLONE)

            hash = hash0
            last = now
            next = (`delay$min`..`delay$max`.coerceAtLeast(`delay$min`)).random().toLong()
        }.runWhen(open)
    }

    private fun solve(menu: AbstractContainerMenu): Int? {
        if (menu.slots.getOrNull(31)?.item?.hoverName?.stripped() == "Start Excavator") return null

        var dirt = 0L
        var fossil = 0L
        var highlighted = 0L
        var invalid = 0L
        var charges = -1
        var seen = false

        var progress: Double? = null
        for (index in 0 until 54) {
            val stack = menu.slots.getOrNull(index)?.item ?: continue
            if (stack.isEmpty) continue

            if (stack.item == Items.STAINED_GLASS_PANE.lime()) {
                val remaining = stack.number(left)?.toInt()
                if (remaining != null) {
                    seen = true
                    highlighted = highlighted or (1L shl index)

                    if (charges == -1) charges = remaining
                    continue
                }
            }

            when (stack.hoverName.stripped()) {
                "Dirt" -> {
                    seen = true
                    dirt = dirt or (1L shl index)

                    if (charges == -1) {
                        charges = stack.number(left)?.toInt() ?: -1
                    }
                }

                "Fossil" -> {
                    seen = true
                    fossil = fossil or (1L shl index)

                    if (progress == null) {
                        progress = stack.number(percent)
                    }

                    if (charges == -1) {
                        charges = stack.number(left)?.toInt() ?: -1
                    }
                }

                else -> {
                    invalid = invalid or (1L shl index)
                }
            }
        }

        if (!seen) {
            return null
        }

        if (charges == -1) {
            return null
        }

        max = maxOf(max, charges + fossil.countOneBits() + invalid.countOneBits())

        if (charges == 0) {
            return -1
        }

        if (highlighted != 0L) {
            return highlighted.countTrailingZeroBits()
        }

        if (dirt == 0L) {
            return -1
        }

        return AutoExcavatorSolver.solve(dirt, fossil, invalid, progress, max, loot)
    }

    private fun ItemStack.number(regex: Regex): Double? {
        return get<GenericKontextItemDataResolver.LORE, List<Component>>()?.firstNotNullOfOrNull { regex.find(it.stripped())?.groupValues?.getOrNull(1)?.toDoubleOrNull() }
    }
}
