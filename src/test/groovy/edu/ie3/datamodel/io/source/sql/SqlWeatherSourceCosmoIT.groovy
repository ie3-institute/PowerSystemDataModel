/*
 * © 2021. TU Dortmund University,
 * Institute of Energy Systems, Energy Efficiency and Energy Economics,
 * Research group Distribution grid planning and operation
 */
package edu.ie3.datamodel.io.source.sql

import edu.ie3.datamodel.exceptions.NoDataException
import edu.ie3.datamodel.io.connectors.SqlConnector
import edu.ie3.datamodel.io.factory.timeseries.CosmoTimeBasedWeatherValueFactory
import edu.ie3.datamodel.models.timeseries.individual.IndividualTimeSeries
import edu.ie3.datamodel.models.timeseries.individual.TimeBasedValue
import edu.ie3.datamodel.models.value.WeatherValue
import edu.ie3.test.common.CosmoWeatherTestData
import edu.ie3.test.helper.TestContainerHelper
import edu.ie3.test.helper.WeatherSourceTestHelper
import edu.ie3.util.geo.GeoUtils
import edu.ie3.util.interval.ClosedInterval
import org.locationtech.jts.geom.Point
import org.testcontainers.containers.Container
import org.testcontainers.postgresql.PostgreSQLContainer
import org.testcontainers.spock.Testcontainers
import org.testcontainers.utility.MountableFile
import spock.lang.Shared
import spock.lang.Specification

@Testcontainers
class SqlWeatherSourceCosmoIT extends Specification implements TestContainerHelper {

  @Shared
  PostgreSQLContainer postgreSQLContainer = new PostgreSQLContainer("postgres:18.3")

  @Shared
  SqlWeatherSource source

  static String schemaName = "public"
  static String weatherTableName = "weather"

  def setupSpec() {
    // Copy sql import script into docker
    MountableFile sqlImportFile = getMountableFile("_weather/cosmo/weather.sql")
    postgreSQLContainer.copyFileToContainer(sqlImportFile, "/home/weather_cosmo.sql")
    // Execute import script
    Container.ExecResult res = postgreSQLContainer.execInContainer("psql", "-Utest", "-f/home/weather_cosmo.sql")
    assert res.stderr.empty

    def connector = new SqlConnector(postgreSQLContainer.jdbcUrl, postgreSQLContainer.username, postgreSQLContainer.password)
    def weatherFactory = new CosmoTimeBasedWeatherValueFactory()
    source = new SqlWeatherSource(connector, CosmoWeatherTestData.coordinateSource, schemaName, weatherTableName, weatherFactory)
  }

  def "A SqlWeatherSource can read and correctly parse a single value for a specific date and coordinate"() {
    given:
    def expectedTimeBasedValue = new TimeBasedValue(CosmoWeatherTestData.TIME_15H, CosmoWeatherTestData.WEATHER_VALUE_193186_15H)

    when:
    def optTimeBasedValue = source.getWeatherByPoint(CosmoWeatherTestData.TIME_15H, CosmoWeatherTestData.COORDINATE_193186)

    then:
    optTimeBasedValue != null
    WeatherSourceTestHelper.equalsIgnoreUUID(optTimeBasedValue, expectedTimeBasedValue)
  }

  def "A SqlWeatherSource throws NoDataException for an invalid coordinate"() {
    given:
    def invalidCoordinate = GeoUtils.buildPoint(89d, 88d)

    when:
    source.getWeatherByPoint(CosmoWeatherTestData.TIME_15H, invalidCoordinate)

    then:
    def ex = thrown(NoDataException)
    ex.message.contains("No coordinate ID found for the given point")
    ex.message.contains(invalidCoordinate.toString())
  }

  def "A SqlWeatherSource can read multiple time series values for multiple coordinates"() {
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

  def "A SqlWeatherSource throws NoDataException for invalid coordinates"() {
    given:
    def coordinates = [
      GeoUtils.buildPoint(89d, 88d),
      GeoUtils.buildPoint(89d, 89d)
    ]
    def timeInterval = new ClosedInterval(CosmoWeatherTestData.TIME_16H, CosmoWeatherTestData.TIME_17H)

    when:
    source.getWeatherByPoint(timeInterval, coordinates)

    then:
    def ex = thrown(NoDataException)
    ex.message.contains("No weather data found for any of the requested coordinates in the given time interval")
  }

  def "A SqlWeatherSource can read all weather data in a given time interval"() {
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

  def "A SqlWeatherSource falls back to the last known value when no exact weather data is found at a specific time"() {
    given:
    def futureTime = CosmoWeatherTestData.TIME_17H.plusHours(3)
    def expectedFallback = new TimeBasedValue(CosmoWeatherTestData.TIME_17H, CosmoWeatherTestData.WEATHER_VALUE_193186_17H)

    when:
    def result = source.getWeatherByPoint(futureTime, CosmoWeatherTestData.COORDINATE_193186)

    then:
    result != null
    WeatherSourceTestHelper.equalsIgnoreUUID(result, expectedFallback)
  }

  def "A SqlWeatherSource throws NoDataException when no weather data is found at a specific time and no earlier data is available"() {
    given:
    def timeBeforeAllData = CosmoWeatherTestData.TIME_15H.minusHours(1)

    when:
    source.getWeatherByPoint(timeBeforeAllData, CosmoWeatherTestData.COORDINATE_193186)

    then:
    def ex = thrown(NoDataException)
    ex.message.contains("No weather data found for coordinate")
    ex.message.contains("no earlier data available")
  }

  def "A SqlWeatherSource throws NoDataException when the fallback is beyond the maximum allowed steps"() {
    given:
    def farFutureTime = CosmoWeatherTestData.TIME_17H.plusHours(4)

    when:
    source.getWeatherByPoint(farFutureTime, CosmoWeatherTestData.COORDINATE_193186)

    then:
    def ex = thrown(NoDataException)
    ex.message.contains("No weather data found for coordinate")
    ex.message.contains("exceeds the maximum fallback")
  }

  def "A SqlWeatherSource returns all time keys after a given time key correctly"() {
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
  }

  def "A SqlWeatherSource returns partial results for mixed valid and invalid coordinates"() {
    given:
    def validCoordinate = CosmoWeatherTestData.COORDINATE_193186
    def invalidCoordinate = GeoUtils.buildPoint(999d, 999d)
    def timeInterval = new ClosedInterval(CosmoWeatherTestData.TIME_15H, CosmoWeatherTestData.TIME_17H)

    when:
    def result = source.getWeatherByPoint(timeInterval, [
      validCoordinate,
      invalidCoordinate
    ])

    then:
    result.size() == 1
    result.containsKey(validCoordinate)
    !result.containsKey(invalidCoordinate)
  }
}
