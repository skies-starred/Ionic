package foo.starred.ionic.event.impl

import foo.starred.ionic.event.core.IonicEvent
import net.minecraft.core.BlockPos
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.chunk.LevelChunk

sealed class LevelEvent {
    sealed class Block {
        data class Update(
            val old: BlockState,
            val new: BlockState,
            val pos: BlockPos
        ) : IonicEvent()
    }

    sealed class Chunk {
        data class Load(val chunk: LevelChunk) : IonicEvent()

        data class Unload(val chunk: LevelChunk) : IonicEvent()
    }
}
