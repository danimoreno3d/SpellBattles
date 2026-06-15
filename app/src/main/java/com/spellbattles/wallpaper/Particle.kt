package com.spellbattles.wallpaper

/** A single magical particle (ambient spark or part of a spell burst). */
class Particle {
    var x = 0f
    var y = 0f
    var vx = 0f
    var vy = 0f
    var radius = 1f
    var life = 0f
    var maxLife = 1f
    var baseAlpha = 1f
    var colorIndex = 0
    var twinklePhase = 0f
    var twinkleSpeed = 1f
    var ambient = true
    var active = false
}
