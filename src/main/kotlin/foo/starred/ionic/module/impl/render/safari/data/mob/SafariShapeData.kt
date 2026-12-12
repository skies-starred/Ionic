package foo.starred.ionic.module.impl.render.safari.data.mob

import foo.starred.kontext.api.entity.extension.renderAABB
import foo.starred.kontext.api.entity.extension.renderVec3
import net.minecraft.world.entity.Entity
import net.minecraft.world.phys.AABB

enum class SafariShapeData {
    ENTITY,
    STAND,
    DISPLAY,
    SHULKER;

    fun box(entity: Entity): AABB {
        if (this == ENTITY) return entity.renderAABB()

        val position = entity.renderVec3()
        return when (this) {
            STAND -> AABB(position.x - 0.3, position.y + 1.35, position.z - 0.3, position.x + 0.3, position.y + 1.95, position.z + 0.3)
            DISPLAY -> AABB(position.x - 0.3, position.y - 0.45, position.z - 0.3, position.x + 0.3, position.y + 0.15, position.z + 0.3)
            SHULKER -> AABB(position.x - 0.5, position.y, position.z - 0.5, position.x + 0.5, position.y + 1.0, position.z + 0.5)
        }
    }
}
