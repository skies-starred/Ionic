package foo.starred.ionic.api.dungeon.data

enum class DungeonFloor(val boss: String) {
    E("The Watcher"),

    F1("Bonzo"),
    F2("Scarf"),
    F3("The Professor"),
    F4("Thorn"),
    F5("Livid"),
    F6("Sadan"),
    F7("Necron"),

    M1("Bonzo"),
    M2("Scarf"),
    M3("The Professor"),
    M4("Thorn"),
    M5("Livid"),
    M6("Sadan"),
    M7("Necron");

    val master: Boolean = ordinal > 7

    val floor: Int = if (master) ordinal - 7 else ordinal

    companion object {
        fun get(name: String): DungeonFloor? {
            return entries.find { it.name.equals(name, true) }
        }
    }
}
