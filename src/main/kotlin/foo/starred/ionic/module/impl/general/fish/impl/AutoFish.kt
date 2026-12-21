@file:Suppress("ObjectPrivatePropertyName")

package foo.starred.ionic.module.impl.general.fish.impl

import foo.starred.ionic.annotation.impl.IonicModuleScope
import foo.starred.ionic.annotation.impl.LoadableIonicModule
import foo.starred.ionic.api.player.generic.GenericPlayerAPI
import foo.starred.ionic.api.skyblock.fishing.impl.FishingAPI
import foo.starred.ionic.api.time.IonicScheduler
import foo.starred.ionic.config.dsl.impl.category.ConfigCategory
import foo.starred.ionic.event.impl.FishingEvent
import foo.starred.ionic.event.impl.TickEvent
import foo.starred.ionic.module.base.Module
import foo.starred.kbus.extensions.runWhen
import foo.starred.kontext.abstraction.client.extension.client
import net.minecraft.tags.FluidTags
import net.minecraft.world.entity.projectile.FishingHook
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

    var paused: Boolean = false

    init {
        on<FishingEvent.Cast> {
            paused = false
        }

        on<FishingEvent.Caught.Any> {
            if (!`pull$enabled`) return@on

            IonicScheduler.sequence {
                client(`pull$delay` + (0..`pull$variance`).random(), true)
                GenericPlayerAPI.use()

                if (!`recast$enabled`.value) return@sequence
                client(2 + `recast$delay` + (0..`recast$variance`).random(), true)

                if (paused) return@sequence
                if (!FishingAPI.valid()) return@sequence

                val player = client.player ?: return@sequence
                if (player.fishing?.currentState == FishingHook.FishHookState.BOBBING) return@sequence

                GenericPlayerAPI.use()
            }
        }

        on<TickEvent.Client.Start> {
            if (!`recast$check`) return@on
            if (ticks % `recast$checkInterval` != 0) return@on
            if (FishingAPI.hook?.isAlive == true) return@on
            if (!FishingAPI.valid()) return@on
            if (!fluid()) return@on

            GenericPlayerAPI.use()
        }.runWhen(`recast$enabled`.state)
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
