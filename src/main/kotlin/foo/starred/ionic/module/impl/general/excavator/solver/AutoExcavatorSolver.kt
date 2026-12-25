package foo.starred.ionic.module.impl.general.excavator.solver

import com.google.gson.JsonObject
import foo.starred.ionic.annotation.impl.LoadableIonicModule
import foo.starred.ionic.api.network.http.NetworkAPI.request
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.abs

@LoadableIonicModule
object AutoExcavatorSolver {
    private val fossils = ConcurrentHashMap<Int, LongArray>()
    private val counts = LongArray(54)

    init {
        "https://data.starred.foo/ionic/excavator.json".request {
            success<JsonObject> { json ->
                for ((tiles, value) in json.entrySet()) {
                    val array = value.asJsonArray

                    fossils[tiles.toInt()] = LongArray(array.size()) {
                        array[it].asLong
                    }
                }
            }
        }
    }

    fun solve(dirt: Long, fossil: Long, invalid: Long, progress: Double?, max: Int, loot: Boolean): Int {
        if (dirt == 0L) return -1
        if (fossils.isEmpty()) return -1

        val revealed = fossil.countOneBits()
        val misses = invalid.countOneBits()
        var total = accumulate(dirt, fossil, invalid, revealed, misses, max, progress)

        if (total == 0 && fossil != 0L && progress != null) {
            total = accumulate(dirt, fossil, invalid, revealed, misses, max, null)
        }

        var best = -1
        var score = 0L
        var bits = dirt

        while (bits != 0L) {
            val slot = bits.countTrailingZeroBits()
            val count = counts[slot]

            if (count > score) {
                best = slot
                score = count
            }

            bits = bits and (bits - 1L)
        }

        if (best != -1) {
            return best
        }

        if (total == 0 && loot) {
            return dirt.countTrailingZeroBits()
        }

        return -1
    }

    private fun accumulate(dirt: Long, fossil: Long, invalid: Long, revealed: Int, misses: Int, max: Int, progress: Double?): Int {
        counts.fill(0L)

        var total = 0
        for ((tiles, masks) in fossils) {
            if (revealed > tiles) continue
            if (!matches(tiles, revealed, progress)) continue

            val slack = (max - tiles - misses).coerceIn(0, 15)
            val weight = if (fossil == 0L) 1L shl ((15 - slack) * 2) else 1L

            for (mask in masks) {
                if (mask and invalid != 0L) continue
                if (mask and fossil != fossil) continue

                total++

                var bits = mask and dirt
                while (bits != 0L) {
                    counts[bits.countTrailingZeroBits()] += weight
                    bits = bits and (bits - 1L)
                }
            }
        }

        return total
    }

    private fun matches(tiles: Int, revealed: Int, progress: Double?): Boolean {
        if (progress == null) return true
        if (revealed == 0) return true

        return abs(progress - revealed * 100.0 / tiles) < 0.25
    }
}
