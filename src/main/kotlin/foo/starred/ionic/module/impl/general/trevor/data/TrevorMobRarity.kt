package foo.starred.ionic.module.impl.general.trevor.data

import foo.starred.ionic.api.skyblock.mayor.enums.MayorCandidate
import foo.starred.ionic.module.impl.general.trevor.impl.TrevorHelper.`color$elusive`
import foo.starred.ionic.module.impl.general.trevor.impl.TrevorHelper.`color$endangered`
import foo.starred.ionic.module.impl.general.trevor.impl.TrevorHelper.`color$trackable`
import foo.starred.ionic.module.impl.general.trevor.impl.TrevorHelper.`color$undetected`
import foo.starred.ionic.module.impl.general.trevor.impl.TrevorHelper.`color$untrackable`

enum class TrevorMobRarity(val normal: Float) {
    TRACKABLE(100f),
    UNTRACKABLE(500f),
    UNDETECTED(1000f),
    ENDANGERED(5000f),
    ELUSIVE(10000f);

    val hp: Float
        get() = if (MayorCandidate.DERPY.mayor.value) normal * 2 else normal

    val color: Int
        get() = when (this) {
            TRACKABLE -> `color$trackable`
            UNTRACKABLE -> `color$untrackable`
            UNDETECTED -> `color$undetected`
            ENDANGERED -> `color$endangered`
            ELUSIVE -> `color$elusive`
        }

    companion object {
        fun get(string: String): TrevorMobRarity? {
            return entries.find { it.name.equals(string, false) }
        }
    }
}
