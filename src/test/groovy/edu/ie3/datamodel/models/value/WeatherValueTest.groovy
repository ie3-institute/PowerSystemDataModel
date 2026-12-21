/*
 * © 2026. TU Dortmund University,
 * Institute of Energy Systems, Energy Efficiency and Energy Economics,
 * Research group Distribution grid planning and operation
 */
package edu.ie3.datamodel.models.value

import edu.ie3.datamodel.models.StandardUnits
import edu.ie3.util.geo.GeoUtils
import org.locationtech.jts.geom.Coordinate
import spock.lang.Shared
import spock.lang.Specification
import tech.units.indriya.quantity.Quantities

class WeatherValueTest extends Specification {

  @Shared
  def coordinate = GeoUtils.DEFAULT_GEOMETRY_FACTORY.createPoint(new Coordinate(7.4116482, 51.4843281))

  private static WeatherValue weatherValue(coordinate, OptionalInt coordinateId) {
    return new WeatherValue(
        coordinate,
        coordinateId,
        new SolarIrradianceValue(
            Quantities.getQuantity(5d, StandardUnits.SOLAR_IRRADIANCE),
            Quantities.getQuantity(10d, StandardUnits.SOLAR_IRRADIANCE)),
        new TemperatureValue(Quantities.getQuantity(5d, StandardUnits.TEMPERATURE)),
        new WindValue(
            Quantities.getQuantity(5d, StandardUnits.WIND_DIRECTION),
            Quantities.getQuantity(10d, StandardUnits.WIND_VELOCITY)),
        Optional.empty(),
        Optional.empty())
  }

  def "A WeatherValue without a coordinate id hands back an empty option"() {
    given:
    def withoutId = new WeatherValue(
        coordinate,
        new SolarIrradianceValue(
            Quantities.getQuantity(5d, StandardUnits.SOLAR_IRRADIANCE),
            Quantities.getQuantity(10d, StandardUnits.SOLAR_IRRADIANCE)),
        new TemperatureValue(Quantities.getQuantity(5d, StandardUnits.TEMPERATURE)),
        new WindValue(
            Quantities.getQuantity(5d, StandardUnits.WIND_DIRECTION),
            Quantities.getQuantity(10d, StandardUnits.WIND_VELOCITY)),
        Optional.empty(),
        Optional.empty())

    expect:
    withoutId.coordinateId == OptionalInt.empty()
    weatherValue(coordinate, OptionalInt.of(193186)).coordinateId == OptionalInt.of(193186)
    weatherValue(coordinate, OptionalInt.empty()).coordinateId == OptionalInt.empty()
  }

  def "A WeatherValue keeps its coordinate id across serialization"() {
    given:
    def withId = weatherValue(coordinate, OptionalInt.of(193186))
    def withoutId = weatherValue(coordinate, OptionalInt.empty())

    when:
    def restoredWithId = roundTrip(withId)
    def restoredWithoutId = roundTrip(withoutId)

    then: "the field is transient, so it has to be written and read explicitly"
    restoredWithId.coordinateId == OptionalInt.of(193186)
    restoredWithoutId.coordinateId == OptionalInt.empty()
    restoredWithId == withId
    restoredWithoutId == withoutId
  }

  private static WeatherValue roundTrip(WeatherValue value) {
    def bytes = new ByteArrayOutputStream()
    new ObjectOutputStream(bytes).withCloseable { it.writeObject(value) }
    return new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray())).withCloseable {
      it.readObject() as WeatherValue
    }
  }

  def "The coordinate id of a WeatherValue takes part in equals and hashCode"() {
    given:
    def first = weatherValue(coordinate, OptionalInt.of(193186))
    def second = weatherValue(coordinate, OptionalInt.of(193186))
    def other = weatherValue(coordinate, OptionalInt.of(193187))
    def unknown = weatherValue(coordinate, OptionalInt.empty())

    expect:
    first == second
    first.hashCode() == second.hashCode()

    first != other
    first != unknown
  }
}
