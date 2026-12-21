package foo.starred.ionic.module.impl.general.fish.ability.data

import foo.starred.ionic.api.player.rotation.RotationPlayerAPI
import foo.starred.ionic.api.time.IonicScheduler
import foo.starred.kontext.abstraction.client.extension.client
import foo.starred.kontext.abstraction.inventory.MinecraftInventory
import foo.starred.kontext.api.format.impl.string.StringFormatter
import foo.starred.kontext.api.item.extension.get
import foo.starred.kontext.api.item.resolver.impl.GenericKontextItemDataResolver

enum class AutoFishAbilityData(val rotate: Boolean) {
    HYPERION(true),
    FIRE_VEIL_WAND(false),
    SOUL_WHIP(false),
    FLAMING_FLAY(false);

    val display: String = StringFormatter.titleCased(name)

    fun action(block: (ability: AutoFishAbilityData, yaw: Float, pitch: Float, slot: Int) -> Unit) {
        action(this, block)
    }

    companion object {
        fun action(ability: AutoFishAbilityData, block: (ability: AutoFishAbilityData, yaw: Float, pitch: Float, slot: Int) -> Unit) {
            val player = client.player ?: return
            val slot = MinecraftInventory.hotbar?.indexOfFirst { it.get<GenericKontextItemDataResolver.ID, String>() == ability.name }?.takeIf { it != -1 } ?: return

            val yaw = player.yRot
            val pitch = player.xRot

            val last = MinecraftInventory.selected
            MinecraftInventory.selected = slot

            if (!ability.rotate) {
                IonicScheduler.client((2..4).random(), true) {
                    block.invoke(ability, yaw, pitch, last)
                }

                return
            }

            RotationPlayerAPI.smooth(yaw, 90f, 150).invokeOnCompletion {
                if (it != null) return@invokeOnCompletion

                IonicScheduler.client((2..4).random(), true) {
                    block.invoke(ability, yaw, pitch, last)
                }
            }
        }
    }
}
