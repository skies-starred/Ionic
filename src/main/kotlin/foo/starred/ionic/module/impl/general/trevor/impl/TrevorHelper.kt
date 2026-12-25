@file:Suppress("ObjectPropertyName", "ObjectPrivatePropertyName", "Unused")

package foo.starred.ionic.module.impl.general.trevor.impl

import foo.starred.ionic.annotation.impl.IonicModuleScope
import foo.starred.ionic.annotation.impl.LoadableIonicModule
import foo.starred.ionic.api.location.island.impl.PresetSkyBlockIsland
import foo.starred.ionic.api.time.IonicScheduler
import foo.starred.ionic.config.dsl.impl.category.ConfigCategory
import foo.starred.ionic.config.theme.impl.catppuccin.MochaColorScheme
import foo.starred.ionic.event.impl.LocationEvent
import foo.starred.ionic.event.impl.MessageEvent
import foo.starred.ionic.event.impl.PacketEvent
import foo.starred.ionic.event.impl.TickEvent
import foo.starred.ionic.event.impl.WorldRenderEvent
import foo.starred.ionic.module.base.Module
import foo.starred.ionic.module.impl.general.trevor.data.TrevorMobRarity
import foo.starred.kontext.abstraction.chat.command.MinecraftCommands
import foo.starred.kontext.abstraction.client.extension.client
import foo.starred.kontext.abstraction.text.measurer.MinecraftFontMeasurer
import foo.starred.kontext.abstraction.text.renderer.MinecraftFontRenderer
import foo.starred.kontext.abstraction.title.MinecraftTitle
import foo.starred.kontext.api.entity.extension.renderAABB
import foo.starred.kontext.api.entity.extension.renderVec3
import foo.starred.kontext.api.entity.extension.serverMaxHealth
import foo.starred.kontext.api.format.extension.component.formattedText
import foo.starred.kontext.api.format.extension.string.stripped
import foo.starred.kontext.api.format.impl.time.TimeFormatter
import foo.starred.kontext.api.text.parser.impl.parse
import foo.starred.parallax.api.primitives.ParallaxBox
import foo.starred.parallax.api.primitives.ParallaxLine
import net.minecraft.network.chat.ClickEvent
import net.minecraft.network.protocol.game.ClientboundUpdateAttributesPacket
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.animal.chicken.Chicken
import net.minecraft.world.entity.animal.cow.Cow
import net.minecraft.world.entity.animal.equine.Horse
import net.minecraft.world.entity.animal.pig.Pig
import net.minecraft.world.entity.animal.rabbit.Rabbit
import net.minecraft.world.entity.animal.sheep.Sheep

@LoadableIonicModule
@IonicModuleScope(islands = [PresetSkyBlockIsland.THE_BARN])
object TrevorHelper : Module(
    "Trevor helper",
    "Helper features for Trevor the Trapper!",
    ConfigCategory.GENERAL
) {
    private val esp by config.switch("Animal ESP")
    private val `esp$tracer` by config.switch("Show tracer")

    private val call by config.switch("Auto call")
    private val `call$delay` by config.slider("Call delay", 1, 0, 5, "ticks")
    private val `call$offset` by config.slider("Call early", 40, 0, 100, "ticks")

    private val accept by config.switch("Auto accept")
    private val `accept$delay` by config.slider("Accept delay", 1, 0, 5, "ticks")

    private val alert by config.switch("Cooldown end alert")
    private val `alert$message` by config.input("Alert message", "<red>Cooldown ended!")
    private val `alert$sound` by config.sound("Alert sound")

    private val hud by config.hud("Cooldown timer") {
        val example = "Cooldown: §c12.4s".formattedText()

        preview {
            MinecraftFontRenderer.extract(graphics, example)
        }

        constrain {
            MinecraftFontMeasurer.constrain(example)
        }

        render {
            val ticks = cooldown - IonicScheduler.ticks.client
            if (ticks <= 0) return@render

            val time = TimeFormatter.seconds(ticks / 20.0)
            MinecraftFontRenderer.extract(graphics, "Cooldown: <red>$time".parse())
        }
    }

    private val colors by config.group("Colors")
    val `color$trackable` by colors.colorPicker("Trackable color", MochaColorScheme.Text.argb)
    val `color$untrackable` by colors.colorPicker("Untrackable color", MochaColorScheme.Green.argb)
    val `color$undetected` by colors.colorPicker("Undetected color", MochaColorScheme.Blue.argb)
    val `color$endangered` by colors.colorPicker("Endangered color", MochaColorScheme.Mauve.argb)
    val `color$elusive` by colors.colorPicker("Elusive color", MochaColorScheme.Yellow.argb)

    private val animals = setOf(Cow::class, Pig::class, Sheep::class, Chicken::class, Rabbit::class, Horse::class)
    private val startRegex = Regex("\\[NPC] Trevor: You can find your (?<type>\\w+) animal near the .*")

    private var cooldown = 0
    private var rarity: TrevorMobRarity? = null
    private var target: LivingEntity? = null

    init {
        on<LocationEvent.Server.Connect> {
            cooldown = 0
            rarity = null
            target = null
        }

        on<PacketEvent.Process.Post, ClientboundUpdateAttributesPacket> {
            if (rarity == null) return@on

            val entity = client.level?.getEntity(entityId) as? LivingEntity ?: return@on
            if (!entity.matches()) return@on

            target = entity
        }

        on<TickEvent.Client.End> {
            if (target?.isAlive == false) {
                target = null
            }

            if (ticks % 20 == 0) {
                scan()
            }
        }

        on<WorldRenderEvent.Extract> {
            if (!esp) return@on

            val rarity = rarity ?: return@on
            val entity = target ?: return@on
            if (!entity.isAlive) return@on

            ParallaxBox.frame(entity.renderAABB(), rarity.color, depth = false)

            if (`esp$tracer`) {
                ParallaxLine.tracer(entity.renderVec3().toVector3f(), rarity.color, depth = false)
            }
        }

        on<MessageEvent.Chat.Receive> {
            startRegex.matchEntire(stripped)?.let { result ->
                rarity = TrevorMobRarity.get(result.groupValues[1]) ?: return@let
                target = null
                cooldown = IonicScheduler.ticks.client + 400

                IonicScheduler.client(400) {
                    cooldown = 0
                    if (!alert) return@client

                    `alert$sound`.play()
                    MinecraftTitle.display(`alert$message`.parse())
                }

                return@on
            }

            if (stripped == "Return to the Trapper soon to get a new animal to hunt!") {
                rarity = null
                target = null

                if (!call) {
                    return@on
                }

                val delay = (cooldown - IonicScheduler.ticks.client - `call$offset`).coerceAtLeast(0)
                val extra = `call$delay` + (0..2).random()

                IonicScheduler.client(delay + extra) {
                    MinecraftCommands.client("/call trevor")
                }
            }

            if (!accept) return@on
            if (message.siblings.getOrNull(0)?.stripped() != "Accept the trapper's task to hunt the animal?") return@on

            IonicScheduler.client(`accept$delay` + (0..2).random()) {
                val command = (message.siblings[3].style.clickEvent as? ClickEvent.RunCommand)?.command ?: return@client

                MinecraftCommands.server(command)
            }
        }
    }

    private fun scan() {
        if (rarity == null) return
        if (target != null) return

        val entities = client.level?.entitiesForRendering() ?: return
        for (entity in entities) {
            if (entity !is LivingEntity) continue
            if (!entity.isAlive) continue
            if (entity::class !in animals) continue
            if (!entity.matches()) continue

            target = entity
            return
        }
    }

    private fun LivingEntity.matches(): Boolean {
        if (this::class !in animals) return false
        val hp = rarity?.hp ?: return false

        val max = serverMaxHealth
        if (max == hp) return true
        if (this is Horse && max == hp * 2f) return true

        return false
    }
}
