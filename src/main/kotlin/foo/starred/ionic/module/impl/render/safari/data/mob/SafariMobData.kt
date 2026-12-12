package foo.starred.ionic.module.impl.render.safari.data.mob

import foo.starred.ionic.module.impl.render.safari.data.biome.SafariBiomeData
import foo.starred.ionic.module.impl.render.safari.data.tracked.SafariTrackedData
import foo.starred.ionic.module.impl.render.safari.impl.SafariESP
import foo.starred.kontext.abstraction.client.extension.client
import foo.starred.kontext.api.format.impl.string.StringFormatter
import foo.starred.kontext.api.item.extension.get
import foo.starred.kontext.api.item.resolver.impl.GenericKontextItemDataResolver
import net.minecraft.world.entity.Display
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.EntityTypes
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.animal.fish.TropicalFish
import net.minecraft.world.entity.animal.parrot.Parrot
import net.minecraft.world.entity.decoration.ArmorStand
import net.minecraft.world.entity.monster.Shulker
import net.minecraft.world.entity.monster.Silverfish
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.DyeColor
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.ShulkerBoxBlock
import java.util.IdentityHashMap

enum class SafariMobData(
    val biome: SafariBiomeData,
    val enabled: () -> Boolean,
    val color: () -> Int
) {
    CAVERNFISH(SafariBiomeData.CAVERN, { SafariESP.`cavern$cavernfish` }, { SafariESP.`cavern$cavernfish$color` }),
    FLITTER(SafariBiomeData.CAVERN, { SafariESP.`cavern$flitter` }, { SafariESP.`cavern$flitter$color` }),
    SHYWORM(SafariBiomeData.CAVERN, { SafariESP.`cavern$shyworm` }, { SafariESP.`cavern$shyworm$color` }),
    DRIFTLING(SafariBiomeData.CAVERN, { SafariESP.`cavern$driftling` }, { SafariESP.`cavern$driftling$color` }),
    CHUCKWALLA(SafariBiomeData.CAVERN, { SafariESP.`cavern$chuckwalla` }, { SafariESP.`cavern$chuckwalla$color` }),
    ROCKMITE(SafariBiomeData.CAVERN, { SafariESP.`cavern$rockmite` }, { SafariESP.`cavern$rockmite$color` }),
    SCRAPPY(SafariBiomeData.CAVERN, { SafariESP.`cavern$scrappy` }, { SafariESP.`cavern$scrappy$color` }),
    SNOOZLE(SafariBiomeData.CAVERN, { SafariESP.`cavern$snoozle` }, { SafariESP.`cavern$snoozle$color` }),
    GEMZIE(SafariBiomeData.CAVERN, { SafariESP.`cavern$gemzie` }, { SafariESP.`cavern$gemzie$color` }),

    FOXTROT(SafariBiomeData.FOREST, { SafariESP.`forest$foxtrot` }, { SafariESP.`forest$foxtrot$color` }),
    BLUEBIRD(SafariBiomeData.FOREST, { SafariESP.`forest$bluebird` }, { SafariESP.`forest$bluebird$color` }),
    HONEYBUG(SafariBiomeData.FOREST, { SafariESP.`forest$honeybug` }, { SafariESP.`forest$honeybug$color` }),
    TREEFROG(SafariBiomeData.FOREST, { SafariESP.`forest$treefrog` }, { SafariESP.`forest$treefrog$color` }),
    WOODCHUCKER(SafariBiomeData.FOREST, { SafariESP.`forest$woodchucker` }, { SafariESP.`forest$woodchucker$color` }),
    FLUFFLING(SafariBiomeData.FOREST, { SafariESP.`forest$fluffling` }, { SafariESP.`forest$fluffling$color` }),
    HIDEONFLOOR(SafariBiomeData.FOREST, { SafariESP.`forest$hideonfloor` }, { SafariESP.`forest$hideonfloor$color` }),
    PARAKEET(SafariBiomeData.FOREST, { SafariESP.`forest$parakeet` }, { SafariESP.`forest$parakeet$color` }),
    MACAW(SafariBiomeData.FOREST, { SafariESP.`forest$macaw` }, { SafariESP.`forest$macaw$color` }),

    AREITA(SafariBiomeData.HAUNTED, { SafariESP.`haunted$areita` }, { SafariESP.`haunted$areita$color` }),
    BLOODBAT(SafariBiomeData.HAUNTED, { SafariESP.`haunted$bloodbat` }, { SafariESP.`haunted$bloodbat$color` }),
    DUPLICO(SafariBiomeData.HAUNTED, { SafariESP.`haunted$duplico` }, { SafariESP.`haunted$duplico$color` }),
    GAZER(SafariBiomeData.HAUNTED, { SafariESP.`haunted$gazer` }, { SafariESP.`haunted$gazer$color` }),
    LITTERBUG(SafariBiomeData.HAUNTED, { SafariESP.`haunted$litterbug` }, { SafariESP.`haunted$litterbug$color` }),
    SOLSNATCHER(SafariBiomeData.HAUNTED, { SafariESP.`haunted$solsnatcher` }, { SafariESP.`haunted$solsnatcher$color` }),
    GIMMIEGOLD(SafariBiomeData.HAUNTED, { SafariESP.`haunted$gimmiegold` }, { SafariESP.`haunted$gimmiegold$color` }),
    HIDEONWALL(SafariBiomeData.HAUNTED, { SafariESP.`haunted$hideonwall` }, { SafariESP.`haunted$hideonwall$color` }),
    HIDEYHO(SafariBiomeData.HAUNTED, { SafariESP.`haunted$hideyho` }, { SafariESP.`haunted$hideyho$color` }),
    DOOMSPIRAL(SafariBiomeData.HAUNTED, { SafariESP.`haunted$doomspiral` }, { SafariESP.`haunted$doomspiral$color` }),

    STRONGARM(SafariBiomeData.ICY, { SafariESP.`icy$strongarm` }, { SafariESP.`icy$strongarm$color` }),
    TEPID(SafariBiomeData.ICY, { SafariESP.`icy$tepid` }, { SafariESP.`icy$tepid$color` }),
    POLARIS(SafariBiomeData.ICY, { SafariESP.`icy$polaris` }, { SafariESP.`icy$polaris$color` }),
    SHUDDERSQUID(SafariBiomeData.ICY, { SafariESP.`icy$shuddersquid` }, { SafariESP.`icy$shuddersquid$color` }),
    BILLYGOAT(SafariBiomeData.ICY, { SafariESP.`icy$billygoat` }, { SafariESP.`icy$billygoat$color` }),
    MANTIS_SHRIMP(SafariBiomeData.ICY, { SafariESP.`icy$mantis$shrimp` }, { SafariESP.`icy$mantis$shrimp$color` }),
    NOZZLENOSE(SafariBiomeData.ICY, { SafariESP.`icy$nozzlenose` }, { SafariESP.`icy$nozzlenose$color` }),
    TROODON(SafariBiomeData.ICY, { SafariESP.`icy$troodon` }, { SafariESP.`icy$troodon$color` }),
    WUMPA(SafariBiomeData.ICY, { SafariESP.`icy$wumpa` }, { SafariESP.`icy$wumpa$color` });

    val display: String = StringFormatter.titleCased(name)

    companion object {
        private val vanilla = IdentityHashMap<EntityType<*>, SafariMobData>().apply {
            put(EntityTypes.SILVERFISH, ROCKMITE)
            put(EntityTypes.ARMADILLO, SCRAPPY)
            put(EntityTypes.SNIFFER, SNOOZLE)
            put(EntityTypes.VEX, GEMZIE)
            put(EntityTypes.FOX, FOXTROT)
            put(EntityTypes.BEE, HONEYBUG)
            put(EntityTypes.FROG, TREEFROG)
            put(EntityTypes.CREAKING, WOODCHUCKER)
            put(EntityTypes.PANDA, FLUFFLING)
            put(EntityTypes.CAVE_SPIDER, AREITA)
            put(EntityTypes.BAT, BLOODBAT)
            put(EntityTypes.INTERACTION, DUPLICO)
            put(EntityTypes.ENDERMITE, LITTERBUG)
            put(EntityTypes.PHANTOM, SOLSNATCHER)
            put(EntityTypes.WARDEN, DOOMSPIRAL)
            put(EntityTypes.SNOW_GOLEM, STRONGARM)
            put(EntityTypes.POLAR_BEAR, POLARIS)
            put(EntityTypes.GLOW_SQUID, SHUDDERSQUID)
            put(EntityTypes.GOAT, BILLYGOAT)
            put(EntityTypes.DOLPHIN, NOZZLENOSE)
            put(EntityTypes.RAVAGER, WUMPA)
        }

        private val heads = mapOf(
            "ewogICJ0aW1lc3RhbXAiIDogMTc4MjIzODQwMDA4NCwKICAicHJvZmlsZUlkIiA6ICIzYzBkZWU0NzE5MDM0OTc5OWE1ZmJlYTE2NTgwZmRmMyIsCiAgInByb2ZpbGVOYW1lIiA6ICJEZXF1YXJpIiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlL2I0Mjg3YjhhMGE2NDJkYWM1MzVhNmVlMjk0NTllZmQxN2Q1Y2VlMWViMzU5ZTQzNmJjOGU3YWJiYTNkYTE0YjciLAogICAgICAibWV0YWRhdGEiIDogewogICAgICAgICJtb2RlbCIgOiAic2xpbSIKICAgICAgfQogICAgfQogIH0KfQ==" to SHYWORM,
            "ewogICJ0aW1lc3RhbXAiIDogMTc4MjIzNDA1MjgyNiwKICAicHJvZmlsZUlkIiA6ICJlY2ExZDJjMWU4ODg0ZjA3OGQxZTBlZGU2ODE4MGRhZCIsCiAgInByb2ZpbGVOYW1lIiA6ICI0MDRDb3NtaWNhbCIsCiAgInNpZ25hdHVyZVJlcXVpcmVkIiA6IHRydWUsCiAgInRleHR1cmVzIiA6IHsKICAgICJTS0lOIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS9mNGM0ZjhlNWZjZTFlYzJkMjk5Y2I4YTM5NTc5MmVjZGRjNDk3YTFkOGFmODZmYWFhNWUyMDM3MzAxNmM3MjI1IiwKICAgICAgIm1ldGFkYXRhIiA6IHsKICAgICAgICAibW9kZWwiIDogInNsaW0iCiAgICAgIH0KICAgIH0KICB9Cn0=" to DRIFTLING,
            "ewogICJ0aW1lc3RhbXAiIDogMTc4MjIzNDA1NDA0NiwKICAicHJvZmlsZUlkIiA6ICIzMzU3MWJiY2UyMDE0MTRiYmNkMDYyMjEyZTI4MjBlMyIsCiAgInByb2ZpbGVOYW1lIiA6ICJUaGFkb21JbmF0b3I0NzgiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNDA3YjNjM2QyYzNmZTI1OWQ2OTIwN2ExNGNhNWNkOTk3MTNjNzA5NmJhMTIyYmI0MDMyNmYzNDg5ZTVkMGQ2YyIsCiAgICAgICJtZXRhZGF0YSIgOiB7CiAgICAgICAgIm1vZGVsIiA6ICJzbGltIgogICAgICB9CiAgICB9CiAgfQp9" to GAZER
        )

        private val displays = mapOf(
            "ewogICJ0aW1lc3RhbXAiIDogMTc4MjIzNDA3MjczNCwKICAicHJvZmlsZUlkIiA6ICI5MDczN2E1N2RlYjk0MWYxYTEyMzE1MmJkZmZjMTBmYiIsCiAgInByb2ZpbGVOYW1lIiA6ICJNaW5lU2tpbl8xNCIsCiAgInNpZ25hdHVyZVJlcXVpcmVkIiA6IHRydWUsCiAgInRleHR1cmVzIiA6IHsKICAgICJTS0lOIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS9hODlhNzZkZWVkZDQyYjQxMDM0NDEwMGRmMmZhNzliNmVlYWM3ZTZmMjg3NzQ1ZDY1NjE3OTM2ODM0MGZmYWRlIiwKICAgICAgIm1ldGFkYXRhIiA6IHsKICAgICAgICAibW9kZWwiIDogInNsaW0iCiAgICAgIH0KICAgIH0KICB9Cn0=" to FLITTER,
            "ewogICJ0aW1lc3RhbXAiIDogMTc4MjIzNDA2MDY1OCwKICAicHJvZmlsZUlkIiA6ICIzZDU1OGQ3Y2NmZjk0ODdkYWE1MzhkMjM4NGE3OWFkZCIsCiAgInByb2ZpbGVOYW1lIiA6ICJDcnlwdGljTG9zZXIxMyIsCiAgInNpZ25hdHVyZVJlcXVpcmVkIiA6IHRydWUsCiAgInRleHR1cmVzIiA6IHsKICAgICJTS0lOIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS9mYzYzY2QwZDQ4MDk3MWE3YmVhZTVmZDUwM2U1ZDUxNjU4Y2Q5MDYzMzA4NDNjYmFkOTIwMThmNWI5OGI0ZmU1IiwKICAgICAgIm1ldGFkYXRhIiA6IHsKICAgICAgICAibW9kZWwiIDogInNsaW0iCiAgICAgIH0KICAgIH0KICB9Cn0=" to CHUCKWALLA,
            "ewogICJ0aW1lc3RhbXAiIDogMTc4MjgzMjk3Nzg1MSwKICAicHJvZmlsZUlkIiA6ICI3MDYwMDk0OTgyZDc0MTczYTNjZjg1Zjc1NjQ3MGE5YiIsCiAgInByb2ZpbGVOYW1lIiA6ICJpbmV4YWN0b3N0ZW50YXQiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNWRiYWFiNzRkMWFjZDBhYmU5ZDA0YWJlOTkyODcyNWRlNWQ0NDk1ZmNiNjNiNjQ3MjI4Y2FmNjk0NGMyMDgwMCIsCiAgICAgICJtZXRhZGF0YSIgOiB7CiAgICAgICAgIm1vZGVsIiA6ICJzbGltIgogICAgICB9CiAgICB9CiAgfQp9" to ROCKMITE,
            "ewogICJ0aW1lc3RhbXAiIDogMTc4MjIzNDA2MTkzOCwKICAicHJvZmlsZUlkIiA6ICI1MTAwZGZmZDI0NDI0M2I0OGQxMmVkZTVkMjgxMzk2ZSIsCiAgInByb2ZpbGVOYW1lIiA6ICJFbGVjdHJvbmljU2V4IiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzhiMzI5ZTEwOGFjMjhiMGJlYzhkNDdiN2NkY2UyNTNkZjFkYjgwYjQ2MDUyYjU5MTVkOTYzZTFiY2JhYjBkYjQiLAogICAgICAibWV0YWRhdGEiIDogewogICAgICAgICJtb2RlbCIgOiAic2xpbSIKICAgICAgfQogICAgfQogIH0KfQ==" to GIMMIEGOLD,
            "ewogICJ0aW1lc3RhbXAiIDogMTc4MjIzNDA2MjE5NCwKICAicHJvZmlsZUlkIiA6ICI0YTQ1ZmY3NDM2Njk0YTNiYTc3OTdhYTgyN2IwNDM1NiIsCiAgInByb2ZpbGVOYW1lIiA6ICJzcGlmZnRvcGlhNSIsCiAgInNpZ25hdHVyZVJlcXVpcmVkIiA6IHRydWUsCiAgInRleHR1cmVzIiA6IHsKICAgICJTS0lOIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS85OTI0YzEwNWFhNDMxZGFiZDQ3OTUyZGMxZGRkZDZmNzUxZjg4MzQyM2Y0ZGIxNDg3ZDliYWNjMmNmZTk5YzdhIiwKICAgICAgIm1ldGFkYXRhIiA6IHsKICAgICAgICAibW9kZWwiIDogInNsaW0iCiAgICAgIH0KICAgIH0KICB9Cn0=" to MANTIS_SHRIMP,
            "ewogICJ0aW1lc3RhbXAiIDogMTc4MjIzNDA2OTI3MywKICAicHJvZmlsZUlkIiA6ICI5OGQxYTQyNmRlMmU0NjBkYjdjNWExMmY5MGNhODg0OSIsCiAgInByb2ZpbGVOYW1lIiA6ICJLdWJpbm9TSyIsCiAgInNpZ25hdHVyZVJlcXVpcmVkIiA6IHRydWUsCiAgInRleHR1cmVzIiA6IHsKICAgICJTS0lOIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS81M2RlNDEzNWEzYjE5YTIxODcwMjljODZhMDAyMGU1OGM5MDdjN2JkZDRlMzdiNzY0M2YxMjBlMTZhMGFhOWFiIiwKICAgICAgIm1ldGFkYXRhIiA6IHsKICAgICAgICAibW9kZWwiIDogInNsaW0iCiAgICAgIH0KICAgIH0KICB9Cn0=" to TROODON
        )

        fun resolve(entity: Entity): SafariTrackedData? {
            if (!entity.isAlive) return null
            val biome = SafariBiomeData.of(entity.x, entity.z) ?: return null

            return when (entity) {
                is Display.ItemDisplay -> display(entity, biome)
                is Display.BlockDisplay -> block(entity, biome)
                is ArmorStand -> stand(entity, biome)
                is TropicalFish -> fish(entity, biome)
                is Parrot -> parrot(entity, biome)
                is Shulker -> shulker(entity, biome)
                is Player -> player(entity, biome)
                else -> vanilla(entity, biome)
            }
        }

        private fun display(entity: Display.ItemDisplay, biome: SafariBiomeData): SafariTrackedData? {
            val stack = entity.itemStack
            if (stack.isEmpty) return null

            val block = Block.byItem(stack.item)
            if (block is ShulkerBoxBlock) {
                val mob = shulker(block.color) ?: return null
                if (mob.biome != biome) return null

                return SafariTrackedData(entity, mob, SafariShapeData.SHULKER)
            }

            val texture = stack.get<GenericKontextItemDataResolver.TEXTURE, String>() ?: return null
            val mob = displays[texture] ?: return null
            if (mob.biome != biome) return null

            return SafariTrackedData(entity, mob, SafariShapeData.DISPLAY)
        }

        private fun block(entity: Display.BlockDisplay, biome: SafariBiomeData): SafariTrackedData? {
            val block = entity.blockState.block as? ShulkerBoxBlock ?: return null
            val mob = shulker(block.color) ?: return null
            if (mob.biome != biome) return null

            return SafariTrackedData(entity, mob, SafariShapeData.SHULKER)
        }

        private fun stand(entity: ArmorStand, biome: SafariBiomeData): SafariTrackedData? {
            val item = entity.getItemBySlot(EquipmentSlot.HEAD)
            if (item.isEmpty) return null

            val texture = item.get<GenericKontextItemDataResolver.TEXTURE, String>() ?: return null
            val mob = heads[texture] ?: return null
            if (mob.biome != biome) return null

            return SafariTrackedData(entity, mob, SafariShapeData.STAND)
        }

        private fun fish(entity: TropicalFish, biome: SafariBiomeData): SafariTrackedData? {
            val mob = when {
                entity.pattern == TropicalFish.Pattern.CLAYFISH && entity.baseColor == DyeColor.GRAY && entity.patternColor == DyeColor.BROWN -> CAVERNFISH
                entity.pattern == TropicalFish.Pattern.SNOOPER && entity.baseColor == DyeColor.WHITE && entity.patternColor == DyeColor.WHITE -> TEPID
                else -> return null
            }

            if (mob.biome != biome) {
                return null
            }

            return SafariTrackedData(entity, mob, SafariShapeData.ENTITY)
        }

        private fun parrot(entity: Parrot, biome: SafariBiomeData): SafariTrackedData? {
            val mob = when (entity.variant) {
                Parrot.Variant.BLUE -> BLUEBIRD
                Parrot.Variant.GREEN -> PARAKEET
                Parrot.Variant.RED_BLUE -> MACAW
                else -> return null
            }

            if (mob.biome != biome) {
                return null
            }

            return SafariTrackedData(entity, mob, SafariShapeData.ENTITY)
        }

        private fun shulker(entity: Shulker, biome: SafariBiomeData): SafariTrackedData? {
            val mob = shulker(entity.color) ?: return null
            if (mob.biome != biome) return null

            return SafariTrackedData(entity, mob, SafariShapeData.ENTITY)
        }

        private fun shulker(color: DyeColor?): SafariMobData? {
            return when (color) {
                DyeColor.GREEN -> HIDEONFLOOR
                DyeColor.PURPLE -> HIDEONWALL
                else -> null
            }
        }

        private fun player(entity: Player, biome: SafariBiomeData): SafariTrackedData? {
            if (entity === client.player) return null
            if (biome != SafariBiomeData.HAUNTED) return null

            val texture = entity.gameProfile.properties.get("textures").firstOrNull()?.value ?: return null
            if (texture != "ewogICJ0aW1lc3RhbXAiIDogMTc4MjgzMjk3MDkzNywKICAicHJvZmlsZUlkIiA6ICJmZDIwMGYwMDE4OTI0NzgxODI5OWIzZjE5Yzc4Y2E3MSIsCiAgInByb2ZpbGVOYW1lIiA6ICJ0dXNnIiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzM1MDRmMWYyMzI3YTUxMTBlNjQzYmI4NjY3MDgyNTEyODE1ZmE0MzRhMjllZDM3ZjRjYTgzYmIxNmQyZGI1MzMiLAogICAgICAibWV0YWRhdGEiIDogewogICAgICAgICJtb2RlbCIgOiAic2xpbSIKICAgICAgfQogICAgfQogIH0KfQ==") return null

            return SafariTrackedData(entity, HIDEYHO, SafariShapeData.ENTITY)
        }

        private fun vanilla(entity: Entity, biome: SafariBiomeData): SafariTrackedData? {
            val mob = vanilla[entity.type] ?: return null
            if (mob.biome != biome) return null
            if (entity is Silverfish && (entity.isInvisible || entity.passengers.isNotEmpty())) return null

            return SafariTrackedData(entity, mob, SafariShapeData.ENTITY)
        }
    }
}
