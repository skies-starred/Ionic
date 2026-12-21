package foo.starred.ionic.module.impl.general.fish.extra

import foo.starred.ionic.annotation.impl.LoadableIonicModule
import foo.starred.ionic.api.player.movement.MovementPlayerAPI
import foo.starred.ionic.api.player.rotation.RotationPlayerAPI
import foo.starred.ionic.api.time.IonicScheduler
import foo.starred.ionic.event.core.on
import foo.starred.ionic.event.impl.TickEvent
import foo.starred.ionic.module.impl.general.fish.impl.AutoFish
import foo.starred.kbus.extensions.runWhen
import foo.starred.kontext.abstraction.client.extension.client
import foo.starred.kontext.api.data.Observable.Companion.and
import foo.starred.kontext.api.item.extension.get
import foo.starred.kontext.api.item.resolver.impl.GenericKontextItemDataResolver
import net.minecraft.world.entity.EquipmentSlot
import kotlin.random.Random

@LoadableIonicModule
object AutoFishFrozenBlaze {
    private val enabled = AutoFish.frozen.switch("Enable auto FB").description("Moves the player if you're wearing FB").unique($$"fb$enabled")
    private val move by AutoFish.frozen.slider("Move every", 20, 5, 40, "seconds").unique($$"fb$move")

    private var last = 0

    init {
        on<TickEvent.Client.Start> {
            if (++last < move * 20) return@on
            last = 0

            val player = client.player ?: return@on
            if (player.getItemBySlot(EquipmentSlot.HEAD).get<GenericKontextItemDataResolver.ID, String>() != "FROZEN_BLAZE_HELMET") return@on

            val boolean = Random.nextBoolean()
            val first = if (boolean) MovementPlayerAPI::left else MovementPlayerAPI::right
            val second = if (boolean) MovementPlayerAPI::right else MovementPlayerAPI::left

            val yaw = player.yRot
            val pitch = player.xRot

            IonicScheduler.sequence {
                client((1..3).random(), true)
                first(true)
                RotationPlayerAPI.smooth(yaw + Random.nextFloat() * 4f - 2f, pitch + Random.nextFloat() * 2f - 1f, (100L..200L).random())

                val random = (1..3).random()
                client(random, true)
                first(false)
                second(true)
                RotationPlayerAPI.smooth(yaw + Random.nextFloat() * 4f - 2f, pitch + Random.nextFloat() * 2f - 1f, (100L..200L).random())

                client(random, true)
                second(false)
                RotationPlayerAPI.smooth(yaw, pitch, 150)
            }
        }.runWhen(AutoFish.observable and enabled.state)
    }
}
