package com.example.engine.ecs

import kotlin.reflect.KClass

typealias EntityId = Int

class EcsWorld {
    private var nextEntityId = 1
    val activeEntities = mutableSetOf<EntityId>()
    val componentMap = mutableMapOf<KClass<out Component>, MutableMap<EntityId, Component>>()

    fun createEntity(): EntityId {
        val id = nextEntityId++
        activeEntities.add(id)
        return id
    }

    fun removeEntity(entityId: EntityId) {
        activeEntities.remove(entityId)
        for (map in componentMap.values) {
            map.remove(entityId)
        }
    }

    fun <T : Component> addComponent(entityId: EntityId, component: T): T {
        val type = component::class
        val map = componentMap.getOrPut(type) { mutableMapOf() }
        map[entityId] = component
        return component
    }

    @Suppress("UNCHECKED_CAST")
    fun <T : Component> getComponent(entityId: EntityId, type: KClass<T>): T? {
        return componentMap[type]?.get(entityId) as? T
    }

    inline fun <reified T : Component> getComponent(entityId: EntityId): T? {
        return getComponent(entityId, T::class)
    }

    inline fun <reified T1 : Component> query(): List<EntityId> {
        val map1 = componentMap[T1::class] ?: return emptyList()
        return activeEntities.filter { map1.containsKey(it) }
    }

    inline fun <reified T1 : Component, reified T2 : Component> queryTwo(): List<EntityId> {
        val map1 = componentMap[T1::class] ?: return emptyList()
        val map2 = componentMap[T2::class] ?: return emptyList()
        return activeEntities.filter { map1.containsKey(it) && map2.containsKey(it) }
    }

    fun clear() {
        activeEntities.clear()
        componentMap.clear()
        nextEntityId = 1
    }
}
