@file:Suppress("PropertyName")

package foo.starred.ionic.module.base

import foo.starred.ionic.annotation.impl.IonicModuleScope
import foo.starred.ionic.config.category.ConfigCategory
import foo.starred.ionic.config.impl.IonicConfig
import foo.starred.ionic.event.core.IonicEvent
import foo.starred.ionic.event.impl.PacketEvent
import foo.starred.kbus.data.node.KBusNode
import foo.starred.kbus.extensions.runWhen
import foo.starred.konfig.module.KonfigModule
import foo.starred.kontext.api.data.Observable
import foo.starred.kontext.api.data.Observable.Companion.and
import net.minecraft.network.protocol.Packet

open class Module(
    name: String,
    description: String,
    category: ConfigCategory,
    default: Boolean = false
) : KonfigModule(IonicConfig, name, description, category, default) {
    private val _location: Observable<Boolean> = IonicModuleScope.get(this::class)

    override val observable: Observable<Boolean> = super.observable and _location

    protected inline fun <reified T : IonicEvent> on(priority: Int = 0, noinline handler: T.() -> Unit): KBusNode<*> {
        return foo.starred.ionic.event.core.on<T>(priority, handler).runWhen(observable)
    }

    protected inline fun <reified E : PacketEvent, reified P : Packet<*>> on(priority: Int = 0, noinline handler: P.(E) -> Unit): KBusNode<*> {
        return foo.starred.ionic.event.core.on<E, P>(priority, handler).runWhen(observable)
    }
}
