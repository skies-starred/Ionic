package foo.starred.ionic.api.skyblock.mayor.impl

import com.google.gson.JsonElement
import com.google.gson.JsonObject
import foo.starred.ionic.annotation.impl.LoadableIonicModule
import foo.starred.ionic.api.network.http.NetworkAPI.request
import foo.starred.ionic.api.skyblock.mayor.enums.MayorCandidate
import foo.starred.ionic.api.skyblock.mayor.enums.MayorPerk
import foo.starred.ionic.api.time.IonicScheduler
import foo.starred.kontext.api.data.Observable
import java.util.EnumSet
import kotlin.time.Duration.Companion.minutes

@LoadableIonicModule
object MayorAPI {
    val mayor: Observable<MayorCandidate?> = Observable(null)
    val minister: Observable<MayorCandidate?> = Observable(null)
    val perks: Observable<Set<MayorPerk>> = Observable(emptySet())

    init {
        fetch()

        IonicScheduler.repeatTimer(10.minutes, 10.minutes) {
            fetch()
        }
    }

    fun fetch() {
        "https://api.hypixel.net/v2/resources/skyblock/election".request {
            success<JsonObject> { json ->
                if (json.get("success")?.asBoolean != true) return@success

                val mayor1 = json.get("mayor")?.takeIf { it.isJsonObject }?.asJsonObject ?: return@success
                val minister1 = mayor1.get("minister")?.takeIf { it.isJsonObject }?.asJsonObject

                val perks1 = EnumSet.noneOf(MayorPerk::class.java).apply {
                    mayor1.get("perks")?.takeIf { it.isJsonArray }?.asJsonArray?.forEach {
                        add(perk(it) ?: return@forEach)
                    }

                    add(perk(minister1?.get("perk")) ?: return@apply)
                }

                perks.value = perks1
                mayor.value = mayor1.get("name")?.asString?.let { MayorCandidate.get(it) }
                minister.value = minister1?.get("name")?.asString?.let { MayorCandidate.get(it) }
            }
        }
    }

    private fun perk(element: JsonElement?): MayorPerk? {
        val json = element?.takeIf { it.isJsonObject }?.asJsonObject ?: return null
        val name = json.get("name")?.asString ?: return null

        return MayorPerk.get(name)
    }
}
