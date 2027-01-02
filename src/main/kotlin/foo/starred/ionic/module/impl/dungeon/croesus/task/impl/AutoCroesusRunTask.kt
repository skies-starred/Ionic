package foo.starred.ionic.module.impl.dungeon.croesus.task.impl

import foo.starred.ionic.api.messaging.impl.MessagingAPI.displayAsMod
import foo.starred.ionic.module.impl.dungeon.croesus.data.CroesusChestData
import foo.starred.ionic.module.impl.dungeon.croesus.data.CroesusRunData
import foo.starred.ionic.module.impl.dungeon.croesus.impl.AutoCroesus
import foo.starred.ionic.module.impl.dungeon.croesus.impl.AutoCroesus.nonNullLore
import foo.starred.ionic.module.impl.dungeon.croesus.impl.AutoCroesus.tryFindMenu
import foo.starred.ionic.module.impl.dungeon.croesus.parser.AutoCroesusParser
import foo.starred.ionic.module.impl.dungeon.croesus.task.base.IAutoCroesusTask
import foo.starred.kontext.api.format.extension.number.abbreviate
import foo.starred.kontext.api.format.extension.string.stripped
import foo.starred.kontext.api.scheduling.scheduler.data.sequence.SchedulerSequence
import net.minecraft.world.item.ItemStack

object AutoCroesusRunTask : IAutoCroesusTask {
    val regex = Regex("""^(?:Master )?Catacombs - Floor [IVX]+$""")

    var current: CroesusRunData? = null

    var kismets = true
        private set

    override fun active(): Boolean {
        return regex.tryFindMenu() != null
    }

    override fun reset() {
        current = null
        kismets = true
    }

    override suspend fun SchedulerSequence.run(): Boolean {
        val data = current ?: return false
        val menu = tryFindMenu(regex, 30) ?: return false

        val chests = (0..26).mapNotNull { AutoCroesusParser.parse(menu.slots[it].item, it, AutoCroesus.bazaar == 0) }
        val eligible = AutoCroesus.`kismet$enabled` && kismets && !data.rerolled && (data.floor.ordinal - 1) in AutoCroesus.`kismet$floors`
        val bedrock = chests.firstOrNull { it.name == "Bedrock" }

        if (eligible && bedrock != null && !bedrock.opened && !bedrock.always && bedrock.profit < AutoCroesus.`kismet$profit` * 1_000L) {
            click(menu.containerId, bedrock.slot)

            val chest = tryFindMenu(AutoCroesusChestTask.regex, 31) ?: return false
            val stack = chest.slots[50].item

            if (stack.hoverName.stripped() != "Reroll Chest" || stack.nonNullLore().lastOrNull()?.stripped() == "Bring a Kismet Feather") {
                kismets = false
                data.skip()
                "Out of Kismet Feathers! Skipping kismet floors.".displayAsMod()
                click(chest.containerId, 49)

                click(tryFindMenu(regex, 30)?.containerId ?: return false, 30)
                return await(40) { AutoCroesusMaintainTask.regex.tryFindMenu() != null }
            }

            if (!stack.used()) {
                click(chest.containerId, 50)

                if (!await(40) { AutoCroesusChestTask.regex.tryFindMenu()?.slots?.getOrNull(50)?.item?.used() == true }) return false
            }

            click(chest.containerId, 49)
            data.rerolled = true
            return await(40) { regex.tryFindMenu() != null }
        }

        val best = chests.filter { !it.opened && (it.always || it.profit > 0L) }.maxWithOrNull(compareBy<CroesusChestData> { it.always }.thenBy { it.profit })
        if (best == null) {
            data.skip()
            click(menu.containerId, 30)
            return await(40) { AutoCroesusMaintainTask.regex.tryFindMenu() != null }
        }

        data.skip()
        "Claiming ${best.name} (${best.profit.abbreviate()}).".displayAsMod()
        click(menu.containerId, best.slot)

        return await(40) { AutoCroesusChestTask.regex.tryFindMenu() != null }
    }

    private fun CroesusRunData.skip() {
        AutoCroesusMaintainTask.skipped += index
        current = null
    }

    private fun ItemStack.used(): Boolean {
        return nonNullLore().any { "You already rerolled a chest!" in it.stripped() }
    }
}
