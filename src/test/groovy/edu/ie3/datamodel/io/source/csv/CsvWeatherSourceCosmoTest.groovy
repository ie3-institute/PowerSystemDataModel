/*
 * © 2021. TU Dortmund University,
 * Institute of Energy Systems, Energy Efficiency and Energy Economics,
 * Research group Distribution grid planning and operation
 */
package edu.ie3.datamodel.io.source.csv

import static edu.ie3.datamodel.models.StandardUnits.*

import edu.ie3.datamodel.exceptions.NoDataException
import edu.ie3.datamodel.exceptions.SourceException
import edu.ie3.datamodel.io.factory.timeseries.CosmoTimeBasedWeatherValueFactory
import edu.ie3.datamodel.io.naming.FileNamingStrategy
import edu.ie3.datamodel.io.source.IdCoordinateSource
import edu.ie3.datamodel.models.timeseries.individual.IndividualTimeSeries
import edu.ie3.datamodel.models.timeseries.individual.TimeBasedValue
import edu.ie3.datamodel.models.value.*
import edu.ie3.test.common.CosmoWeatherTestData
import edu.ie3.test.common.WeatherTestData
import edu.ie3.test.helper.WeatherSourceTestHelper
import edu.ie3.util.TimeUtil
import edu.ie3.util.geo.GeoUtils
import edu.ie3.util.interval.ClosedInterval
import org.locationtech.jts.geom.Coordinate
import org.locationtech.jts.geom.Point
import spock.lang.Shared
import spock.lang.Specification
import tech.units.indriya.quantity.Quantities
import tech.units.indriya.unit.Units

class CsvWeatherSourceCosmoTest extends Specification implements CsvTestDataMeta {

  @Shared
  CsvWeatherSource source

  @Shared
  IdCoordinateSource coordinateSource

  def setupSpec() {
    coordinateSource = CosmoWeatherTestData.coordinateSource
    def weatherFactory = new CosmoTimeBasedWeatherValueFactory()
    source = new CsvWeatherSource(";", weatherCosmoFolderPath, new FileNamingStrategy(), coordinateSource, weatherFactory)
  }

  def "A CsvWeatherSource can read and correctly parse a single value for a specific date and coordinate"() {
    given:
    def expectedTimeBasedValue = new TimeBasedValue(CosmoWeatherTestData.TIME_15H, CosmoWeatherTestData.WEATHER_VALUE_193186_15H)

    when:
    def optTimeBasedValue = source.getWeatherByPoint(CosmoWeatherTestData.TIME_15H, CosmoWeatherTestData.COORDINATE_193186)

    then:
    optTimeBasedValue != null
    WeatherSourceTestHelper.equalsIgnoreUUID(optTimeBasedValue, expectedTimeBasedValue)
  }

  def "A CsvWeatherSource can read multiple time series values for multiple coordinates"() {
    given:
    def coordinates = [
      CosmoWeatherTestData.COORDINATE_193186,
      CosmoWeatherTestData.COORDINATE_193187
    ]
    def timeInterval = new ClosedInterval(CosmoWeatherTestData.TIME_16H, CosmoWeatherTestData.TIME_17H)
    def timeSeries193186 = new IndividualTimeSeries(null,
        [
          new TimeBasedValue(CosmoWeatherTestData.TIME_16H, CosmoWeatherTestData.WEATHER_VALUE_193186_16H),
          new TimeBasedValue(CosmoWeatherTestData.TIME_17H, CosmoWeatherTestData.WEATHER_VALUE_193186_17H)
        ]
        as Set<TimeBasedValue>)
    def timeSeries193187 = new IndividualTimeSeries(null,
        [
          new TimeBasedValue(CosmoWeatherTestData.TIME_16H, CosmoWeatherTestData.WEATHER_VALUE_193187_16H)
        ] as Set<TimeBasedValue>)

    when:
    Map<Point, IndividualTimeSeries<WeatherValue>> coordinateToTimeSeries = source.getWeatherByPoint(timeInterval, coordinates)

    then:
    coordinateToTimeSeries.keySet().size() == 2
    WeatherSourceTestHelper.equalsIgnoreUUID(coordinateToTimeSeries.get(CosmoWeatherTestData.COORDINATE_193186), timeSeries193186)
    WeatherSourceTestHelper.equalsIgnoreUUID(coordinateToTimeSeries.get(CosmoWeatherTestData.COORDINATE_193187), timeSeries193187)
  }

  def "A CsvWeatherSource can read all weather data in a given time interval"() {
    given:
    def timeInterval = new ClosedInterval(CosmoWeatherTestData.TIME_15H, CosmoWeatherTestData.TIME_17H)
    def timeSeries193186 = new IndividualTimeSeries(null,
        [
          new TimeBasedValue(CosmoWeatherTestData.TIME_15H, CosmoWeatherTestData.WEATHER_VALUE_193186_15H),
          new TimeBasedValue(CosmoWeatherTestData.TIME_16H, CosmoWeatherTestData.WEATHER_VALUE_193186_16H),
          new TimeBasedValue(CosmoWeatherTestData.TIME_17H, CosmoWeatherTestData.WEATHER_VALUE_193186_17H)
        ] as Set<TimeBasedValue>)
    def timeSeries193187 = new IndividualTimeSeries(null,
        [
          new TimeBasedValue(CosmoWeatherTestData.TIME_15H, CosmoWeatherTestData.WEATHER_VALUE_193187_15H),
          new TimeBasedValue(CosmoWeatherTestData.TIME_16H, CosmoWeatherTestData.WEATHER_VALUE_193187_16H)
        ] as Set<TimeBasedValue>)
    def timeSeries193188 = new IndividualTimeSeries(null,
        [
          new TimeBasedValue(CosmoWeatherTestData.TIME_15H, CosmoWeatherTestData.WEATHER_VALUE_193188_15H)
        ] as Set<TimeBasedValue>)

    when:
    Map<Point, IndividualTimeSeries<WeatherValue>> coordinateToTimeSeries = source.getWeatherByPoint(timeInterval)

    then:
    coordinateToTimeSeries.keySet().size() == 3
    WeatherSourceTestHelper.equalsIgnoreUUID(coordinateToTimeSeries.get(CosmoWeatherTestData.COORDINATE_193186).entries, timeSeries193186.entries)
    WeatherSourceTestHelper.equalsIgnoreUUID(coordinateToTimeSeries.get(CosmoWeatherTestData.COORDINATE_193187).entries, timeSeries193187.entries)
    WeatherSourceTestHelper.equalsIgnoreUUID(coordinateToTimeSeries.get(CosmoWeatherTestData.COORDINATE_193188).entries, timeSeries193188.entries)
  }

  def "The CsvWeatherSource is able to build a single WeatherValue from field to value mapping"() {
    given:
    def defaultCoordinate = GeoUtils.DEFAULT_GEOMETRY_FACTORY.createPoint(new Coordinate(7.4116482, 51.4843281))
    def coordinateSource = Mock(IdCoordinateSource)
    /* The weather files refer to their own coordinate ids, which have to resolve as well now */
    coordinateSource.getCoordinate(_) >> defaultCoordinate
    coordinateSource.getCoordinatesById(_) >> { args ->
      args[0].collectEntries { id -> [(id): defaultCoordinate] }
    }
    def weatherFactory = new CosmoTimeBasedWeatherValueFactory()
    def source = new CsvWeatherSource(";", weatherCosmoFolderPath, new FileNamingStrategy(), coordinateSource, weatherFactory)
    def fieldToValues = [
      "uuid" : "71a79f59-eebf-40c1-8358-ba7414077d57",
      "time" : "2020-10-16T12:40:42Z",
      "coordinateId" : "5",
      "directIrradiance" : "1.234",
      "diffuseIrradiance" : "5.678",
      "temperature" : "9.1011",
      "windVelocity" : "12.1314",
      "windDirection" : "15.1617",
      "groundTemperatureLevel1": "8.0",
      "groundTemperatureLevel2": "9.5"
    ]
    def expectedValue = new TimeBasedValue(
        TimeUtil.withDefaults.toZonedDateTime("2020-10-16T12:40:42Z"),
        new WeatherValue(
            defaultCoordinate,
            OptionalInt.of(5),
            new SolarIrradianceValue(
                Quantities.getQuantity(1.234, SOLAR_IRRADIANCE),
                Quantities.getQuantity(5.678, SOLAR_IRRADIANCE)
                ),
            new TemperatureValue(
                Quantities.getQuantity(9.1011, Units.KELVIN)
                ),
            new WindValue(
                Quantities.getQuantity(15.1617, WIND_DIRECTION),
                Quantities.getQuantity(12.1314, WIND_VELOCITY)),
            Optional.of(new GroundTemperatureValue(
                Quantities.getQuantity(8.0, Units.KELVIN)
                )),
            Optional.of(new GroundTemperatureValue(
                Quantities.getQuantity(9.5, Units.KELVIN)
                )))
    )

    when:
    def actual = source.buildWeatherValue(fieldToValues)

    then:
    actual.present
    /* TimeBasedValue is Comparable, so a plain == would only compare the time stamps. The helper
     * compares the weather fields unit aware, the coordinate and its id are checked explicitly. */
    WeatherSourceTestHelper.equalsIgnoreUUID(actual.get(), expectedValue)
    actual.get().value.coordinate == defaultCoordinate
    actual.get().value.coordinateId == OptionalInt.of(5)
  }

  def "The CsvWeatherSource throws an exception, if the coordinate field is empty"() {
    given:
    def defaultCoordinate = GeoUtils.DEFAULT_GEOMETRY_FACTORY.createPoint(new Coordinate(7.4116482, 51.4843281))
    def coordinateSource = Mock(IdCoordinateSource)
    /* The weather files refer to their own coordinate ids, which have to resolve as well now */
    coordinateSource.getCoordinate(_) >> defaultCoordinate
    coordinateSource.getCoordinatesById(_) >> { args ->
      args[0].collectEntries { id -> [(id): defaultCoordinate] }
    }
    def weatherFactory = new CosmoTimeBasedWeatherValueFactory()
    def source = new CsvWeatherSource(";", weatherCosmoFolderPath, new FileNamingStrategy(), coordinateSource, weatherFactory)
    def fieldToValues = [
      "uuid" : "71a79f59-eebf-40c1-8358-ba7414077d57",
      "time" : "2020-10-16T12:40:42Z",
      "coordinate_id" : "",
      "direct_irradiance" : "1.234",
      "diffuse_irradiance": "5.678",
      "temperature" : "9.1011",
      "wind_velocity" : "12.1314",
      "wind_direction" : "15.1617"
    ]

    when:
    source.buildWeatherValue(fieldToValues)

    then:
    thrown(SourceException)
  }

  def "The CsvWeatherSource throws an exception, if the coordinate field is missing"() {
    given:
    def defaultCoordinate = GeoUtils.DEFAULT_GEOMETRY_FACTORY.createPoint(new Coordinate(7.4116482, 51.4843281))
    def coordinateSource = Mock(IdCoordinateSource)
    /* The weather files refer to their own coordinate ids, which have to resolve as well now */
    coordinateSource.getCoordinate(_) >> defaultCoordinate
    coordinateSource.getCoordinatesById(_) >> { args ->
      args[0].collectEntries { id -> [(id): defaultCoordinate] }
    }
    def weatherFactory = new CosmoTimeBasedWeatherValueFactory()
    def source = new CsvWeatherSource(";", weatherCosmoFolderPath, new FileNamingStrategy(), coordinateSource, weatherFactory)
    def fieldToValues = [
      "uuid" : "71a79f59-eebf-40c1-8358-ba7414077d57",
      "time" : "2020-10-16T12:40:42Z",
      "direct_irradiance" : "1.234",
      "diffuse_irradiance" : "5.678",
      "temperature" : "9.1011",
      "wind_velocity" : "12.1314",
      "wind_direction" : "15.1617",
    ]

    when:
    source.buildWeatherValue(fieldToValues)

    then:
    thrown(SourceException)
  }

  def "The CsvWeatherSource throws an exception, if the coordinate cannot be obtained"() {
    given:
    def coordinateSource = Mock(IdCoordinateSource)
    /* Resolves the ids of the weather files, but not the one used in the field map below */
    coordinateSource.getCoordinate(_) >> { args ->
      if (args[0] == 6) throw new SourceException("No coordinate found for the following coordinate ids: [6]")
      return GeoUtils.DEFAULT_GEOMETRY_FACTORY.createPoint(new Coordinate(7.4116482, 51.4843281))
    }
    coordinateSource.getCoordinatesById(_) >> { args ->
      args[0].collectEntries { id ->
        [(id): GeoUtils.DEFAULT_GEOMETRY_FACTORY.createPoint(new Coordinate(7.4116482, 51.4843281))]
      }
    }
    def weatherFactory = new CosmoTimeBasedWeatherValueFactory()
    def source = new CsvWeatherSource(";", weatherCosmoFolderPath, new FileNamingStrategy(), coordinateSource, weatherFactory)
    def fieldToValues = [
      "uuid" : "71a79f59-eebf-40c1-8358-ba7414077d57",
      "time" : "2020-10-16T12:40:42Z",
      "coordinate_id" : "6",
      "direct_irradiance" : "1.234",
      "diffuse_irradiance": "5.678",
      "temperature" : "9.1011",
      "wind_velocity" : "12.1314",
      "wind_direction" : "15.1617"
    ]

    when:
    source.buildWeatherValue(fieldToValues)

    then:
    thrown(SourceException)
  }

  def "A CsvWeatherSource falls back to the last known value when no exact weather data is found for a coordinate at a specific time"() {
    given:
    def futureTime = CosmoWeatherTestData.TIME_17H.plusHours(3)
    def expectedFallback = new TimeBasedValue(CosmoWeatherTestData.TIME_17H, CosmoWeatherTestData.WEATHER_VALUE_193186_17H)

    when:
    def result = source.getWeatherByPoint(futureTime, CosmoWeatherTestData.COORDINATE_193186)

    then:
    result != null
    WeatherSourceTestHelper.equalsIgnoreUUID(result, expectedFallback)
  }

  def "A CsvWeatherSource throws NoDataException when no weather data is found for a coordinate at a specific time and no earlier data is available"() {
    given:
    def timeBeforeAllData = CosmoWeatherTestData.TIME_15H.minusHours(1)

    when:
    source.getWeatherByPoint(timeBeforeAllData, CosmoWeatherTestData.COORDINATE_193186)

    then:
    def ex = thrown(NoDataException)
    ex.message.contains("No weather data found for coordinate")
    ex.message.contains("no earlier data available")
  }

  def "A CsvWeatherSource throws NoDataException when the fallback is beyond the maximum allowed steps"() {
    given:
    def farFutureTime = CosmoWeatherTestData.TIME_17H.plusHours(4)

    when:
    source.getWeatherByPoint(farFutureTime, CosmoWeatherTestData.COORDINATE_193186)

    then:
    def ex = thrown(NoDataException)
    ex.message.contains("No weather data found for coordinate")
    ex.message.contains("exceeds the maximum fallback")
  }

  def "A CsvWeatherSource returns partial results when one coordinate has a valid ID but no data in the CSV files"() {
    given:
    def phantomPoint = GeoUtils.DEFAULT_GEOMETRY_FACTORY.createPoint(new Coordinate(99d, 99d))
    def extendedSource = new WeatherTestData.DummyIdCoordinateSource() {
          int getId(Point point) throws SourceException {
            if (point == phantomPoint) return 99999
            return super.getId(point)
          }

          @Override
          Map<Integer, Point> getCoordinatesById(Collection<Integer> ids) throws SourceException {
            if (ids.contains(99999)) {
              Map<Integer, Point> resolved = new HashMap<>(super.getCoordinatesById(ids - 99999))
              resolved.put(99999, phantomPoint)
              return resolved
            }
            return super.getCoordinatesById(ids)
          }
        }
    def partialSource = new CsvWeatherSource(";", weatherCosmoFolderPath, new FileNamingStrategy(), extendedSource, new CosmoTimeBasedWeatherValueFactory())
    def timeInterval = new ClosedInterval(CosmoWeatherTestData.TIME_15H, CosmoWeatherTestData.TIME_17H)

    when:
    def result = partialSource.getWeatherByPoint(timeInterval, [
      CosmoWeatherTestData.COORDINATE_193186,
      phantomPoint
    ])

    then: "only the coordinate with actual CSV data is returned, no exception is thrown"
    result.keySet().size() == 1
    result.containsKey(CosmoWeatherTestData.COORDINATE_193186)
    !result.containsKey(phantomPoint)
  }

  def "A CsvWeatherSource can read all weather data in a given time interval mapped to the coordinate ids"() {
    given:
    def timeInterval = new ClosedInterval(CosmoWeatherTestData.TIME_15H, CosmoWeatherTestData.TIME_17H)

    when:
    Map<Integer, IndividualTimeSeries<WeatherValue>> idToTimeSeries = source.getWeather(timeInterval)

    then:
    idToTimeSeries.keySet() == [193186, 193187, 193188] as Set
    idToTimeSeries.get(193186).entries.size() == 3
    idToTimeSeries.get(193187).entries.size() == 2
    idToTimeSeries.get(193188).entries.size() == 1
  }

  def "A CsvWeatherSource can read multiple time series values for multiple coordinate ids"() {
    given:
    def timeInterval = new ClosedInterval(CosmoWeatherTestData.TIME_16H, CosmoWeatherTestData.TIME_17H)
    def timeSeries193186 = new IndividualTimeSeries(null,
        [
          new TimeBasedValue(CosmoWeatherTestData.TIME_16H, CosmoWeatherTestData.WEATHER_VALUE_193186_16H),
          new TimeBasedValue(CosmoWeatherTestData.TIME_17H, CosmoWeatherTestData.WEATHER_VALUE_193186_17H)
        ] as Set<TimeBasedValue>)
    def timeSeries193187 = new IndividualTimeSeries(null,
        [
          new TimeBasedValue(CosmoWeatherTestData.TIME_16H, CosmoWeatherTestData.WEATHER_VALUE_193187_16H)
        ] as Set<TimeBasedValue>)

    when:
    Map<Integer, IndividualTimeSeries<WeatherValue>> idToTimeSeries = source.getWeather(timeInterval, [193186, 193187])

    then:
    idToTimeSeries.keySet() == [193186, 193187] as Set
    WeatherSourceTestHelper.equalsIgnoreUUID(idToTimeSeries.get(193186), timeSeries193186)
    WeatherSourceTestHelper.equalsIgnoreUUID(idToTimeSeries.get(193187), timeSeries193187)
  }

  def "A CsvWeatherSource hands back the distinct coordinate ids present in its data"() {
    when:
    def actual = source.coordinateIds

    then:
    actual as Set == [193186, 193187, 193188] as Set
  }

  def "A CsvWeatherSource rejects weather data referencing an unknown coordinate id"() {
    given: "a coordinate source that does not know the ids used in the weather files"
    def emptyCoordinateSource = new WeatherTestData.DummyIdCoordinateSource() {
          @Override
          Map<Integer, Point> getCoordinatesById(Collection<Integer> ids) throws SourceException {
            throw new SourceException("No coordinate found for the following coordinate ids: " + ids)
          }
        }

    when:
    new CsvWeatherSource(";", weatherCosmoFolderPath, new FileNamingStrategy(), emptyCoordinateSource, new CosmoTimeBasedWeatherValueFactory())

    then: "the incompleteness surfaces while the source is set up, not in the middle of a run"
    thrown(SourceException)
  }

  def "A CsvWeatherSource returns partial results for coordinate ids without data"() {
    given:
    def timeInterval = new ClosedInterval(CosmoWeatherTestData.TIME_15H, CosmoWeatherTestData.TIME_17H)

    when:
    def actual = source.getWeather(timeInterval, [193186, 99999])

    then:
    actual.keySet() == [193186] as Set
  }

  def "A CsvWeatherSource throws an exception if none of the queried coordinate ids has data"() {
    given:
    def timeInterval = new ClosedInterval(CosmoWeatherTestData.TIME_15H, CosmoWeatherTestData.TIME_17H)

    when:
    source.getWeather(timeInterval, [99998, 99999])

    then:
    thrown(NoDataException)
  }

  def "The CsvWeatherSource returns all time keys after a given time for a specific coordinate id"() {
    when:
    def actual = source.getTimeKeysAfter(CosmoWeatherTestData.TIME_15H, 193186)

    then:
    actual == [
      CosmoWeatherTestData.TIME_16H,
      CosmoWeatherTestData.TIME_17H
    ]
  }

  def "The CsvWeatherSource returns all time keys after a given time key mapped to the coordinate ids"() {
    when:
    def actual = source.getTimeKeysAfter(CosmoWeatherTestData.TIME_15H)

    then:
    actual.keySet() == [193186, 193187] as Set
    actual.get(193186) == [
      CosmoWeatherTestData.TIME_16H,
      CosmoWeatherTestData.TIME_17H
    ]
    actual.get(193187) == [CosmoWeatherTestData.TIME_16H]
  }

  def "The CsvWeatherSource returns all time keys after a given time for a specific coordinate"() {
    given:
    def time = CosmoWeatherTestData.TIME_15H

    when:
    def actual = source.getTimeKeysAfterByPoint(time, CosmoWeatherTestData.COORDINATE_193186)

    then:
    actual == [
      CosmoWeatherTestData.TIME_16H,
      CosmoWeatherTestData.TIME_17H
    ]
  }

  def "The CsvWeatherSource returns all time keys after a given time key correctly"() {
    given:
    def time = CosmoWeatherTestData.TIME_15H

    when:
    def actual = source.getTimeKeysAfterByPoint(time)

    then:
    actual.size() == 2

    actual.get(CosmoWeatherTestData.COORDINATE_193186) == [
      CosmoWeatherTestData.TIME_16H,
      CosmoWeatherTestData.TIME_17H
    ]
    actual.get(CosmoWeatherTestData.COORDINATE_193187) == [CosmoWeatherTestData.TIME_16H]
    !actual.containsKey(CosmoWeatherTestData.COORDINATE_193188)
  }
}
