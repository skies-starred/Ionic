package foo.starred.ionic.module.impl.render.structure.data.quarter

enum class StructureScannerQuarter(
    val x: IntRange = Int.MIN_VALUE..Int.MAX_VALUE,
    val y: IntRange = Int.MIN_VALUE..Int.MAX_VALUE,
    val z: IntRange = Int.MIN_VALUE..Int.MAX_VALUE
) {
    NUCLEUS(x = 449..576, z = 449..576),
    JUNGLE(x = Int.MIN_VALUE..576, z = Int.MIN_VALUE..576),
    PRECURSOR(x = 449..Int.MAX_VALUE, z = 449..Int.MAX_VALUE),
    GOBLIN(x = Int.MIN_VALUE..576, z = 449..Int.MAX_VALUE),
    MITHRIL(x = 449..Int.MAX_VALUE, z = Int.MIN_VALUE..576),
    MAGMA(y = Int.MIN_VALUE..79),
    WORM_FISHING(x = 513..Int.MAX_VALUE, y = 80..Int.MAX_VALUE, z = 513..Int.MAX_VALUE),
    ANY;

    fun test(x: Int, y: Int, z: Int): Boolean {
        return x in this.x && y in this.y && z in this.z
    }

    fun maybe(x0: Int, z0: Int): Boolean {
        val x1 = x0 shl 4
        val z1 = z0 shl 4
        return x.first <= x1 + 15 && x.last >= x1 && z.first <= z1 + 15 && z.last >= z1
    }
}
