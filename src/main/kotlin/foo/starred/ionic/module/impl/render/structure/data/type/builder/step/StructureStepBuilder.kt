package foo.starred.ionic.module.impl.render.structure.data.type.builder.step

import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.properties.Property

class StructureStepBuilder(
    val block: Block?,
    private val _state: ((BlockState) -> Boolean)?
) {
    fun matches(state: BlockState): Boolean {
        if (block == null) return true
        if (!state.`is`(block)) return false
        return _state?.invoke(state) ?: true
    }

    companion object {
        val ANY = StructureStepBuilder(null, null)

        fun of(block: Block): StructureStepBuilder {
            return StructureStepBuilder(block, null)
        }

        fun <T : Comparable<T>> of(block: Block, property: Property<T>, value: T): StructureStepBuilder {
            return StructureStepBuilder(block) { it.getValue(property) == value }
        }
    }
}
