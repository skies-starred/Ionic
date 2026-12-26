package foo.starred.ionic.module.impl.slayer

import foo.starred.ionic.annotation.impl.IonicModuleScope
import foo.starred.ionic.annotation.impl.LoadableIonicModule
import foo.starred.ionic.api.location.island.impl.PresetSkyBlockIsland
import foo.starred.ionic.api.player.generic.GenericPlayerAPI
import foo.starred.ionic.api.player.movement.MovementPlayerAPI
import foo.starred.ionic.api.player.rotation.RotationPlayerAPI
import foo.starred.ionic.api.slayer.enums.type.impl.SlayerBoss
import foo.starred.ionic.api.time.IonicScheduler
import foo.starred.ionic.config.dsl.impl.category.ConfigCategory
import foo.starred.ionic.event.impl.PacketEvent
import foo.starred.ionic.event.impl.SlayerEvent
import foo.starred.ionic.module.base.Module
import foo.starred.kbus.extensions.runWhen
import foo.starred.kontext.abstraction.client.extension.client
import foo.starred.kontext.api.data.Observable
import foo.starred.kontext.api.format.extension.string.stripped
import foo.starred.kontext.api.scheduling.scheduler.data.tasks.base.SchedulerTask
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket
import kotlin.random.Random

@LoadableIonicModule
@IonicModuleScope(islands = [PresetSkyBlockIsland.THE_RIFT])
object AutoVampireTasks : Module(
    "Auto vampire tasks",
    "Automatically does the impel tasks during vampire slayer",
    ConfigCategory.SLAYER
) {
    private val click by config.selector("Click type", listOf("Right click", "Left click"))
    private val delay by config.slider("Reaction delay", 2, 0, 10, "ticks")
    private val variance by config.slider("Delay variance", 2, 0, 5, "ticks")
    private val rotate by config.slider("Rotation time", 200, 100, 300, "ms")

    private val fighting = Observable(false)

    private var task: SchedulerTask? = null

    private var next = 0
    private var last = ""

    init {
        fighting.observe {
            reset()
        }

        on<SlayerEvent.Boss.Spawn> {
            if (!slayerInfo.owned) return@on
            if (slayerInfo.type != SlayerBoss.Vampire) return@on
            if ((slayerInfo.tier?.int ?: 0) < 3) return@on

            fighting.value = true
        }

        on<SlayerEvent.Boss.Death> {
            if (!slayerInfo.owned) return@on

            fighting.value = false
        }

        on<SlayerEvent.Reset.Any> {
            fighting.value = false
        }

        on<PacketEvent.Process.Post, ClientboundSetSubtitleTextPacket> {
            val stripped = text.stripped()
            if (!stripped.startsWith("Impel: ")) return@on

            val now = IonicScheduler.ticks.client
            val action = stripped.removePrefix("Impel: ").substringBeforeLast(" ")
            if (now < next && action == last) return@on

            last = action
            next = now + 50
            when (action) {
                "CLICK UP" -> click(-75f)
                "CLICK DOWN" -> click(75f)
                "JUMP" -> hold(MovementPlayerAPI::jump, 2)
                "SNEAK" -> hold(MovementPlayerAPI::sneak, 4)
            }
        }.runWhen(fighting)
    }

    private fun click(pitch: Float) {
        val player = client.player ?: return
        val origin = player.xRot

        task?.cancel()
        task = IonicScheduler.sequence {
            client(delay + (0..variance).random(), true)

            val turn = RotationPlayerAPI.smooth(player.yRot + jitter(4f), (pitch + jitter(8f)).coerceIn(-85f, 85f), time())
            await { turn.isCompleted }

            client(1 + (0..variance).random(), true)
            if (click == 0) GenericPlayerAPI.use() else GenericPlayerAPI.attack()

            client(1 + (0..variance).random(), true)

            val back = RotationPlayerAPI.smooth(player.yRot + jitter(3f), (origin + jitter(2f)).coerceIn(-90f, 90f), time())
            await { back.isCompleted }
        }
    }

    private fun hold(action: (Boolean) -> Unit, ticks: Int) {
        task?.cancel()
        task = IonicScheduler.sequence {
            client(delay + (0..variance).random(), true)
            action(true)

            client(ticks + (0..variance).random(), true)
            action(false)
        }
    }

    private fun time(): Long {
        return (rotate + (-25..25).random()).coerceAtLeast(0).toLong()
    }

    private fun jitter(float: Float): Float {
        return (Random.nextFloat() * 2f - 1f) * float
    }

    private fun reset() {
        task?.cancel()
        task = null
        next = 0
        last = ""
    }
}
