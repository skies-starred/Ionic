package foo.starred.ionic.module.impl.render.structure.data.type.builder.pattern

import foo.starred.ionic.module.impl.render.structure.data.type.builder.step.StructureStepBuilder
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.properties.Property

class StructurePatternBuilder {
    private val steps = ArrayList<StructureStepBuilder>()

    fun block(block: Block, count: Int = 1) {
        val step = StructureStepBuilder.of(block)
        repeat(count) { steps += step }
    }

    fun <T : Comparable<T>> block(block: Block, property: Property<T>, value: T, count: Int = 1) {
        val step = StructureStepBuilder.of(block, property, value)
        repeat(count) { steps += step }
    }

    fun skip(count: Int = 1) {
        repeat(count) {
            steps += StructureStepBuilder.ANY
        }
    }

    fun build(): List<StructureStepBuilder> {
        require(steps.firstOrNull()?.block != null) { "Pattern must start with a concrete block" }
        return steps.toList()
    }

    companion object {
        fun pattern(build: StructurePatternBuilder.() -> Unit): List<StructureStepBuilder> {
            return StructurePatternBuilder().apply(build).build()
        }
    }
}
