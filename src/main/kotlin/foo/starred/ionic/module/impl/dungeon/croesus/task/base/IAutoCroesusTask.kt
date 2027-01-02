package foo.starred.ionic.module.impl.dungeon.croesus.task.base

import foo.starred.ionic.module.impl.dungeon.croesus.impl.AutoCroesus
import foo.starred.ionic.module.impl.dungeon.croesus.impl.AutoCroesus.tryFindMenu
import foo.starred.kontext.abstraction.gui.MinecraftGui
import foo.starred.kontext.api.scheduling.scheduler.data.sequence.SchedulerSequence
import net.minecraft.world.inventory.AbstractContainerMenu

interface IAutoCroesusTask {
    fun active(): Boolean

    fun reset() {}

    suspend fun SchedulerSequence.run(): Boolean

    suspend fun SchedulerSequence.click(id: Int, slot: Int) {
        client(AutoCroesus.delay(), true)

        if (MinecraftGui.container?.menu?.containerId != id) return
        MinecraftGui.click(id, slot)
    }

    suspend fun SchedulerSequence.tryFindMenu(regex: Regex, check: Int): AbstractContainerMenu? {
        var found: AbstractContainerMenu? = null
        val ready = await(40, true) {
            val menu = regex.tryFindMenu() ?: return@await false
            if (menu.slots.size <= check) return@await false
            if (menu.slots[check].item.isEmpty) return@await false

            found = menu
            true
        }

        if (!ready) return null
        return found
    }
}
