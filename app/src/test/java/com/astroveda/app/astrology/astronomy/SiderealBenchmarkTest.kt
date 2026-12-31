
package com.astroveda.app.astrology.astronomy

import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class SiderealBenchmarkTest {

    private data class Reference(
        val date: String,
        val positions: Map<String, Double>
    )

    private val references = listOf(
        Reference(
            date = "2024-01-01T00:00:00Z",
            positions = mapOf(
                "Sun" to 255.848128629,
                "Moon" to 131.801064183,
                "Mercury" to 238.090834133,
                "Venus" to 218.421460335,
                "Mars" to 243.117507972,
                "Jupiter" to 11.391552084,
                "Saturn" to 309.052723009
            )
        ),
        Reference(
            date = "2024-06-21T12:00:00Z",
            positions = mapOf(
                "Sun" to 66.404189105,
                "Moon" to 239.545433421,
                "Mercury" to 74.624777115,
                "Venus" to 71.005869524,
                "Mars" to 14.873141174,
                "Jupiter" to 41.924379658,
                "Saturn" to 325.172605581
            )
        )
    )

    @Test
    fun planetaryPositionsMatchSwissEphemerisReferences() {

        val toleranceDegrees = 0.03

        references.forEach { reference ->

            val utcMillis =
                Instant.parse(reference.date).toEpochMilli()

            val calculated =
                EphemerisEngine.calculateAll(utcMillis)
                    .associateBy { it.name }

            reference.positions.forEach { (planet, expected) ->

                val actual = calculated[planet]?.siderealLongitude

                assertTrue(
                    "$planet missing for ${reference.date}",
                    actual != null
                )

                val difference =
                    angularDifference(actual!!, expected)

                assertTrue(
                    "$planet on ${reference.date}: " +
                        "expected $expected°, got $actual°, " +
                        "difference $difference°",
                    difference <= toleranceDegrees
                )
            }
        }
    }

    private fun angularDifference(
        first: Double,
        second: Double
    ): Double {
        val difference =
            kotlin.math.abs(first - second) % 360.0

        return minOf(difference, 360.0 - difference)
    }
}
