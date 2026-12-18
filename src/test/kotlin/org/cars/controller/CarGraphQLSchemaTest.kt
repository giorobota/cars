package org.cars.controller

import org.cars.api.dto.CarDto
import org.cars.api.input.CarInput
import org.cars.api.service.CarQueryService
import org.cars.api.service.CarUpdateService
import org.junit.jupiter.api.Test
import org.mockito.BDDMockito.given
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.graphql.GraphQlTest
import org.springframework.graphql.test.tester.GraphQlTester
import org.springframework.test.context.bean.override.mockito.MockitoBean
import reactor.test.StepVerifier
import java.time.Duration

@GraphQlTest(CarGraphQLController::class)
class CarGraphQLSchemaTest {

    @Autowired
    private lateinit var graphql: GraphQlTester

    @MockitoBean
    private lateinit var carQueryService: CarQueryService

    @MockitoBean
    private lateinit var carUpdateService: CarUpdateService

    @Test
    fun `an update mutation emits the updated car through the schema`() {
        val input = CarInput("Toyota", "Corolla", "Blue", 2024, 24000)
        given(carUpdateService.updateCar(7L, input))
            .willReturn(CarDto(7L, "Toyota", "Corolla", "Blue", 2024, 24000))

        val updates = graphql.document("subscription { carUpdated { id color } }")
            .executeSubscription()
            .toFlux("carUpdated.color", String::class.java)

        StepVerifier.create(updates)
            .then {
                graphql.document(
                    """
                    mutation {
                        updateCar(id: "7", car: {brand: "Toyota", model: "Corolla", color: "Blue", year: 2024, price: 24000}) {
                            id
                            color
                        }
                    }
                    """.trimIndent()
                ).execute().path("updateCar.color").entity(String::class.java).isEqualTo("Blue")
            }
            .expectNext("Blue")
            .thenCancel()
            .verify(Duration.ofSeconds(5))
    }

    @Test
    fun `delete returns a Boolean for existing and missing cars`() {
        given(carUpdateService.deleteCar(7L))
            .willReturn(CarDto(7L, "Toyota", "Corolla", "Blue", 2024, 24000))

        graphql.document("""mutation { deleteCar(id: "7") }""")
            .execute().path("deleteCar").entity(Boolean::class.javaObjectType).isEqualTo(true)
        graphql.document("""mutation { deleteCar(id: "99") }""")
            .execute().path("deleteCar").entity(Boolean::class.javaObjectType).isEqualTo(false)
    }
}
