@file:Suppress("ObjectPropertyName", "Unused")

package foo.starred.ionic.module.impl.render.safari.impl

import foo.starred.ionic.annotation.impl.IonicModuleScope
import foo.starred.ionic.annotation.impl.LoadableIonicModule
import foo.starred.ionic.api.location.island.impl.PresetSkyBlockIsland
import foo.starred.ionic.config.dsl.impl.category.ConfigCategory
import foo.starred.ionic.event.impl.EntityEvent
import foo.starred.ionic.event.impl.LocationEvent
import foo.starred.ionic.event.impl.PacketEvent
import foo.starred.ionic.event.impl.TickEvent
import foo.starred.ionic.event.impl.WorldRenderEvent
import foo.starred.ionic.module.base.Module
import foo.starred.ionic.module.impl.render.safari.data.biome.SafariBiomeData
import foo.starred.ionic.module.impl.render.safari.data.mob.SafariMobData
import foo.starred.ionic.module.impl.render.safari.data.tracked.SafariTrackedData
import foo.starred.kontext.abstraction.client.extension.client
import foo.starred.parallax.api.primitives.ParallaxBox
import foo.starred.parallax.api.primitives.ParallaxLine
import foo.starred.parallax.api.primitives.ParallaxText
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap
import net.minecraft.core.BlockPos
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket
import net.minecraft.world.entity.Display
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.animal.fish.TropicalFish
import net.minecraft.world.entity.animal.parrot.Parrot
import net.minecraft.world.entity.decoration.ArmorStand
import net.minecraft.world.entity.monster.Shulker
import net.minecraft.world.entity.monster.Silverfish
import net.minecraft.world.item.Items
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import java.util.concurrent.ConcurrentHashMap

@LoadableIonicModule
@IonicModuleScope(islands = [PresetSkyBlockIsland.SAFARI])
object SafariESP : Module(
    "Safari ESP",
    "ESP for Safari mobs",
    ConfigCategory.RENDER
) {
    private val depth by config.switch("Depth check")
    private val tracer by config.switch("Show tracer")
    private val name by config.switch("Show name")
    private val width by config.slider("Highlight width", 2f, 1f, 10f)

    private val floor by config.group("Floor drops")
    val `floor$enabled` by floor.switch("Enable floor drops", true)
    val `floor$only` by floor.switch("Only in current biome", true)
    val `floor$color` by floor.colorPicker("Floor drop color", 0xFF00FF00.toInt())

    private val cavern by config.group("Cavern")
    val `cavern$enabled` by cavern.switch("Enable cavern", true)
    val `cavern$only` by cavern.switch("Only in cavern", true)
    val `cavern$cavernfish` by cavern.switch("Cavernfish", true)
    val `cavern$cavernfish$color` by cavern.colorPicker("Cavernfish color", 0xFFB4641E.toInt())
    val `cavern$flitter` by cavern.switch("Flitter", true)
    val `cavern$flitter$color` by cavern.colorPicker("Flitter color", 0xFF285A6E.toInt())
    val `cavern$shyworm` by cavern.switch("Shyworm", true)
    val `cavern$shyworm$color` by cavern.colorPicker("Shyworm color", 0xFF50A032.toInt())
    val `cavern$driftling` by cavern.switch("Driftling", true)
    val `cavern$driftling$color` by cavern.colorPicker("Driftling color", 0xFF966E3C.toInt())
    val `cavern$chuckwalla` by cavern.switch("Chuckwalla", true)
    val `cavern$chuckwalla$color` by cavern.colorPicker("Chuckwalla color", 0xFF3C3228.toInt())
    val `cavern$rockmite` by cavern.switch("Rockmite", true)
    val `cavern$rockmite$color` by cavern.colorPicker("Rockmite color", 0xFFA0A0A0.toInt())
    val `cavern$scrappy` by cavern.switch("Scrappy", true)
    val `cavern$scrappy$color` by cavern.colorPicker("Scrappy color", 0xFFBE7882.toInt())
    val `cavern$snoozle` by cavern.switch("Snoozle", true)
    val `cavern$snoozle$color` by cavern.colorPicker("Snoozle color", 0xFFA02828.toInt())
    val `cavern$gemzie` by cavern.switch("Gemzie", true)
    val `cavern$gemzie$color` by cavern.colorPicker("Gemzie color", 0xFF96B4F0.toInt())

    private val forest by config.group("Forest")
    val `forest$enabled` by forest.switch("Enable forest", true)
    val `forest$only` by forest.switch("Only in forest", true)
    val `forest$foxtrot` by forest.switch("Foxtrot", true)
    val `forest$foxtrot$color` by forest.colorPicker("Foxtrot color", 0xFFF06E14.toInt())
    val `forest$bluebird` by forest.switch("Bluebird", true)
    val `forest$bluebird$color` by forest.colorPicker("Bluebird color", 0xFF1432C8.toInt())
    val `forest$honeybug` by forest.switch("Honeybug", true)
    val `forest$honeybug$color` by forest.colorPicker("Honeybug color", 0xFFF0BE1E.toInt())
    val `forest$treefrog` by forest.switch("Treefrog", true)
    val `forest$treefrog$color` by forest.colorPicker("Treefrog color", 0xFF6E825A.toInt())
    val `forest$woodchucker` by forest.switch("Woodchucker", true)
    val `forest$woodchucker$color` by forest.colorPicker("Woodchucker color", 0xFF504646.toInt())
    val `forest$fluffling` by forest.switch("Fluffling", true)
    val `forest$fluffling$color` by forest.colorPicker("Fluffling color", 0xFFE6E6E6.toInt())
    val `forest$hideonfloor` by forest.switch("Hideonfloor", true)
    val `forest$hideonfloor$color` by forest.colorPicker("Hideonfloor color", 0xFF648228.toInt())
    val `forest$parakeet` by forest.switch("Parakeet", true)
    val `forest$parakeet$color` by forest.colorPicker("Parakeet color", 0xFF5AC832.toInt())
    val `forest$macaw` by forest.switch("Macaw", true)
    val `forest$macaw$color` by forest.colorPicker("Macaw color", 0xFFD21E1E.toInt())

    private val haunted by config.group("Haunted")
    val `haunted$enabled` by haunted.switch("Enable haunted", true)
    val `haunted$only` by haunted.switch("Only in haunted", true)
    val `haunted$areita` by haunted.switch("Areita", true)
    val `haunted$areita$color` by haunted.colorPicker("Areita color", 0xFF145A5A.toInt())
    val `haunted$bloodbat` by haunted.switch("Bloodbat", true)
    val `haunted$bloodbat$color` by haunted.colorPicker("Bloodbat color", 0xFF5A281E.toInt())
    val `haunted$duplico` by haunted.switch("Duplico", true)
    val `haunted$duplico$color` by haunted.colorPicker("Duplico color", 0xFF787878.toInt())
    val `haunted$gazer` by haunted.switch("Gazer", true)
    val `haunted$gazer$color` by haunted.colorPicker("Gazer color", 0xFF1E3246.toInt())
    val `haunted$litterbug` by haunted.switch("Litterbug", true)
    val `haunted$litterbug$color` by haunted.colorPicker("Litterbug color", 0xFF8232AA.toInt())
    val `haunted$solsnatcher` by haunted.switch("Solsnatcher", true)
    val `haunted$solsnatcher$color` by haunted.colorPicker("Solsnatcher color", 0xFF323C82.toInt())
    val `haunted$gimmiegold` by haunted.switch("Gimmiegold", true)
    val `haunted$gimmiegold$color` by haunted.colorPicker("Gimmiegold color", 0xFFFFD200.toInt())
    val `haunted$hideonwall` by haunted.switch("Hideonwall", true)
    val `haunted$hideonwall$color` by haunted.colorPicker("Hideonwall color", 0xFF8C468C.toInt())
    val `haunted$hideyho` by haunted.switch("Hideyho", true)
    val `haunted$hideyho$color` by haunted.colorPicker("Hideyho color", 0xFFBEBEBE.toInt())
    val `haunted$doomspiral` by haunted.switch("Doomspiral", true)
    val `haunted$doomspiral$color` by haunted.colorPicker("Doomspiral color", 0xFF148C96.toInt())

    private val icy by config.group("Icy")
    val `icy$enabled` by icy.switch("Enable icy", true)
    val `icy$only` by icy.switch("Only in icy", true)
    val `icy$strongarm` by icy.switch("Strongarm", true)
    val `icy$strongarm$color` by icy.colorPicker("Strongarm color", 0xFFDC7814.toInt())
    val `icy$tepid` by icy.switch("Tepid", true)
    val `icy$tepid$color` by icy.colorPicker("Tepid color", 0xFFC8D2C8.toInt())
    val `icy$polaris` by icy.switch("Polaris", true)
    val `icy$polaris$color` by icy.colorPicker("Polaris color", 0xFFFFFFFF.toInt())
    val `icy$shuddersquid` by icy.switch("Shuddersquid", true)
    val `icy$shuddersquid$color` by icy.colorPicker("Shuddersquid color", 0xFF32BEB4.toInt())
    val `icy$billygoat` by icy.switch("Billygoat", true)
    val `icy$billygoat$color` by icy.colorPicker("Billygoat color", 0xFFE6DCC8.toInt())
    val `icy$mantis$shrimp` by icy.switch("Mantis shrimp", true)
    val `icy$mantis$shrimp$color` by icy.colorPicker("Mantis shrimp color", 0xFF285A64.toInt())
    val `icy$nozzlenose` by icy.switch("Nozzlenose", true)
    val `icy$nozzlenose$color` by icy.colorPicker("Nozzlenose color", 0xFF8C96AA.toInt())
    val `icy$troodon` by icy.switch("Troodon", true)
    val `icy$troodon$color` by icy.colorPicker("Troodon color", 0xFF7850BE.toInt())
    val `icy$wumpa` by icy.switch("Wumpa", true)
    val `icy$wumpa$color` by icy.colorPicker("Wumpa color", 0xFF645A5A.toInt())

    private val tracked = ConcurrentHashMap<Int, SafariTrackedData>()
    private val strings = ConcurrentHashMap<Int, Display.ItemDisplay>()
    private val counts = Long2IntOpenHashMap()
    private val drops = ConcurrentHashMap.newKeySet<AABB>()

    init {
        on<EntityEvent.Load> {
            resolve(entity)
        }

        on<EntityEvent.Unload> {
            tracked.remove(entity.id)
            strings.remove(entity.id)
        }

        on<EntityEvent.Update.Equipment> {
            if (entity !is ArmorStand) return@on
            if (slots.none { it.first == EquipmentSlot.HEAD }) return@on

            resolve(entity)
        }

        on<PacketEvent.Process.Post, ClientboundSetEntityDataPacket> {
            val entity = client.level?.getEntity(id) ?: return@on

            when (entity) {
                is Display.ItemDisplay, is Display.BlockDisplay -> if (tracked.containsKey(entity.id) || strings.containsKey(entity.id)) return@on
                is TropicalFish, is Parrot, is Shulker, is Silverfish -> Unit
                else -> return@on
            }

            resolve(entity)
        }

        on<TickEvent.Client.End> {
            if (ticks % 10 != 0) return@on

            tracked.entries.removeIf { !it.value.entity.isAlive }
            strings.entries.removeIf { !it.value.isAlive }

            scan()
        }

        on<WorldRenderEvent.Extract> {
            val player = client.player ?: return@on
            val current = SafariBiomeData.of(player.x, player.z)

            if (`floor$enabled`) {
                for (box in drops) {
                    ParallaxBox.frame(box, `floor$color`, width, depth)

                    if (tracer) {
                        ParallaxLine.tracer(box.center.toVector3f(), `floor$color`, width, depth)
                    }
                }
            }

            for (data in tracked.values) {
                val entity = data.entity
                if (!entity.isAlive) continue

                val type = data.type
                if (!type.biome.enabled()) continue
                if (!type.enabled()) continue
                if (type.biome.only() && type.biome != current) continue
                if (type == SafariMobData.ROCKMITE && entity is Silverfish && (entity.isInvisible || entity.passengers.isNotEmpty())) continue

                val box = data.box()
                val color = type.color()

                ParallaxBox.frame(box, color, width, depth)

                if (tracer) {
                    ParallaxLine.tracer(box.center.toVector3f(), color, width, depth)
                }

                if (name) {
                    val component = data.text.value ?: continue
                    val center = box.center

                    ParallaxText.component(component, Vec3(center.x, box.maxY + 0.3, center.z), depth = depth, increase = true)
                }
            }
        }

        on<LocationEvent.Server.Connect> {
            tracked.clear()
            strings.clear()
            drops.clear()
        }
    }

    private fun resolve(entity: Entity) {
        if (entity is Display.ItemDisplay && entity.itemStack.`is`(Items.STRING)) {
            tracked.remove(entity.id)
            strings[entity.id] = entity
            return
        }

        strings.remove(entity.id)

        val data = SafariMobData.resolve(entity)
        if (data == null) {
            tracked.remove(entity.id)
            return
        }

        tracked[entity.id] = data
    }

    private fun scan() {
        if (!`floor$enabled`) {
            drops.clear()
            return
        }

        if (strings.isEmpty()) {
            drops.clear()
            return
        }

        val player = client.player ?: return
        val current = if (`floor$only`) SafariBiomeData.of(player.x, player.z) else null

        counts.clear()
        for (entity in strings.values) {
            if (!entity.isAlive) continue
            if (current != null && SafariBiomeData.of(entity.x, entity.z) != current) continue

            counts.addTo(entity.blockPosition().asLong(), 1)
        }

        drops.clear()
        val iterator = counts.long2IntEntrySet().fastIterator()
        while (iterator.hasNext()) {
            val entry = iterator.next()
            if (entry.intValue < 3) continue

            val packed = entry.longKey
            val x = BlockPos.getX(packed).toDouble()
            val y = BlockPos.getY(packed) + 1.0
            val z = BlockPos.getZ(packed).toDouble()

            drops += AABB(x, y, z, x + 1.0, y, z + 1.0)
        }
    }
}
