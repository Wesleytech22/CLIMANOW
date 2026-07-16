package com.climanow

import app.cash.turbine.test
import com.climanow.core.Resource
import com.climanow.domain.model.City
import com.climanow.domain.repository.CityRepository
import com.climanow.domain.usecase.SearchCitiesUseCase
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchCitiesUseCaseTest {

    private val repository: CityRepository = mockk()
    private val useCase = SearchCitiesUseCase(repository)

    @Test
    fun `query curta retorna lista vazia sem chamar a API`() = runTest {
        useCase("a").test {
            val item = awaitItem()
            assertTrue(item is Resource.Success && item.data.isEmpty())
            awaitComplete()
        }
        verify(exactly = 0) { repository.searchCities(any()) }
    }

    @Test
    fun `query valida delega ao repositorio`() = runTest {
        val cidade = City(1, "Recife", "Pernambuco", "Brasil", -8.05, -34.9)
        every { repository.searchCities("Recife") } returns
            flowOf(Resource.Success(listOf(cidade)))

        useCase("  Recife  ").test {
            val item = awaitItem()
            assertTrue(item is Resource.Success && (item.data.first().nome == "Recife"))
            awaitComplete()
        }
    }
}
