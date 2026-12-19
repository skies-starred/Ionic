package foo.starred.ionic.module.impl.general.fish.extra

import foo.starred.ionic.annotation.impl.LoadableIonicModule
import foo.starred.ionic.api.messaging.impl.MessagingAPI.displayAsMod
import foo.starred.ionic.api.time.IonicScheduler
import foo.starred.ionic.module.impl.general.fish.impl.AutoFish
import foo.starred.ionic.module.impl.general.pet.auto.impl.AutoPet
import net.minecraft.world.entity.projectile.FishingHook

@LoadableIonicModule
object AutoFishPetSwap {
    private val enabled by AutoFish.petswap.switch("Enable auto pet swap").description("Automatically switches to selected pet after bobber touches water/lava").unique($$"pet$enabled")
    private val slot by AutoFish.petswap.slider("Pet slot", 1, 1, 28).unique($$"pet$slot")

    fun swap(bobber: FishingHook) {
        if (!enabled) return
        if (!AutoPet.enabled) return "Enable auto pet to use auto pet swap!".displayAsMod()

        IonicScheduler.sequence {
            client((0..10).random())

            val bobber = bobber
            if (!await(20) { boolean(bobber) }) return@sequence
            if (!bobber.isAlive) return@sequence

            AutoPet.swap(slot)
        }
    }

    private fun boolean(bobber: FishingHook): Boolean {
        if (!bobber.isAlive) return true
        if (bobber.isInLava) return true
        if (bobber.isInWater) return true
        if (bobber.currentState == FishingHook.FishHookState.BOBBING) return true

        return false
    }
}
