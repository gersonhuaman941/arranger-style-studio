package com.gerson.arrangerstylestudio.data

enum class Brand(val displayName: String) { KORG("KORG"), YAMAHA("YAMAHA") }

data class KeyboardModel(val id: String, val name: String, val series: String, val brand: Brand)

object KeyboardCatalog {
    val korg = listOf(
        KeyboardModel("pa50", "PA50", "Serie PA", Brand.KORG),
        KeyboardModel("micro-arranger", "MicroArranger", "Serie PA", Brand.KORG),
        KeyboardModel("pa300", "PA300", "Serie PA", Brand.KORG),
        KeyboardModel("pa500", "PA500", "Serie PA", Brand.KORG),
        KeyboardModel("pa600", "PA600", "Serie PA", Brand.KORG),
        KeyboardModel("pa700", "PA700", "Serie PA", Brand.KORG),
        KeyboardModel("pa800", "PA800", "Serie PA", Brand.KORG),
        KeyboardModel("pa900", "PA900", "Serie PA", Brand.KORG),
        KeyboardModel("pa1000", "PA1000", "Serie PA", Brand.KORG),
        KeyboardModel("pa3x", "PA3X", "Serie PA", Brand.KORG),
        KeyboardModel("pa4x", "PA4X", "Serie PA", Brand.KORG),
        KeyboardModel("pa5x", "PA5X", "Serie PA", Brand.KORG)
    )

    val yamaha = listOf(
        KeyboardModel("psr-e403", "PSR-E403", "PSR-E", Brand.YAMAHA),
        KeyboardModel("psr-e423", "PSR-E423", "PSR-E", Brand.YAMAHA),
        KeyboardModel("psr-e473", "PSR-E473", "PSR-E", Brand.YAMAHA),
        KeyboardModel("psr-s650", "PSR-S650", "PSR-S", Brand.YAMAHA),
        KeyboardModel("psr-s750", "PSR-S750", "PSR-S", Brand.YAMAHA),
        KeyboardModel("psr-s950", "PSR-S950", "PSR-S", Brand.YAMAHA),
        KeyboardModel("psr-sx600", "PSR-SX600", "PSR-SX", Brand.YAMAHA),
        KeyboardModel("psr-sx700", "PSR-SX700", "PSR-SX", Brand.YAMAHA),
        KeyboardModel("psr-sx720", "PSR-SX720", "PSR-SX", Brand.YAMAHA),
        KeyboardModel("psr-sx900", "PSR-SX900", "PSR-SX", Brand.YAMAHA),
        KeyboardModel("psr-sx920", "PSR-SX920", "PSR-SX", Brand.YAMAHA)
    )

    fun modelsFor(brand: Brand): List<KeyboardModel> = if (brand == Brand.KORG) korg else yamaha
}
