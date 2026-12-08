package foo.starred.ionic.module.impl.render.structure.data.type.impl

import foo.starred.ionic.module.impl.render.structure.data.quarter.StructureScannerQuarter
import foo.starred.ionic.module.impl.render.structure.data.type.builder.step.StructureStepBuilder
import foo.starred.ionic.module.impl.render.structure.data.type.builder.pattern.StructurePatternBuilder.Companion.pattern
import foo.starred.ionic.module.impl.render.structure.impl.StructureScanner
import foo.starred.kontext.api.format.impl.string.StringFormatter
import net.minecraft.core.BlockPos
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.SlabBlock
import net.minecraft.world.level.block.state.properties.SlabType

enum class StructureScannerTypes(
    val quarter: StructureScannerQuarter,
    val offset: BlockPos,
    val enabled: () -> Boolean,
    val color: () -> Int,
    val pattern: List<StructureStepBuilder>
) {
    KING(StructureScannerQuarter.GOBLIN, BlockPos(1, -1, 2), { StructureScanner.`filters$king` }, { StructureScanner.`colors$king` }, pattern {
        //~ if >= 26.2 'Blocks.RED_WOOL' -> 'Blocks.WOOL.red()'
        block(Blocks.RED_WOOL)
        block(Blocks.DARK_OAK_STAIRS, 3)
    }),

    QUEEN(StructureScannerQuarter.ANY, BlockPos(0, 5, 0), { StructureScanner.`filters$queen` }, { StructureScanner.`colors$queen` }, pattern {
        block(Blocks.STONE)
        block(Blocks.ACACIA_WOOD, 4)
        block(Blocks.CAULDRON)
    }),

    DIVAN(StructureScannerQuarter.MITHRIL, BlockPos(0, 5, 0), { StructureScanner.`filters$divan` }, { StructureScanner.`colors$divan` }, pattern {
        block(Blocks.QUARTZ_PILLAR)
        block(Blocks.QUARTZ_STAIRS)
        block(Blocks.STONE_BRICK_STAIRS)
        block(Blocks.CHISELED_STONE_BRICKS)
    }),

    CITY(StructureScannerQuarter.PRECURSOR, BlockPos(24, 0, -17), { StructureScanner.`filters$city` }, { StructureScanner.`colors$city` }, pattern {
        block(Blocks.STONE_BRICKS)
        block(Blocks.COBBLESTONE, 4)
        block(Blocks.COBBLESTONE_STAIRS)
        block(Blocks.POLISHED_ANDESITE, 2)
        block(Blocks.DARK_OAK_STAIRS)
    }),

    TEMPLE(StructureScannerQuarter.ANY, BlockPos(-45, 47, -18), { StructureScanner.`filters$temple` }, { StructureScanner.`colors$temple` }, pattern {
        block(Blocks.BEDROCK, 4)
        block(Blocks.STONE)
        block(Blocks.CLAY, 3)
        block(Blocks.OAK_LEAVES, 2)
        //~ if >= 26.2 'Blocks.LIME_TERRACOTTA' -> 'Blocks.DYED_TERRACOTTA.lime()'
        block(Blocks.LIME_TERRACOTTA, 2)
        //~ if >= 26.2 'Blocks.GREEN_TERRACOTTA' -> 'Blocks.DYED_TERRACOTTA.green()'
        block(Blocks.GREEN_TERRACOTTA)
    }),

    BAL(StructureScannerQuarter.MAGMA, BlockPos(0, 1, 0), { StructureScanner.`filters$bal` }, { StructureScanner.`colors$bal` }, pattern {
        block(Blocks.LAVA)
        block(Blocks.BARRIER, 10)
    }),

    CORLEONE_DOCK(StructureScannerQuarter.MITHRIL, BlockPos(23, 11, 17), { StructureScanner.`filters$corleone$dock` }, { StructureScanner.`colors$corleone` }, pattern {
        block(Blocks.STONE_BRICKS, 4)
        skip(20)
        block(Blocks.STONE_BRICKS, 2)
        block(Blocks.FIRE)
        block(Blocks.STONE_BRICKS)
    }),

    CORLEONE_HOLE(StructureScannerQuarter.MITHRIL, BlockPos(-18, -1, 29), { StructureScanner.`filters$corleone$hole` }, { StructureScanner.`colors$corleone` }, pattern {
        block(Blocks.SMOOTH_STONE_SLAB, SlabBlock.TYPE, SlabType.DOUBLE)
        block(Blocks.POLISHED_ANDESITE)
        block(Blocks.STONE_BRICKS)
        block(Blocks.POLISHED_GRANITE)
        //~ if >= 26.2 'Blocks.LIGHT_GRAY_TERRACOTTA' -> 'Blocks.DYED_TERRACOTTA.lightGray()'
        block(Blocks.LIGHT_GRAY_TERRACOTTA, 18)
        block(Blocks.JUNGLE_STAIRS)
        block(Blocks.GRANITE)
        block(Blocks.POLISHED_GRANITE)
        block(Blocks.STONE_BRICKS, 2)
    }),

    KEY_GUARDIAN_SPIRAL(StructureScannerQuarter.JUNGLE, BlockPos.ZERO, { StructureScanner.`filters$guardian$spiral` }, { StructureScanner.`colors$guardian` }, pattern {
        block(Blocks.JUNGLE_STAIRS)
        block(Blocks.JUNGLE_PLANKS)
        block(Blocks.GLOWSTONE)
        //~ if >= 26.2 'Blocks.BROWN_CARPET' -> 'Blocks.CARPET.brown()'
        block(Blocks.BROWN_CARPET)
        skip()
        block(Blocks.JUNGLE_SLAB)
        skip()
        block(Blocks.JUNGLE_STAIRS)
        block(Blocks.STONE, 3)
    }),

    KEY_GUARDIAN_TOWER(StructureScannerQuarter.JUNGLE, BlockPos.ZERO, { StructureScanner.`filters$guardian$tower` }, { StructureScanner.`colors$guardian` }, pattern {
        block(Blocks.STONE)
        block(Blocks.POLISHED_GRANITE)
        repeat(3) {
            block(Blocks.JUNGLE_SLAB, SlabBlock.TYPE, SlabType.TOP)
            skip()
        }
        block(Blocks.JUNGLE_SLAB, SlabBlock.TYPE, SlabType.TOP, 2)
        block(Blocks.JUNGLE_PLANKS)
    }),

    XALX(StructureScannerQuarter.GOBLIN, BlockPos(-2, 1, -2), { StructureScanner.`filters$xalx` }, { StructureScanner.`colors$xalx` }, pattern {
        block(Blocks.STONE)
        block(Blocks.COAL_BLOCK)
        block(Blocks.FIRE)
        block(Blocks.NETHER_QUARTZ_ORE)
        block(Blocks.AIR, 7)
    }),

    PETE(StructureScannerQuarter.GOBLIN, BlockPos.ZERO, { StructureScanner.`filters$pete` }, { StructureScanner.`colors$pete` }, pattern {
        block(Blocks.NETHERRACK)
        block(Blocks.FIRE)
        block(Blocks.IRON_BARS)
        block(Blocks.AIR, 7)
    }),

    ODAWA(StructureScannerQuarter.JUNGLE, BlockPos.ZERO, { StructureScanner.`filters$odawa` }, { StructureScanner.`colors$odawa` }, pattern {
        block(Blocks.JUNGLE_LOG)
        block(Blocks.SPRUCE_STAIRS, 2)
        block(Blocks.JUNGLE_LOG)
        block(Blocks.SPRUCE_STAIRS, 2)
        block(Blocks.JUNGLE_LOG, 3)
        block(Blocks.HAY_BLOCK)
        //~ if >= 26.2 'Blocks.YELLOW_TERRACOTTA' -> 'Blocks.DYED_TERRACOTTA.yellow()'
        block(Blocks.YELLOW_TERRACOTTA)
    }),

    GOLDEN_DRAGON(StructureScannerQuarter.ANY, BlockPos(0, -3, 5), { StructureScanner.`filters$dragon` }, { StructureScanner.`colors$dragon` }, pattern {
        block(Blocks.STONE)
        //~ if >= 26.2 'Blocks.RED_TERRACOTTA' -> 'Blocks.DYED_TERRACOTTA.red()'
        block(Blocks.RED_TERRACOTTA, 3)
        block(Blocks.PLAYER_HEAD)
        //~ if >= 26.2 'Blocks.RED_WOOL' -> 'Blocks.WOOL.red()'
        block(Blocks.RED_WOOL)
    }),

    WORM_FISHING(StructureScannerQuarter.WORM_FISHING, BlockPos.ZERO, { StructureScanner.`filters$worms` }, { StructureScanner.`colors$worms` }, pattern {
        block(Blocks.LAVA)
        block(Blocks.AIR)
    });

    val display: String = StringFormatter.titleCased(name)

    val entry: Int by lazy {
        pattern.indexOfFirst { it.block != null && it.block !in common }.takeIf { it >= 0 } ?: pattern.indexOfFirst { it.block != null }
    }

    val checks: IntArray by lazy {
        pattern.indices.filter { it != entry && pattern[it].block != null }.toIntArray()
    }

    val first: Block by lazy {
        pattern[entry].block!!
    }

    companion object {
        private val common = setOf(
            Blocks.STONE, Blocks.AIR, Blocks.STONE_BRICKS, Blocks.COBBLESTONE, Blocks.BEDROCK,
            //~ if >= 26.2 'Blocks.RED_TERRACOTTA' -> 'Blocks.DYED_TERRACOTTA.red()'
            //~ if >= 26.2 'Blocks.LIGHT_GRAY_TERRACOTTA' -> 'Blocks.DYED_TERRACOTTA.lightGray()'
            Blocks.LAVA, Blocks.BARRIER, Blocks.CLAY, Blocks.LIGHT_GRAY_TERRACOTTA, Blocks.RED_TERRACOTTA,
            Blocks.POLISHED_GRANITE, Blocks.POLISHED_ANDESITE, Blocks.DARK_OAK_STAIRS, Blocks.NETHERRACK
        )
    }
}
