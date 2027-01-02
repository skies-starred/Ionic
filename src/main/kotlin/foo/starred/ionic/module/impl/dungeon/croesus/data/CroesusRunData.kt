package foo.starred.ionic.module.impl.dungeon.croesus.data

import foo.starred.ionic.api.dungeon.data.DungeonFloor

data class CroesusRunData(
    val slot: Int,
    val index: Int,
    val page: Int,
    val floor: DungeonFloor,
    var rerolled: Boolean = false
)
