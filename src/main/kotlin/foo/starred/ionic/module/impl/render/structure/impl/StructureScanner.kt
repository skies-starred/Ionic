@file:Suppress("ObjectPropertyName", "Unused")

package foo.starred.ionic.module.impl.render.structure.impl

import foo.starred.ionic.annotation.impl.IonicModuleScope
import foo.starred.ionic.annotation.impl.LoadableIonicModule
import foo.starred.ionic.api.location.island.impl.PresetSkyBlockIsland
import foo.starred.ionic.api.messaging.impl.MessagingAPI.displayAsMod
import foo.starred.ionic.config.dsl.impl.category.ConfigCategory
import foo.starred.ionic.event.impl.LevelEvent
import foo.starred.ionic.event.impl.LocationEvent
import foo.starred.ionic.event.impl.WorldRenderEvent
import foo.starred.ionic.module.base.Module
import foo.starred.ionic.module.impl.render.structure.data.type.impl.StructureScannerTypes
import foo.starred.kontext.api.format.extension.color.alpha
import foo.starred.parallax.api.primitives.ParallaxBox
import foo.starred.parallax.api.primitives.ParallaxText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import net.minecraft.core.BlockPos
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.chunk.LevelChunk
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import java.util.concurrent.ConcurrentHashMap

@LoadableIonicModule
@IonicModuleScope(islands = [PresetSkyBlockIsland.CRYSTAL_HOLLOWS])
object StructureScanner : Module(
    "Structure scanner",
    "Scans crystal hollows structures",
    ConfigCategory.RENDER
) {
    private val render by config.switch("Render waypoint", true)
    private val message by config.switch("Alert message", true)

    private val filters by config.group("Filters")
    val `filters$king` by filters.switch("Find king", true)
    val `filters$queen` by filters.switch("Find queen", true)
    val `filters$divan` by filters.switch("Find divan", true)
    val `filters$city` by filters.switch("Find city", true)
    val `filters$temple` by filters.switch("Find temple", true)
    val `filters$bal` by filters.switch("Find bal", true)
    val `filters$corleone$dock` by filters.switch("Find corleone dock", true)
    val `filters$corleone$hole` by filters.switch("Find corleone hole", true)
    val `filters$guardian$spiral` by filters.switch("Find key guardian spiral", true)
    val `filters$guardian$tower` by filters.switch("Find key guardian tower", true)
    val `filters$xalx` by filters.switch("Find xalx", true)
    val `filters$pete` by filters.switch("Find pete", true)
    val `filters$odawa` by filters.switch("Find odawa", true)
    val `filters$dragon` by filters.switch("Find golden dragon", true)
    val `filters$worms` by filters.switch("Find worm fishing", true)

    private val colors by config.group("Colors")
    val `colors$king` by colors.colorPicker("King color", 0xFFFFAA00.toInt())
    val `colors$queen` by colors.colorPicker("Queen color", 0xFFFFAA00.toInt())
    val `colors$divan` by colors.colorPicker("Divan color", 0xFF00AA00.toInt())
    val `colors$city` by colors.colorPicker("City color", 0xFF55FFFF.toInt())
    val `colors$temple` by colors.colorPicker("Temple color", 0xFFAA00AA.toInt())
    val `colors$bal` by colors.colorPicker("Bal color", 0xFFFFFF55.toInt())
    val `colors$corleone` by colors.colorPicker("Corleone color", 0xFF55FF55.toInt())
    val `colors$guardian` by colors.colorPicker("Key guardian color", 0xFFAA00AA.toInt())
    val `colors$xalx` by colors.colorPicker("Xalx color", 0xFF506E00.toInt())
    val `colors$pete` by colors.colorPicker("Pete color", 0xFF6E2A00.toInt())
    val `colors$odawa` by colors.colorPicker("Odawa color", 0xFFAAAAAA.toInt())
    val `colors$dragon` by colors.colorPicker("Golden dragon color", 0xFFFFFFFF.toInt())
    val `colors$worms` by colors.colorPicker("Worm fishing color", 0xFFFF5555.toInt())

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default.limitedParallelism(1))

    private val scanned = ConcurrentHashMap<StructureScannerTypes, BlockPos>()
    private val hashes: MutableSet<Long> = ConcurrentHashMap.newKeySet()

    init {
        on<LevelEvent.Chunk.Load> {
            val x = chunk.pos.x
            val z = chunk.pos.z
            val west = x shl 4
            val north = z shl 4

            if (west + 15 < 201 || west > 824 || north + 15 < 201 || north > 824) return@on
            if (StructureScannerTypes.entries.none { it.enabled() && !scanned.containsKey(it) }) return@on

            val hash = (x.toLong() shl 32) or (z.toLong() and 0xFFFFFFFFL)
            if (!hashes.add(hash)) return@on

            val chunk = chunk
            scope.launch {
                scan(chunk)
            }
        }

        on<LocationEvent.Server.Connect> {
            reset()
        }

        on<WorldRenderEvent.Extract> {
            if (!render) return@on

            for ((structure, vec3) in scanned) {
                val color = structure.color()
                val aabb = AABB(vec3)

                ParallaxBox.fill(aabb, color.alpha(0.5f), false)
                ParallaxBox.frame(aabb, color, 2f, false)

                ParallaxText.string(structure.display, Vec3.atCenterOf(vec3).add(0.0, 1.5, 0.0), depth = false, shadow = true, increase = true)
            }
        }
    }

    private fun CoroutineScope.scan(chunk: LevelChunk) {
        val origin = chunk.pos
        val west = origin.x shl 4
        val north = origin.z shl 4

        val candidates = StructureScannerTypes.entries.filter { it.enabled() && !scanned.containsKey(it) && it.quarter.maybe(origin.x, origin.z) }.groupBy { it.first }
        if (candidates.isEmpty()) return

        val cursor = BlockPos.MutableBlockPos()
        var remaining = candidates.values.sumOf { it.size }

        for (index in 0 until chunk.sectionsCount) {
            ensureActive()

            val base = chunk.getSectionYFromSectionIndex(index) shl 4
            if (base > 170) break

            val section = chunk.getSection(index)
            if (section.hasOnlyAir()) continue
            if (!section.maybeHas { it.block in candidates }) continue

            for (y0 in 0..15) {
                val y1 = base + y0
                if (y1 > 170) break

                for (z0 in 0..15) {
                    for (x0 in 0..15) {
                        val state = section.getBlockState(x0, y0, z0)
                        if (state.isAir) continue

                        val structures = candidates[state.block] ?: continue
                        val x1 = west + x0
                        val z1 = north + z0

                        for (structure in structures) {
                            if (scanned.containsKey(structure)) continue
                            if (!matches(chunk, structure, state, cursor, x1, y1, z1)) continue
                            if (!isActive) return

                            val target = BlockPos(x1, y1 - structure.entry, z1).offset(structure.offset)
                            if (scanned.putIfAbsent(structure, target) != null) continue

                            if (message) {
                                "<${structure.color()}>${structure.display} <white>found at x: ${target.x}, y: ${target.y}, z: ${target.z}".displayAsMod()
                            }

                            if (--remaining == 0) {
                                return
                            }
                        }
                    }
                }
            }
        }
    }

    private fun matches(chunk: LevelChunk, structure: StructureScannerTypes, state: BlockState, cursor: BlockPos.MutableBlockPos, x0: Int, y0: Int, z0: Int): Boolean {
        val pattern = structure.pattern
        val entry = structure.entry
        val base = y0 - entry

        if (!structure.quarter.test(x0, base, z0)) return false
        if (!pattern[entry].matches(state)) return false

        for (index in structure.checks) {
            cursor.set(x0, base + index, z0)
            if (!pattern[index].matches(chunk.getBlockState(cursor))) return false
        }

        return true
    }

    private fun reset() {
        scope.coroutineContext.cancelChildren()
        scanned.clear()
        hashes.clear()
    }
}
