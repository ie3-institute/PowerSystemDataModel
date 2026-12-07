/*
 * © 2021. TU Dortmund University,
 * Institute of Energy Systems, Energy Efficiency and Energy Economics,
 * Research group Distribution grid planning and operation
 */
package edu.ie3.datamodel.io.source.influxdb

import edu.ie3.datamodel.exceptions.NoDataException
import edu.ie3.datamodel.io.connectors.InfluxDbConnector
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
import org.testcontainers.containers.InfluxDBContainer
import org.testcontainers.spock.Testcontainers
import org.testcontainers.utility.DockerImageName
import org.testcontainers.utility.MountableFile
import spock.lang.Shared
import spock.lang.Specification

@Testcontainers
class InfluxDbWeatherSourceCosmoIT extends Specification implements TestContainerHelper {

  @Shared
  InfluxDBContainer influxDbContainer = new InfluxDBContainer(DockerImageName.parse("influxdb").withTag("1.8.10"))
  .withAuthEnabled(false)
  .withDatabase("test_weather")

  @Shared
  InfluxDbWeatherSource source

  def setupSpec() {
    // Copy import file into docker and then import it via influx CLI
    // more information on file format and usage here: https://docs.influxdata.com/influxdb/v1.7/tools/shell/#import-data-from-a-file-with-import
    MountableFile influxWeatherImportFile = getMountableFile("_weather/cosmo/weather.txt")
    influxDbContainer.copyFileToContainer(influxWeatherImportFile, "/home/weather_cosmo.txt")

    Container.ExecResult res = influxDbContainer.execInContainer("influx", "-import", "-path=/home/weather_cosmo.txt", "-precision=ms")
    assert res.stderr.empty

    def connector = new InfluxDbConnector(influxDbContainer.url, "test_weather", "test_scenario")
    def weatherFactory = new CosmoTimeBasedWeatherValueFactory()
    source = new InfluxDbWeatherSource(connector, CosmoWeatherTestData.coordinateSource, weatherFactory)
  }

  def "The test container can establish a valid connection"() {
    when:
    def connector = new InfluxDbConnector(influxDbContainer.url,"test_weather", "test_scenario")

    then:
    connector.isConnectionValid()
  }

  def "An InfluxDbWeatherSource can read and correctly parse a single value for a specific date and coordinate"() {
    given:
    def expectedTimeBasedValue = new TimeBasedValue(CosmoWeatherTestData.TIME_15H, CosmoWeatherTestData.WEATHER_VALUE_193186_15H)

    when:
    def optTimeBasedValue = source.getWeatherByPoint(CosmoWeatherTestData.TIME_15H, CosmoWeatherTestData.COORDINATE_193186)

    then:
    optTimeBasedValue != null
    WeatherSourceTestHelper.equalsIgnoreUUID(optTimeBasedValue, expectedTimeBasedValue)
  }

  def "An InfluxDbWeatherSource can read multiple time series values for multiple coordinates"() {
    given:
    def coordinates = [
      CosmoWeatherTestData.COORDINATE_193186,
      CosmoWeatherTestData.COORDINATE_193187
    ]
    def timeInterval = new ClosedInterval(CosmoWeatherTestData.TIME_16H, CosmoWeatherTestData.TIME_17H)
    def timeseries_193186 = new IndividualTimeSeries(null,
        [
          new TimeBasedValue(CosmoWeatherTestData.TIME_16H, CosmoWeatherTestData.WEATHER_VALUE_193186_16H),
          new TimeBasedValue(CosmoWeatherTestData.TIME_17H, CosmoWeatherTestData.WEATHER_VALUE_193186_17H)
        ]
        as Set<TimeBasedValue>)
    def timeseries_193187 = new IndividualTimeSeries(null,
        [
          new TimeBasedValue(CosmoWeatherTestData.TIME_16H, CosmoWeatherTestData.WEATHER_VALUE_193187_16H)
        ] as Set<TimeBasedValue>)

    when:
    Map<Point, IndividualTimeSeries<WeatherValue>> coordinateToTimeSeries = source.getWeatherByPoint(timeInterval, coordinates)

    then:
    coordinateToTimeSeries.keySet().size() == 2
    WeatherSourceTestHelper.equalsIgnoreUUID(coordinateToTimeSeries.get(CosmoWeatherTestData.COORDINATE_193186), timeseries_193186)
    WeatherSourceTestHelper.equalsIgnoreUUID(coordinateToTimeSeries.get(CosmoWeatherTestData.COORDINATE_193187), timeseries_193187)
  }

  def "An InfluxDbWeatherSource can read all weather data in a given time interval"() {
    given:
    def timeInterval = new ClosedInterval(CosmoWeatherTestData.TIME_15H, CosmoWeatherTestData.TIME_17H)
    def timeseries_193186 = new IndividualTimeSeries(null,
        [
          new TimeBasedValue(CosmoWeatherTestData.TIME_15H, CosmoWeatherTestData.WEATHER_VALUE_193186_15H),
          new TimeBasedValue(CosmoWeatherTestData.TIME_16H, CosmoWeatherTestData.WEATHER_VALUE_193186_16H),
          new TimeBasedValue(CosmoWeatherTestData.TIME_17H, CosmoWeatherTestData.WEATHER_VALUE_193186_17H)
        ] as Set<TimeBasedValue>)
    def timeseries_193187 = new IndividualTimeSeries(null,
        [
          new TimeBasedValue(CosmoWeatherTestData.TIME_15H, CosmoWeatherTestData.WEATHER_VALUE_193187_15H),
          new TimeBasedValue(CosmoWeatherTestData.TIME_16H, CosmoWeatherTestData.WEATHER_VALUE_193187_16H)
        ] as Set<TimeBasedValue>)
    def timeseries_193188 = new IndividualTimeSeries(null,
        [
          new TimeBasedValue(CosmoWeatherTestData.TIME_15H, CosmoWeatherTestData.WEATHER_VALUE_193188_15H)
        ] as Set<TimeBasedValue>)

    when:
    Map<Point, IndividualTimeSeries<WeatherValue>> coordinateToTimeSeries = source.getWeatherByPoint(timeInterval)

    then:
    coordinateToTimeSeries.keySet().size() == 3
    WeatherSourceTestHelper.equalsIgnoreUUID(coordinateToTimeSeries.get(CosmoWeatherTestData.COORDINATE_193186).entries, timeseries_193186.entries)
    WeatherSourceTestHelper.equalsIgnoreUUID(coordinateToTimeSeries.get(CosmoWeatherTestData.COORDINATE_193187).entries, timeseries_193187.entries)
    WeatherSourceTestHelper.equalsIgnoreUUID(coordinateToTimeSeries.get(CosmoWeatherTestData.COORDINATE_193188).entries, timeseries_193188.entries)
  }

  def "An InfluxDbWeatherSource will throw NoDataException when being unable to map a coordinate to its ID"() {
    given:
    def validCoordinate = CosmoWeatherTestData.COORDINATE_193186
    def invalidCoordinate = GeoUtils.buildPoint(7d, 48d)
    def time = CosmoWeatherTestData.TIME_15H
    def timeInterval = new ClosedInterval(CosmoWeatherTestData.TIME_15H, CosmoWeatherTestData.TIME_17H)
    when: "requesting weather for an invalid coordinate at a specific date"
    source.getWeatherByPoint(time, invalidCoordinate)

    then: "NoDataException is thrown"
    def ex1 = thrown(NoDataException)
    ex1.message.contains("No coordinate ID found for the given point")
    ex1.message.contains(invalidCoordinate.toString())

    when: "requesting weather for an invalid coordinate in a time interval"
    source.getWeatherByPoint(timeInterval, invalidCoordinate)

    then: "NoDataException is thrown"
    def ex2 = thrown(NoDataException)
    ex2.message.contains("No coordinate ID found for the given point")
    ex2.message.contains(invalidCoordinate.toString())

    when: "requesting weather for mixed valid and invalid coordinates"
    def result = source.getWeatherByPoint(timeInterval, [
      validCoordinate,
      invalidCoordinate
    ])

    then: "only the valid coordinate's data is returned"
    result.size() == 1
    result.containsKey(validCoordinate)
    !result.containsKey(invalidCoordinate)
  }

  def "A InfluxDbWeatherSource falls back to the last known value when no exact weather data is found at a specific time"() {
    given:
    def futureTime = CosmoWeatherTestData.TIME_17H.plusHours(3)
    def expectedFallback = new TimeBasedValue(CosmoWeatherTestData.TIME_17H, CosmoWeatherTestData.WEATHER_VALUE_193186_17H)

    when:
    def result = source.getWeatherByPoint(futureTime, CosmoWeatherTestData.COORDINATE_193186)

    then:
    result != null
    WeatherSourceTestHelper.equalsIgnoreUUID(result, expectedFallback)
  }

  def "A InfluxDbWeatherSource throws NoDataException when no weather data is found at a specific time and no earlier data is available"() {
    given:
    def timeBeforeAllData = CosmoWeatherTestData.TIME_15H.minusHours(1)

    when:
    source.getWeatherByPoint(timeBeforeAllData, CosmoWeatherTestData.COORDINATE_193186)

    then:
    def ex = thrown(NoDataException)
    ex.message.contains("No weather data found for coordinate")
    ex.message.contains("no earlier data available")
  }

  def "A InfluxDbWeatherSource throws NoDataException when the fallback is beyond the maximum allowed steps"() {
    given:
    def farFutureTime = CosmoWeatherTestData.TIME_17H.plusHours(4)

    when:
    source.getWeatherByPoint(farFutureTime, CosmoWeatherTestData.COORDINATE_193186)

    then:
    def ex = thrown(NoDataException)
    ex.message.contains("No weather data found for coordinate")
    ex.message.contains("exceeds the maximum fallback")
  }

  def "A InfluxDbWeatherSource returns all time keys after a given time key correctly"() {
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

  def "A InfluxDbWeatherSource returns partial results for mixed valid and invalid coordinates"() {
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
