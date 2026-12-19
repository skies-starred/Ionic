@file:Suppress("ObjectPrivatePropertyName")

package foo.starred.ionic.module.impl.general.fish.ability.impl

import foo.starred.ionic.annotation.impl.LoadableIonicModule
import foo.starred.ionic.api.player.generic.GenericPlayerAPI
import foo.starred.ionic.api.player.rotation.RotationPlayerAPI
import foo.starred.ionic.api.time.IonicScheduler
import foo.starred.ionic.event.core.on
import foo.starred.ionic.event.impl.MessageEvent
import foo.starred.ionic.module.impl.general.fish.ability.data.AutoFishAbilityData
import foo.starred.ionic.module.impl.general.fish.data.creatures.AutoFishSeaCreatureData
import foo.starred.ionic.module.impl.general.fish.impl.AutoFish
import foo.starred.kbus.extensions.runWhen
import foo.starred.kontext.abstraction.client.extension.client
import foo.starred.kontext.abstraction.inventory.MinecraftInventory
import net.minecraft.world.entity.projectile.FishingHook
import kotlin.random.Random

@LoadableIonicModule
object AutoFishAbility {
    private val enabled = AutoFish.ability.switch("Enable auto ability").description("Automatically uses items like Hyperion").unique($$"ability$enabled")
    private val type by AutoFish.ability.selector("Selected ability", AutoFishAbilityData.entries.map { it.display }).unique($$"ability$type")
    private val pause by AutoFish.ability.switch("Pause on rare creature").unique($$"ability$pause")
    private val clicks by AutoFish.ability.slider("Number of clicks", 2, 1, 20).unique($$"ability$clicks")
    private val spread by AutoFish.ability.slider("Look back variation", 2, 0, 10, "degrees").unique($$"ability$spread")
    private val recast by AutoFish.ability.slider("Recast delay", 4, 0, 20, "ticks").unique($$"ability$recast")
    private val every by AutoFish.ability.slider("Catches before ability", 1, 1, 10).unique($$"ability$every")

    private var catches = 0

    init {
        on<MessageEvent.Chat.Receive> {
            val (_, creature) = AutoFishSeaCreatureData.find(stripped) ?: return@on

            if (pause && creature.special) {
                AutoFish.paused = true
                return@on
            }

            if (++catches % every != 0) {
                return@on
            }

            val selected = AutoFishAbilityData.entries.getOrNull(type) ?: return@on
            val slot = selected.tryFind() ?: return@on

            selected.action(slot) { yaw, pitch, last ->
                IonicScheduler.sequence {
                    repeat(clicks.coerceAtLeast(1)) {
                        GenericPlayerAPI.use()
                        client((2..5).random(), true)
                    }

                    MinecraftInventory.selected = last

                    if (selected.rotate) {
                        RotationPlayerAPI.smooth(yaw + (Random.nextFloat() * 2f - 1f) * spread, pitch + (Random.nextFloat() * 2f - 1f) * spread, 150)
                    }

                    client(recast, true)
                    if (!AutoFish.check()) return@sequence

                    val player = client.player ?: return@sequence
                    if (player.fishing?.currentState == FishingHook.FishHookState.BOBBING) return@sequence

                    GenericPlayerAPI.use()
                }
            }
        }.runWhen(enabled.state)
    }
}
