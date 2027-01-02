package foo.starred.ionic.api.skyblock.price.impl

import com.google.gson.JsonObject
import foo.starred.ionic.annotation.impl.LoadableIonicModule
import foo.starred.ionic.api.network.http.NetworkAPI.request
import foo.starred.ionic.api.skyblock.price.data.AuctionPriceData
import foo.starred.ionic.api.skyblock.price.data.BazaarPriceData
import foo.starred.ionic.api.skyblock.price.data.GenericPriceData
import foo.starred.ionic.api.time.IonicScheduler
import foo.starred.kontext.api.item.extension.get
import foo.starred.kontext.api.item.resolver.impl.GenericKontextItemDataResolver
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap
import net.minecraft.world.item.ItemStack
import kotlin.time.Duration.Companion.minutes

@LoadableIonicModule
object PriceAPI {
    @Volatile
    var auctions = Int2ObjectOpenHashMap<AuctionPriceData>()
        private set

    @Volatile
    var bazaar = Int2ObjectOpenHashMap<BazaarPriceData>()
        private set

    init {
        fetch()

        IonicScheduler.repeatTimer(30.minutes, 30.minutes) {
            fetch()
        }
    }

    fun fetch() {
        "https://api.starred.foo/prices".request(log = false) {
            success<JsonObject> { json ->
                val ah = json.get("auction_house")?.takeIf { it.isJsonObject }?.asJsonObject ?: return@success
                val bz = json.get("bazaar")?.takeIf { it.isJsonObject }?.asJsonObject ?: return@success

                val auctions1 = Int2ObjectOpenHashMap<AuctionPriceData>(ah.size())
                for ((key, value) in ah.entrySet()) {
                    val json = value.asJsonObject
                    auctions1[key.hashCode()] = AuctionPriceData(json["lbin"].asLong, json["p3d"].asLong, json["p7d"].asLong)
                }

                val bazaar1 = Int2ObjectOpenHashMap<BazaarPriceData>(bz.size())
                for ((key, value) in bz.entrySet()) {
                    val json = value.asJsonObject
                    bazaar1[key.hashCode()] = BazaarPriceData(json["ib"].asDouble, json["is"].asDouble, json["tb"].asDouble, json["ts"].asDouble)
                }

                auctions = auctions1
                bazaar = bazaar1
            }
        }
    }

    fun ItemStack.price(): GenericPriceData? {
        return get<GenericKontextItemDataResolver.ID, String>()?.price()
    }

    fun String.price(): GenericPriceData? {
        val hash = hashCode()
        val auction = auctions[hash]
        val item = bazaar[hash]

        if (auction == null && item == null) return null
        return GenericPriceData(auction, item)
    }
}
