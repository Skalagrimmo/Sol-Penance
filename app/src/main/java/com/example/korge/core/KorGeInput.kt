package com.example.korge.core

sealed class KorGeInputEvent {
    data class Move(val directionX: Float) : KorGeInputEvent()
    object Jump : KorGeInputEvent()
    object SolarDash : KorGeInputEvent()
    object LightMeleeCombo : KorGeInputEvent()
    object HeavyChargedThrust : KorGeInputEvent()
    object Parry : KorGeInputEvent()
    object CastSpell : KorGeInputEvent()
    object SwitchSpell : KorGeInputEvent()
}
