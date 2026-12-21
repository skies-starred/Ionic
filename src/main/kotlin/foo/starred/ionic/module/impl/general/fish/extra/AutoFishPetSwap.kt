package foo.starred.ionic.module.impl.general.fish.extra

import foo.starred.ionic.annotation.impl.LoadableIonicModule
import foo.starred.ionic.api.messaging.impl.MessagingAPI.displayAsMod
import foo.starred.ionic.api.skyblock.fishing.impl.FishingAPI
import foo.starred.ionic.api.time.IonicScheduler
import foo.starred.ionic.event.core.on
import foo.starred.ionic.event.impl.FishingEvent
import foo.starred.ionic.module.impl.general.fish.impl.AutoFish
import foo.starred.ionic.module.impl.general.pet.auto.impl.AutoPet
import foo.starred.kbus.extensions.runWhen
import foo.starred.kontext.api.data.Observable.Companion.and
import net.minecraft.world.entity.projectile.FishingHook

@LoadableIonicModule
object AutoFishPetSwap {
    private val enabled = AutoFish.petswap.switch("Enable auto pet swap").description("Automatically switches to selected pet after bobber touches water/lava").unique($$"pet$enabled")
    private val slot by AutoFish.petswap.slider("Pet slot", 1, 1, 28).unique($$"pet$slot")

    init {
        on<FishingEvent.Cast> {
            if (!AutoPet.enabled) return@on "Enable auto pet to use auto pet swap!".displayAsMod()

            IonicScheduler.sequence {
                client((0..10).random())

                val bobber = FishingAPI.hook ?: return@sequence
                if (!await(20) { boolean(bobber) }) return@sequence
                if (!bobber.isAlive) return@sequence

                AutoPet.swap(slot)
            }
        }.runWhen(AutoFish.observable and enabled.state)
    }

    private fun boolean(bobber: FishingHook): Boolean {
        if (!bobber.isAlive) return true
        if (bobber.isInLava) return true
        if (bobber.isInWater) return true
        if (bobber.currentState == FishingHook.FishHookState.BOBBING) return true

        return false
    }
}
