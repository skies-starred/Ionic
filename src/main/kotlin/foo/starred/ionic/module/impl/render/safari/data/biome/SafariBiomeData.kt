package foo.starred.ionic.module.impl.render.safari.data.biome

import foo.starred.ionic.module.impl.render.safari.impl.SafariESP

enum class SafariBiomeData(
    val enabled: () -> Boolean,
    val only: () -> Boolean
) {
    CAVERN({ SafariESP.`cavern$enabled` }, { SafariESP.`cavern$only` }),
    FOREST({ SafariESP.`forest$enabled` }, { SafariESP.`forest$only` }),
    HAUNTED({ SafariESP.`haunted$enabled` }, { SafariESP.`haunted$only` }),
    ICY({ SafariESP.`icy$enabled` }, { SafariESP.`icy$only` });

    companion object {
        fun of(x: Double, z: Double): SafariBiomeData? {
            if (x < -200.0) return null
            if (x > 100.0) return null
            if (z < -150.0) return null
            if (z > 150.0) return null

            return when {
                x < -50.0 && z >= 0.0 -> CAVERN
                x >= -50.0 && z >= 0.0 -> FOREST
                x >= -50.0 -> HAUNTED
                else -> ICY
            }
        }
    }
}
