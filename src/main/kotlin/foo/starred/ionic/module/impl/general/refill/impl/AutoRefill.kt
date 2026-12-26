@file:Suppress("ObjectPrivatePropertyName")

package foo.starred.ionic.module.impl.general.refill.impl

import foo.starred.ionic.annotation.impl.IonicModuleScope
import foo.starred.ionic.annotation.impl.LoadableIonicModule
import foo.starred.ionic.api.location.island.impl.PresetSkyBlockIsland
import foo.starred.ionic.api.messaging.impl.MessagingAPI.displayAsMod
import foo.starred.ionic.config.dsl.impl.category.ConfigCategory
import foo.starred.ionic.event.impl.MessageEvent
import foo.starred.ionic.event.impl.TickEvent
import foo.starred.ionic.module.base.Module
import foo.starred.ionic.module.impl.general.refill.data.AutoRefillItemData
import foo.starred.kbus.extensions.runWhen
import foo.starred.kontext.abstraction.chat.command.MinecraftCommands
import foo.starred.kontext.abstraction.client.extension.client
import foo.starred.kontext.api.item.extension.get
import foo.starred.kontext.api.item.resolver.impl.GenericKontextItemDataResolver

@LoadableIonicModule
@IonicModuleScope(skyblock = true)
object AutoRefill : Module(
    "Auto refill",
    "Automatically refills selected items",
    ConfigCategory.GENERAL
) {
    private val dungeonItems = AutoRefillItemData.entries.filter { it != AutoRefillItemData.ENDER_PEARL }
    private val dungeons by config.group("Dungeons")
    private val `dungeons$start` by dungeons.switch("Refill on dungeon start", true)
    private val `dungeons$puzzle` by dungeons.switch("Get draft on puzzle fail", true)
    private val `dungeons$start$refill` by dungeons.multiSelector("Items to refill", dungeonItems.map { it.display }, dungeonItems.map { it.ordinal })

    private val kuudra by config.group("Kuudra")
    private val `kuudra$build` by kuudra.switch("Refill toxic on build end", true)
    private val `kuudra$build$amount` by kuudra.slider("Toxic amount to get", 32, 1, 64)

    private val interval by config.group("Interval")
    private val `interval$pearl` by interval.switch("Refill pearls", true)
    private val `interval$interval` by interval.slider("Interval (seconds)", 30, 5, 120)
    private val `interval$dungeons` by interval.switch("Only work in dungeons", false)
    private val `interval$kuudra` by interval.switch("Only work in Kuudra", false)

    init {
        on<MessageEvent.Chat.Receive> {
            if (`kuudra$build` && stripped == "[NPC] Elle: Phew! The Ballista is finally ready! It should be strong enough to tank Kuudra's blows now!") {
                toxic(`kuudra$build$amount`)
            }
        }.runWhen(PresetSkyBlockIsland.KUUDRA.state)

        on<MessageEvent.Chat.Receive> {
            if (`dungeons$puzzle` && stripped.startsWith("PUZZLE FAIL! ")) {
                "Getting draft on puzzle fail...".displayAsMod()
                MinecraftCommands.client("/gfs architect's first draft 1")
            }

            if (`dungeons$start` && stripped == "[NPC] Mort: Here, I found this map when I first entered the dungeon.") {
                for (entry in dungeonItems) {
                    if (entry.ordinal !in `dungeons$start$refill`) continue
                    entry.refill()
                }
            }
        }.runWhen(PresetSkyBlockIsland.THE_CATACOMBS.state)

        on<TickEvent.Client.End> {
            if (!`interval$dungeons` && !`interval$kuudra`) pearls(ticks)
        }

        on<TickEvent.Client.End> {
            if (`interval$dungeons`) pearls(ticks)
        }.runWhen(PresetSkyBlockIsland.THE_CATACOMBS.state)

        on<TickEvent.Client.End> {
            if (`interval$kuudra`) pearls(ticks)
        }.runWhen(PresetSkyBlockIsland.KUUDRA.state)
    }

    private fun pearls(ticks: Int) {
        if (!`interval$pearl` || ticks % (`interval$interval` * 20) != 0) return
        AutoRefillItemData.ENDER_PEARL.refill()
    }

    private fun toxic(amount: Int) {
        val count = client.player?.inventory?.find { it.get<GenericKontextItemDataResolver.ID, String>() == "TOXIC_ARROW_POISON" }?.count ?: 0
        if (count >= amount) return

        MinecraftCommands.client("/gfs TOXIC_ARROW_POISON ${amount - count}")
    }
}
