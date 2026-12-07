/*
 * © 2021. TU Dortmund University,
 * Institute of Energy Systems, Energy Efficiency and Energy Economics,
 * Research group Distribution grid planning and operation
*/
package edu.ie3.datamodel.io.source.influxdb;

import static edu.ie3.datamodel.io.naming.FieldNamingStrategy.TIME;

import edu.ie3.datamodel.exceptions.NoDataException;
import edu.ie3.datamodel.exceptions.SourceException;
import edu.ie3.datamodel.exceptions.ValidationException;
import edu.ie3.datamodel.io.connectors.InfluxDbConnector;
import edu.ie3.datamodel.io.factory.FieldMap;
import edu.ie3.datamodel.io.factory.timeseries.TimeBasedWeatherValueData;
import edu.ie3.datamodel.io.factory.timeseries.TimeBasedWeatherValueFactory;
import edu.ie3.datamodel.io.source.IdCoordinateSource;
import edu.ie3.datamodel.io.source.WeatherSource;
import edu.ie3.datamodel.models.timeseries.individual.IndividualTimeSeries;
import edu.ie3.datamodel.models.timeseries.individual.TimeBasedValue;
import edu.ie3.datamodel.models.value.WeatherValue;
import edu.ie3.util.StringUtils;
import edu.ie3.util.interval.ClosedInterval;
import java.time.ZonedDateTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.influxdb.InfluxDB;
import org.influxdb.dto.Query;
import org.influxdb.dto.QueryResult;
import org.locationtech.jts.geom.Point;

/** InfluxDB Source for weather data */
public class InfluxDbWeatherSource extends WeatherSource {
  private static final String BASIC_QUERY_STRING = "Select * from weather";
  private static final String WHERE = " where ";
  private static final String AND = " and ";
  private static final String MEASUREMENT_NAME_WEATHER = "weather";
  private static final String COORDINATE_ID_COLUMN_NAME = "coordinate_id";
  private static final int MILLI_TO_NANO_FACTOR = 1000000;

  private final InfluxDbConnector connector;

  /**
   * Initializes a new InfluxDbWeatherSource
   *
   * @param connector needed for database connection
   * @param idCoordinateSource needed to map coordinates to ID as InfluxDB does not support spatial
   *     types
   * @param weatherValueFactory instance of a time based weather value factory
   */
  public InfluxDbWeatherSource(
      InfluxDbConnector connector,
      IdCoordinateSource idCoordinateSource,
      TimeBasedWeatherValueFactory weatherValueFactory)
      throws SourceException {
    super(idCoordinateSource, weatherValueFactory);
    this.connector = connector;

    checkCoordinateCompleteness();
  }

  @Override
  public void validate() throws ValidationException {
    validate(getInputClass(), connector::getSourceFields);
  }

  @Override
  public Collection<Integer> getCoordinateIds() throws SourceException {
    try (InfluxDB session = connector.getSession()) {
      QueryResult queryResult = session.query(new Query(createQueryStringForCoordinateIds()));

      return toWeatherValues(queryResult)
          .map(timeBasedValue -> timeBasedValue.getValue().getCoordinateId())
          .filter(OptionalInt::isPresent)
          .mapToInt(OptionalInt::getAsInt)
          .distinct()
          .boxed()
          .toList();
    }
  }

  @Override
  public Map<Integer, IndividualTimeSeries<WeatherValue>> getWeather(
      ClosedInterval<ZonedDateTime> timeInterval) throws SourceException, NoDataException {
    try (InfluxDB session = connector.getSession()) {
      String query = createQueryStringForTimeInterval(timeInterval);
      QueryResult queryResult = session.query(new Query(query));
      Set<TimeBasedValue<WeatherValue>> timeBasedValues =
          toWeatherValues(queryResult).collect(Collectors.toSet());
      if (timeBasedValues.isEmpty()) {
        throw new NoDataException(
            "No weather data found for the given time interval: " + timeInterval);
      }
      return mapWeatherValuesToIds(timeBasedValues);
    }
  }

  @Override
  public Map<Integer, IndividualTimeSeries<WeatherValue>> getWeather(
      ClosedInterval<ZonedDateTime> timeInterval, Collection<Integer> coordinateIds)
      throws SourceException, NoDataException {
    Map<Integer, IndividualTimeSeries<WeatherValue>> idToTimeSeries = new HashMap<>();

    try (InfluxDB session = connector.getSession()) {
      for (int coordinateId : coordinateIds) {
        String query = createQueryStringForCoordinateAndTimeInterval(timeInterval, coordinateId);
        QueryResult queryResult = session.query(new Query(query));
        Set<TimeBasedValue<WeatherValue>> timeBasedValues =
            toWeatherValues(queryResult).collect(Collectors.toSet());
        if (!timeBasedValues.isEmpty()) {
          idToTimeSeries.put(coordinateId, new IndividualTimeSeries<>(timeBasedValues));
        }
      }
    }
    return validateAndWarnMissing(idToTimeSeries, coordinateIds, timeInterval);
  }

  @Override
  public TimeBasedValue<WeatherValue> getWeatherByPoint(ZonedDateTime date, Point coordinate)
      throws SourceException, NoDataException {
    int coordinateId = idCoordinateSource.getId(coordinate);

    try (InfluxDB session = connector.getSession()) {
      String query = createQueryStringForCoordinateAndTime(date, coordinateId);
      QueryResult queryResult = session.query(new Query(query));
      Optional<TimeBasedValue<WeatherValue>> result = toWeatherValues(queryResult).findFirst();
      if (result.isPresent()) {
        return result.get();
      }

      // Fallback: try the last known value before the requested date (within MAX_FALLBACK_STEPS)
      String fallbackQuery = createQueryStringForLastBefore(date, coordinateId);
      QueryResult fallbackResult = session.query(new Query(fallbackQuery));
      List<TimeBasedValue<WeatherValue>> fallbackValues =
          toWeatherValues(fallbackResult)
              .sorted((a, b) -> b.getTime().compareTo(a.getTime()))
              .toList();
      return applyFallbackOrThrow(date, coordinate, fallbackValues);
    }
  }

  @Override
  public Map<Integer, List<ZonedDateTime>> getTimeKeysAfter(ZonedDateTime time)
      throws SourceException {
    try (InfluxDB session = connector.getSession()) {
      String query = createQueryStringForTimeKeysAfter(time);
      QueryResult queryResult = session.query(new Query(query));
      Set<TimeBasedValue<WeatherValue>> timeBasedValues =
          toWeatherValues(queryResult).collect(Collectors.toSet());

      return mapWeatherValuesToIds(timeBasedValues).entrySet().stream()
          .collect(
              Collectors.toMap(
                  Map.Entry::getKey,
                  e ->
                      e.getValue().getEntries().stream()
                          .map(TimeBasedValue::getTime)
                          .sorted()
                          .toList()));
    }
  }

  @Override
  public List<ZonedDateTime> getTimeKeysAfterByPoint(ZonedDateTime time, Point coordinate)
      throws SourceException {
    int coordinateId = idCoordinateSource.getId(coordinate);
    try (InfluxDB session = connector.getSession()) {
      String query = createQueryStringForTimeKeysAfterWithCoordinate(time, coordinateId);
      QueryResult queryResult = session.query(new Query(query));

      return toWeatherValues(queryResult).map(TimeBasedValue::getTime).toList();
    }
  }

  /**
   * Return the weather for the given time interval AND coordinate
   *
   * @param timeInterval Queried time interval
   * @param coordinate Queried coordinate
   * @return weather data for the specified time and coordinate
   */
  public IndividualTimeSeries<WeatherValue> getWeatherByPoint(
      ClosedInterval<ZonedDateTime> timeInterval, Point coordinate)
      throws SourceException, NoDataException {
    int coordinateId = idCoordinateSource.getId(coordinate);
    try (InfluxDB session = connector.getSession()) {
      String query = createQueryStringForCoordinateAndTimeInterval(timeInterval, coordinateId);
      QueryResult queryResult = session.query(new Query(query));
      return new IndividualTimeSeries<>(toWeatherValues(queryResult).collect(Collectors.toSet()));
    }
  }

  // -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-

  /**
   * Parses an influxQL QueryResult and then transforms it into a Stream of optional
   * TimeBasedValue&lt;WeatherValue&gt;, with a present Optional value if the transformation was
   * successful and an empty Optional otherwise.
   */
  private Stream<Optional<TimeBasedValue<WeatherValue>>> optTimeBasedValueStream(
      QueryResult queryResult) throws SourceException {
    Map<String, Set<Map<String, String>>> measurementsMap =
        InfluxDbConnector.parseQueryResult(queryResult, MEASUREMENT_NAME_WEATHER);
    final String coordinateIdFieldName = weatherFactory.getCoordinateIdFieldString();

    List<Optional<TimeBasedValue<WeatherValue>>> values = new ArrayList<>();

    for (Map<String, String> fieldToValue :
        measurementsMap.getOrDefault(MEASUREMENT_NAME_WEATHER, Collections.emptySet())) {
      /* The factory expects flat case id's for fields -> Convert the keys */
      Map<String, String> flatCaseFields =
          fieldToValue.entrySet().stream()
              .collect(
                  Collectors.toMap(
                      entry -> StringUtils.snakeCaseToCamelCase(entry.getKey()),
                      Map.Entry::getValue));

      /* Add a random UUID if necessary */
      flatCaseFields.putIfAbsent("uuid", UUID.randomUUID().toString());

      /* Get the corresponding coordinate id from map AND REMOVE THE ENTRY !!! */
      int coordinateId = Integer.parseInt(flatCaseFields.remove(coordinateIdFieldName));
      Point coordinate = idCoordinateSource.getCoordinate(coordinateId);
      values.add(
          weatherFactory
              .get(
                  new TimeBasedWeatherValueData(
                      new FieldMap(flatCaseFields), coordinate, OptionalInt.of(coordinateId)))
              .getData());
    }

    return values.stream();
  }

  private String createQueryStringForCoordinateAndTimeInterval(
      ClosedInterval<ZonedDateTime> timeInterval, int coordinateId) {
    return BASIC_QUERY_STRING
        + WHERE
        + createCoordinateConstraintString(coordinateId)
        + AND
        + createTimeConstraint(timeInterval);
  }

  private String createQueryStringForCoordinateAndTime(ZonedDateTime date, int coordinateId) {
    return BASIC_QUERY_STRING
        + WHERE
        + createCoordinateConstraintString(coordinateId)
        + AND
        + createTimeConstraint(date);
  }

  /**
   * Creates a query that hands back all weather entries, so that the coordinate ids occurring in
   * the data can be collected from them.
   *
   * @return the query string
   */
  private String createQueryStringForCoordinateIds() {
    // this could be more efficient with fetching only the coordinate column
    return BASIC_QUERY_STRING;
  }

  private String createQueryStringForTimeInterval(ClosedInterval<ZonedDateTime> timeInterval) {
    return BASIC_QUERY_STRING + WHERE + createTimeConstraint(timeInterval);
  }

  private String createQueryStringForTimeKeysAfter(ZonedDateTime time) {
    // this could be more efficient with fetching only the coordinate column
    return BASIC_QUERY_STRING + WHERE + createTimeConstraintAfter(time);
  }

  private String createQueryStringForTimeKeysAfterWithCoordinate(
      ZonedDateTime time, int coordinateId) {
    // this could be more efficient with fetching only the coordinate column
    return BASIC_QUERY_STRING
        + WHERE
        + createCoordinateConstraintString(coordinateId)
        + AND
        + createTimeConstraintAfter(time);
  }

  private String createTimeConstraint(ClosedInterval<ZonedDateTime> timeInterval) {
    return TIME
        + " >= "
        + timeInterval.getLower().toInstant().toEpochMilli() * MILLI_TO_NANO_FACTOR
        + AND
        + TIME
        + " <= "
        + timeInterval.getUpper().toInstant().toEpochMilli() * MILLI_TO_NANO_FACTOR;
  }

  private String createQueryStringForLastBefore(ZonedDateTime date, int coordinateId) {
    return BASIC_QUERY_STRING
        + WHERE
        + createCoordinateConstraintString(coordinateId)
        + AND
        + createTimeConstraintBefore(date)
        + " ORDER BY time DESC LIMIT 2";
  }

  private String createTimeConstraint(ZonedDateTime date) {
    return TIME + "=" + date.toInstant().toEpochMilli() * MILLI_TO_NANO_FACTOR;
  }

  private String createTimeConstraintBefore(ZonedDateTime date) {
    return TIME + " < " + date.toInstant().toEpochMilli() * MILLI_TO_NANO_FACTOR;
  }

  private String createTimeConstraintAfter(ZonedDateTime time) {
    return TIME + " > " + time.toInstant().toEpochMilli() * MILLI_TO_NANO_FACTOR;
  }

  private String createCoordinateConstraintString(int coordinateId) {
    return COORDINATE_ID_COLUMN_NAME + "='" + coordinateId + "'";
  }

  private Stream<TimeBasedValue<WeatherValue>> toWeatherValues(QueryResult queryResult)
      throws SourceException {
    return filterEmptyOptionals(optTimeBasedValueStream(queryResult));
  }

  /**
   * Removes empty Optionals
   *
   * @param elements stream to filter
   * @return filtered elements Stream
   */
  protected Stream<TimeBasedValue<WeatherValue>> filterEmptyOptionals(
      Stream<Optional<TimeBasedValue<WeatherValue>>> elements) {
    return elements.flatMap(Optional::stream);
  }
}
