package foo.starred.ionic.module.impl.dungeon.croesus.task.impl

import foo.starred.ionic.api.dungeon.data.DungeonFloor
import foo.starred.ionic.api.messaging.impl.MessagingAPI.displayAsMod
import foo.starred.ionic.api.player.generic.GenericPlayerAPI
import foo.starred.ionic.module.impl.dungeon.croesus.data.CroesusRunData
import foo.starred.ionic.module.impl.dungeon.croesus.impl.AutoCroesus
import foo.starred.ionic.module.impl.dungeon.croesus.impl.AutoCroesus.nonNullLore
import foo.starred.ionic.module.impl.dungeon.croesus.impl.AutoCroesus.tryFindMenu
import foo.starred.ionic.module.impl.dungeon.croesus.task.base.IAutoCroesusTask
import foo.starred.kontext.abstraction.client.extension.client
import foo.starred.kontext.abstraction.gui.MinecraftGui
import foo.starred.kontext.api.format.extension.roman.parseRomanNumeral
import foo.starred.kontext.api.format.extension.string.stripped
import foo.starred.kontext.api.scheduling.scheduler.data.sequence.SchedulerSequence
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.phys.EntityHitResult

object AutoCroesusMaintainTask : IAutoCroesusTask {
    private val floors = Regex("""^Floor ([IVX]+)$""")
    private val pages = Regex("""^Page (\d+)$""")
    private val grid = intArrayOf(10, 11, 12, 13, 14, 15, 16, 19, 20, 21, 22, 23, 24, 25, 28, 29, 30, 31, 32, 33, 34, 37, 38, 39, 40, 41, 42, 43)

    val regex = Regex("""^(?:\(\d+/\d+\) )?Croesus$""")
    val skipped = HashSet<Int>()

    override fun active(): Boolean {
        return MinecraftGui.container == null || regex.tryFindMenu() != null
    }

    override fun reset() {
        skipped.clear()
    }

    override suspend fun SchedulerSequence.run(): Boolean {
        while (MinecraftGui.container == null && AutoCroesus.enabled) {
            client(AutoCroesus.delay(), true)
            if (MinecraftGui.container != null) break

            val target = (client.hitResult as? EntityHitResult)?.entity as? Player ?: continue
            if (target.uuid.version() != 2) continue
            if (target.id != 7 && target.gameProfile.properties().get("textures").firstOrNull()?.value() != "ewogICJ0aW1lc3RhbXAiIDogMTYzMjUwNDg0MDA3NSwKICAicHJvZmlsZUlkIiA6ICJjMGYzYjI3YTUwMDE0YzVhYjIxZDc5ZGRlMTAxZGZlMiIsCiAgInByb2ZpbGVOYW1lIiA6ICJDVUNGTDEzIiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlL2FiOGU2M2FiYzBlYzJkMDI4OTAwMjg3YWM3ZTcxZGJmNDQ3ZWU3MDkxYzlmZjA3ODVmYTE5ZTg4MGIzMDgxNSIKICAgIH0KICB9Cn0=") continue

            GenericPlayerAPI.attack()
            if (await(60) { regex.tryFindMenu() != null }) continue

            "Croesus menu did not open!".displayAsMod()
            return false
        }

        val main = tryFindMenu(regex, 49) ?: return false
        val page = main.tryFindPage()
        if (page == -1) return false

        val next = AutoCroesusRunTask.current ?: grid.asSequence().firstNotNullOfOrNull { slot ->
            val index = slot + (page - 1) * 54
            if (index in skipped) return@firstNotNullOfOrNull null

            val stack = main.slots[slot].item
            if (stack.item != Items.PLAYER_HEAD) return@firstNotNullOfOrNull null

            val name = stack.hoverName.stripped()
            val master = name == "Master Mode The Catacombs"
            if (!master && name != "The Catacombs") return@firstNotNullOfOrNull null

            val lore = stack.nonNullLore()
            if (lore.none { it.stripped() == "No chests opened yet!" }) return@firstNotNullOfOrNull null

            val floor = lore.firstOrNull()?.let { floors.matchEntire(it.stripped())?.groupValues?.get(1)?.parseRomanNumeral() }?.let { DungeonFloor.get("${if (master) "M" else "F"}$it") }
            if (floor == null) {
                skipped += index
                return@firstNotNullOfOrNull null
            }

            if (AutoCroesus.`kismet$enabled` && !AutoCroesusRunTask.kismets && (floor.ordinal - 1) in AutoCroesus.`kismet$floors`) {
                skipped += index
                return@firstNotNullOfOrNull null
            }

            CroesusRunData(slot, index, page, floor)
        }

        if (next == null) {
            if (main.slots[53].item.item == Items.ARROW) return advance(main.containerId, page)

            "All Croesus chests claimed!".displayAsMod()
            client.player?.closeContainer()
            return false
        }

        if (next.page > page) {
            if (main.slots[53].item.item != Items.ARROW) {
                AutoCroesusRunTask.current = null
                return true
            }

            return advance(main.containerId, page)
        }

        if (main.slots[next.slot].item.item != Items.PLAYER_HEAD) {
            AutoCroesusRunTask.current = null
            return true
        }

        AutoCroesusRunTask.current = next
        click(main.containerId, next.slot)
        return await(40) { AutoCroesusRunTask.regex.tryFindMenu() != null }
    }

    private suspend fun SchedulerSequence.advance(id: Int, page: Int): Boolean {
        click(id, 53)
        return await(40) { regex.tryFindMenu().tryFindPage() == page + 1 }
    }

    private fun AbstractContainerMenu?.tryFindPage(): Int {
        if (this == null) return -1
        if (slots.size < 54) return -1

        val forward = slots[53].item
        if (forward.item == Items.ARROW) return forward.int()?.minus(1) ?: -1

        val back = slots[45].item
        if (back.item == Items.ARROW) return back.int()?.plus(1) ?: -1

        return 1
    }

    private fun ItemStack.int(): Int? {
        return nonNullLore().lastOrNull()?.let { pages.matchEntire(it.stripped())?.groupValues?.get(1)?.toIntOrNull() }
    }
}
