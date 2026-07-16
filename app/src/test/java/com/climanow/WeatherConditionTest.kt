package com.climanow

import com.climanow.domain.model.WeatherCondition
import org.junit.Assert.assertEquals
import org.junit.Test

class WeatherConditionTest {

    @Test
    fun `codigo 0 mapeia para ceu limpo`() {
        assertEquals(WeatherCondition.CEU_LIMPO, WeatherCondition.fromWmoCode(0))
    }

    @Test
    fun `codigos de chuva mapeiam corretamente`() {
        assertEquals(WeatherCondition.CHUVA, WeatherCondition.fromWmoCode(61))
        assertEquals(WeatherCondition.CHUVA_FORTE, WeatherCondition.fromWmoCode(82))
    }

    @Test
    fun `codigo desconhecido nao quebra o app`() {
        assertEquals(WeatherCondition.DESCONHECIDO, WeatherCondition.fromWmoCode(999))
    }
}
