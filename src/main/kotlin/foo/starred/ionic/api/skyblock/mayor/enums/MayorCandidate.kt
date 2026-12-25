package foo.starred.ionic.api.skyblock.mayor.enums

import foo.starred.ionic.api.skyblock.mayor.impl.MayorAPI
import foo.starred.kontext.api.data.Observable
import foo.starred.kontext.api.data.Observable.Companion.or
import foo.starred.kontext.api.format.impl.string.StringFormatter

enum class MayorCandidate {
    AATROX,
    COLE,
    DIANA,
    DIAZ,
    FINNEGAN,
    FOXY,
    MARINA,
    PAUL,

    JERRY,
    DERPY,
    SCORPIUS,
    AURA;

    val display: String = StringFormatter.titleCased(name)

    val active: Observable<Boolean> by lazy {
        mayor or minister
    }

    val mayor: Observable<Boolean> by lazy {
        MayorAPI.mayor.map { it == this }
    }

    val minister: Observable<Boolean> by lazy {
        MayorAPI.minister.map { it == this }
    }

    companion object {
        fun get(name: String): MayorCandidate? {
            return entries.find { it.display.equals(name, true) }
        }
    }
}
