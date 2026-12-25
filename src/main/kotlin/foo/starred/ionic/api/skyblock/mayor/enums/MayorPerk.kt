package foo.starred.ionic.api.skyblock.mayor.enums

import foo.starred.ionic.api.skyblock.mayor.impl.MayorAPI
import foo.starred.kontext.api.data.Observable
import foo.starred.kontext.api.format.impl.string.StringFormatter

enum class MayorPerk(val mayor: MayorCandidate, display: String? = null) {
    SLASHED_PRICING(MayorCandidate.AATROX, "SLASHED Pricing"),
    SLAYER_XP_BUFF(MayorCandidate.AATROX),
    PATHFINDER(MayorCandidate.AATROX),

    PROSPECTION(MayorCandidate.COLE),
    MINING_XP_BUFF(MayorCandidate.COLE),
    MINING_FIESTA(MayorCandidate.COLE),
    MOLTEN_FORGE(MayorCandidate.COLE),

    HUNTRESS_INTUITION(MayorCandidate.DIANA, "Huntress' Intuition"),
    MYTHOLOGICAL_RITUAL(MayorCandidate.DIANA),
    PET_XP_BUFF(MayorCandidate.DIANA),
    SHARING_IS_CARING(MayorCandidate.DIANA),

    SHOPPING_SPREE(MayorCandidate.DIAZ),
    VOLUME_TRADING(MayorCandidate.DIAZ),
    STOCK_EXCHANGE(MayorCandidate.DIAZ),
    LONG_TERM_INVESTMENT(MayorCandidate.DIAZ),

    GRAND_FEAST(MayorCandidate.FINNEGAN),
    GOATED(MayorCandidate.FINNEGAN),
    BLOOMING_BUSINESS(MayorCandidate.FINNEGAN),
    PEST_ERADICATOR(MayorCandidate.FINNEGAN),

    SWEET_BENEVOLENCE(MayorCandidate.FOXY),
    A_TIME_FOR_GIVING(MayorCandidate.FOXY),
    CHIVALROUS_CARNIVAL(MayorCandidate.FOXY),
    EXTRA_EVENT(MayorCandidate.FOXY),

    FISHING_XP_BUFF(MayorCandidate.MARINA),
    LUCK_OF_THE_SEA(MayorCandidate.MARINA, "Luck of the Sea 2.0"),
    FISHING_FESTIVAL(MayorCandidate.MARINA),
    DOUBLE_TROUBLE(MayorCandidate.MARINA),

    MARAUDER(MayorCandidate.PAUL),
    EZPZ(MayorCandidate.PAUL),
    BENEDICTION(MayorCandidate.PAUL),

    PERKPOCALYPSE(MayorCandidate.JERRY),
    STATSPOCALYPSE(MayorCandidate.JERRY),
    JERRYPOCALYPSE(MayorCandidate.JERRY),

    TURBO_MINIONS(MayorCandidate.DERPY, "TURBO MINIONS!!!"),
    QUAD_TAXES(MayorCandidate.DERPY, "QUAD TAXES!!!"),
    DOUBLE_MOBS_HP(MayorCandidate.DERPY, "DOUBLE MOBS HP!!!"),
    MOAR_SKILLZ(MayorCandidate.DERPY, "MOAR SKILLZ!!!"),

    BRIBE(MayorCandidate.SCORPIUS),
    DARKER_AUCTIONS(MayorCandidate.SCORPIUS),

    FUNDRAISING(MayorCandidate.AURA),
    MINION_UNION(MayorCandidate.AURA),
    UNIVERSAL_INCOME(MayorCandidate.AURA),
    WORK_BETTER(MayorCandidate.AURA),
    WORK_HARDER(MayorCandidate.AURA),
    WORK_SMARTER(MayorCandidate.AURA);

    val display = display ?: StringFormatter.titleCased(name)

    val active: Observable<Boolean> by lazy {
        MayorAPI.perks.map { this in it }
    }

    companion object {
        fun get(name: String): MayorPerk? {
            return entries.find { it.display.equals(name, true) }
        }
    }
}
