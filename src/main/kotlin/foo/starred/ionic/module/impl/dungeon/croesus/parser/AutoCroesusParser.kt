package foo.starred.ionic.module.impl.dungeon.croesus.parser

import com.google.gson.JsonObject
import foo.starred.ionic.annotation.impl.LoadableIonicModule
import foo.starred.ionic.api.network.http.NetworkAPI.request
import foo.starred.ionic.api.skyblock.price.impl.PriceAPI.price
import foo.starred.ionic.module.impl.dungeon.croesus.data.CroesusChestData
import foo.starred.kontext.api.format.extension.roman.parseRomanNumeral
import foo.starred.kontext.api.format.extension.string.stripped
import foo.starred.kontext.api.item.extension.get
import foo.starred.kontext.api.item.resolver.impl.GenericKontextItemDataResolver
import net.minecraft.network.chat.Component
import net.minecraft.world.item.ItemStack
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.roundToLong

@LoadableIonicModule
object AutoCroesusParser {
    private val chests = Regex("""^(Wood|Gold|Diamond|Emerald|Obsidian|Bedrock)$""")
    private val books = Regex("""^Enchanted Book \(([\w '-]+) ([IVX]+)\)$""")
    private val essences = Regex("""^(Wither|Undead) Essence x(\d+)$""")
    private val costs = Regex("""^([\d,]+) Coins$""")

    private val special = ConcurrentHashMap<String, String>()
    private val always = ConcurrentHashMap.newKeySet<String>()
    private val worthless = ConcurrentHashMap.newKeySet<String>()

    init {
        "https://data.starred.foo/ionic/croesus.json".request {
            success<JsonObject> { json ->
                json.getAsJsonObject("special")?.entrySet()?.forEach { (key, element) ->
                    special[key] = element.asString
                }

                json.getAsJsonArray("always")?.forEach {
                    always += it.asString
                }

                json.getAsJsonArray("worthless")?.forEach {
                    worthless += it.asString
                }
            }
        }
    }

    fun parse(stack: ItemStack, slot: Int, instant: Boolean): CroesusChestData? {
        if (stack.isEmpty) return null

        val name = chests.matchEntire(stack.hoverName.stripped())?.groupValues?.get(1) ?: return null
        val lore = stack.get<GenericKontextItemDataResolver.LORE, List<Component>>()?.map { it.stripped() } ?: return null
        if (lore.isEmpty()) return null

        var opened = false
        var buy = false
        var total = 0L
        var cost = 0L

        fun add(id: String) {
            if (id in always) buy = true
            if (id !in worthless) total += value(id, instant).roundToLong()
        }

        for (index in lore.indices) {
            val line = lore[index]
            if (line == "Contents") continue
            if (line.isBlank()) continue

            if (line == "Already opened!") {
                opened = true
                break
            }

            if (line == "Cost") {
                cost = costs.matchEntire(lore.getOrNull(index + 1) ?: "")?.groupValues?.get(1)?.replace(",", "")?.toLongOrNull() ?: 0L

                if (lore.getOrNull(index + 2) == "Dungeon Chest Key") {
                    cost += value("DUNGEON_CHEST_KEY", instant).roundToLong()
                }

                break
            }

            val enchant = books.matchEntire(line)?.groupValues
            if (enchant != null) {
                val tier = enchant[2].parseRomanNumeral() ?: continue
                val clean = enchant[1].uppercase().replace(" ", "_")
                val normal = "ENCHANTMENT_${clean}_$tier"

                add(normal.takeIf { it in worthless || it.price() != null } ?: "ENCHANTMENT_ULTIMATE_${clean}_$tier")
                continue
            }

            val match = essences.matchEntire(line)?.groupValues
            if (match != null) {
                total += ((match[2].toIntOrNull() ?: continue) * value("ESSENCE_${match[1].uppercase()}", instant)).roundToLong()
                continue
            }

            val raw = line.uppercase().replace("- ", "").replace("'", "").replace(" ", "_")
            add(special[raw] ?: raw)
        }

        return CroesusChestData(name, slot, total - cost, cost, opened, buy)
    }

    fun value(id: String, instant: Boolean): Double {
        val price = id.price() ?: return 0.0
        val bazaar = price.bazaar ?: return price.auction?.bin?.toDouble() ?: 0.0
        if (instant) return bazaar.sell

        return bazaar.buyOffer
    }
}
