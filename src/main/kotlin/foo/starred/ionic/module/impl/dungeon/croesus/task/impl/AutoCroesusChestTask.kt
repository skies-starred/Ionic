package foo.starred.ionic.module.impl.dungeon.croesus.task.impl

import foo.starred.ionic.api.messaging.impl.MessagingAPI.displayAsMod
import foo.starred.ionic.module.impl.dungeon.croesus.impl.AutoCroesus
import foo.starred.ionic.module.impl.dungeon.croesus.impl.AutoCroesus.tryFindMenu
import foo.starred.ionic.module.impl.dungeon.croesus.task.base.IAutoCroesusTask
import foo.starred.kontext.abstraction.gui.MinecraftGui
import foo.starred.kontext.api.scheduling.scheduler.data.sequence.SchedulerSequence

object AutoCroesusChestTask : IAutoCroesusTask {
    val regex = Regex("""^(Wood|Gold|Diamond|Emerald|Obsidian|Bedrock)(?: Chest)?$""")

    override fun active(): Boolean {
        return regex.tryFindMenu() != null
    }

    override suspend fun SchedulerSequence.run(): Boolean {
        val menu = tryFindMenu(regex, 31) ?: return false
        click(menu.containerId, 31)

        if (!await(60) { MinecraftGui.container == null }) {
            "Failed to claim chest!".displayAsMod()
            return false
        }

        client(AutoCroesus.delay(), true)
        return true
    }
}
