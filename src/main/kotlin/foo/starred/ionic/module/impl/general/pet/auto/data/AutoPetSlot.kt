package foo.starred.ionic.module.impl.general.pet.auto.data

import com.mojang.blaze3d.platform.InputConstants
import foo.starred.ionic.module.impl.general.pet.auto.impl.AutoPet.key0
import foo.starred.ionic.module.impl.general.pet.auto.impl.AutoPet.key1
import foo.starred.ionic.module.impl.general.pet.auto.impl.AutoPet.key2
import foo.starred.ionic.module.impl.general.pet.auto.impl.AutoPet.key3
import foo.starred.ionic.module.impl.general.pet.auto.impl.AutoPet.key4
import foo.starred.ionic.module.impl.general.pet.auto.impl.AutoPet.key5
import foo.starred.ionic.module.impl.general.pet.auto.impl.AutoPet.key6
import foo.starred.kontext.abstraction.client.extension.client
import net.minecraft.core.component.DataComponents
import net.minecraft.world.inventory.Slot

data class AutoPetSlot(
    val index: Int,
    val keybind: (() -> InputConstants.Key)? = null
) {
    val slot: Slot?
        get() = client.player?.containerMenu?.slots?.getOrNull(index)

    val equipped: Boolean
        get() = slot?.item?.get(DataComponents.LORE)?.lines()?.any { it.string.contains("Click to despawn!") } == true

    companion object {
        // 4 rows x 7 cols: 10-16, 19-25, 28-34, 37-43
        // only the first row has keybinds
        val ALL = listOf(
            AutoPetSlot(10) { key0 },
            AutoPetSlot(11) { key1 },
            AutoPetSlot(12) { key2 },
            AutoPetSlot(13) { key3 },
            AutoPetSlot(14) { key4 },
            AutoPetSlot(15) { key5 },
            AutoPetSlot(16) { key6 }
        ) + listOf(19, 28, 37).flatMap { row -> (row..row + 6).map { AutoPetSlot(it) } }
    }
}
