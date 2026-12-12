package foo.starred.ionic.module.impl.render.safari.data.tracked

import foo.starred.ionic.api.time.IonicTickable
import foo.starred.ionic.module.impl.render.safari.data.mob.SafariMobData
import foo.starred.ionic.module.impl.render.safari.data.mob.SafariShapeData
import foo.starred.kontext.abstraction.client.extension.client
import foo.starred.kontext.api.format.impl.number.NumberFormatter
import foo.starred.kontext.api.text.parser.impl.parse
import net.minecraft.world.entity.Entity
import net.minecraft.world.phys.AABB

data class SafariTrackedData(
    val entity: Entity,
    val type: SafariMobData,
    val shape: SafariShapeData
) {
    val text = IonicTickable(2) {
        val player = client.player ?: return@IonicTickable null
        val distance = NumberFormatter.format(player.distanceTo(entity), false) + 'm'

        "<${type.color()}>${type.display} <gray>[$distance]".parse()
    }

    fun box(): AABB {
        return shape.box(entity)
    }
}
