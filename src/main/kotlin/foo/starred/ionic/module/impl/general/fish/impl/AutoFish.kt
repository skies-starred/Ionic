@file:Suppress("ObjectPrivatePropertyName")

package foo.starred.ionic.module.impl.general.fish.impl

import foo.starred.ionic.annotation.impl.IonicModuleScope
import foo.starred.ionic.annotation.impl.LoadableIonicModule
import foo.starred.ionic.api.location.island.impl.PresetSkyBlockIsland
import foo.starred.ionic.api.player.generic.GenericPlayerAPI
import foo.starred.ionic.api.time.IonicScheduler
import foo.starred.ionic.config.dsl.impl.category.ConfigCategory
import foo.starred.ionic.event.impl.EntityEvent
import foo.starred.ionic.event.impl.TickEvent
import foo.starred.ionic.module.base.Module
import foo.starred.ionic.module.impl.general.fish.extra.AutoFishPetSwap
import foo.starred.kbus.extensions.runWhen
import foo.starred.kontext.abstraction.client.extension.client
import foo.starred.kontext.api.format.extension.string.stripped
import foo.starred.kontext.api.item.extension.get
import foo.starred.kontext.api.item.resolver.impl.GenericKontextItemDataResolver
import net.minecraft.tags.FluidTags
import net.minecraft.world.entity.projectile.FishingHook
import net.minecraft.world.item.Items
import net.minecraft.world.level.ClipContext
import net.minecraft.world.phys.HitResult

@LoadableIonicModule
@IonicModuleScope(skyblock = true)
object AutoFish : Module(
    "Auto fish",
    "Helper features for fishing.",
    ConfigCategory.GENERAL
) {
    private val pull by config.group("Auto pull", false)
    private val `pull$enabled` by pull.switch("Enable auto pull", true)
    private val `pull$delay` by pull.slider("Delay", 1, 0, 5, "ticks")
    private val `pull$variance` by pull.slider("Delay variance", 0, 0, 3, "ticks")

    private val recast by config.group("Auto recast", false)
    private val `recast$enabled` = recast.switch("Enable auto recast").description("Checks if the fishing rod is already being used, and uses it if not").unique($$"recast$enabled")
    private val `recast$check` by recast.switch("Recast check")
    private val `recast$checkInterval` by recast.slider("Check interval", 300, 1, 600, "ticks")
    private val `recast$delay` by recast.slider("Recast delay", 4, 0, 10, "ticks")
    private val `recast$variance` by recast.slider("Delay variance", 0, 0, 5, "ticks")

    val ability by config.group("Auto ability", false)
    val frozen by config.group("Auto frozen blaze", false)
    val petswap by config.group("Auto pet swap", false)

    private val blacklist = setOf("SOUL_WHIP", "FLAMING_FLAY", "GRAPPLING_HOOK")

    private var bobber: FishingHook? = null

    var paused: Boolean = false

    init {
        on<EntityEvent.Load> {
            val entity = entity as? FishingHook ?: return@on
            val player = client.player ?: return@on

            if (entity.owner != player) return@on
            if (!check()) return@on

            paused = false
            bobber = entity
            AutoFishPetSwap.swap(entity)
        }

        on<EntityEvent.Update.Named> {
            if (!`pull$enabled`) return@on

            val hook = bobber ?: return@on
            if (component.stripped() != "!!!") return@on
            if (entity.distanceTo(hook) > 2f) return@on

            IonicScheduler.sequence {
                client(`pull$delay` + (0..`pull$variance`).random(), true)
                GenericPlayerAPI.use()

                if (!`recast$enabled`.value) return@sequence
                client(2 + `recast$delay` + (0..`recast$variance`).random(), true)

                if (paused) return@sequence
                if (!check()) return@sequence

                val player = client.player ?: return@sequence
                if (player.fishing?.currentState == FishingHook.FishHookState.BOBBING) return@sequence

                GenericPlayerAPI.use()
            }
        }

        on<EntityEvent.Unload> {
            val entity = entity as? FishingHook ?: return@on
            if (entity != bobber) return@on

            bobber = null
        }

        on<TickEvent.Client.Start> {
            if (!`recast$check`) return@on
            if (ticks % `recast$checkInterval` != 0) return@on
            if (bobber?.isAlive == true) return@on
            if (!check()) return@on
            if (!fluid()) return@on

            GenericPlayerAPI.use()
        }.runWhen(`recast$enabled`.state)
    }

    fun check(): Boolean {
        if (PresetSkyBlockIsland.THE_CATACOMBS.active) return false
        if (PresetSkyBlockIsland.KUUDRA.active) return false

        val player = client.player ?: return false
        val held = player.mainHandItem.takeIf { !it.isEmpty } ?: return false
        if (held.item != Items.FISHING_ROD) return false

        val id = held.get<GenericKontextItemDataResolver.ID, String>() ?: return false
        if (id in blacklist) return false

        return true
    }

    private fun fluid(): Boolean {
        val player = client.player ?: return false
        if (player.isEyeInFluid(FluidTags.WATER) || player.isEyeInFluid(FluidTags.LAVA)) return true

        val level = player.level()
        val start = player.eyePosition
        val end = start.add(player.lookAngle.scale(20.0))

        val hit = level.clip(ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, player))
        if (hit.type != HitResult.Type.BLOCK) return false

        return !level.getFluidState(hit.blockPos).isEmpty
    }
}
