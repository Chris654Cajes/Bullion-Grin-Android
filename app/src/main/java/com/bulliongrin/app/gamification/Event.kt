package com.bulliongrin.app.gamification

/** Wraps a value so it is only ever consumed (observed) once — used for one-shot UI events like a level-up popup. */
open class Event<out T>(private val content: T) {

    private var hasBeenHandled = false

    fun getIfNotHandled(): T? {
        return if (hasBeenHandled) {
            null
        } else {
            hasBeenHandled = true
            content
        }
    }

    fun peek(): T = content
}
