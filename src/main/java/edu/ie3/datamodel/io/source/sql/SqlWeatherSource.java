/*
 * © 2021. TU Dortmund University,
 * Institute of Energy Systems, Energy Efficiency and Energy Economics,
 * Research group Distribution grid planning and operation
*/
package edu.ie3.datamodel.io.source.sql;

import static edu.ie3.datamodel.io.naming.FieldNamingStrategy.TIME;
import static edu.ie3.datamodel.io.naming.FieldNamingStrategy.WEATHER_COORDINATE_ID;
import static edu.ie3.datamodel.io.source.sql.SqlDataSource.createBaseQueryString;

import edu.ie3.datamodel.exceptions.NoDataException;
import edu.ie3.datamodel.exceptions.SourceException;
import edu.ie3.datamodel.exceptions.ValidationException;
import edu.ie3.datamodel.io.connectors.SqlConnector;
import edu.ie3.datamodel.io.factory.timeseries.TimeBasedWeatherValueFactory;
import edu.ie3.datamodel.io.naming.DatabaseNamingStrategy;
import edu.ie3.datamodel.io.source.IdCoordinateSource;
import edu.ie3.datamodel.io.source.WeatherSource;
import edu.ie3.datamodel.models.timeseries.individual.IndividualTimeSeries;
import edu.ie3.datamodel.models.timeseries.individual.TimeBasedValue;
import edu.ie3.datamodel.models.value.WeatherValue;
import edu.ie3.util.interval.ClosedInterval;
import java.sql.Array;
import java.sql.Timestamp;
import java.time.ZonedDateTime;
import java.util.*;
import org.locationtech.jts.geom.Point;

/** SQL source for weather data */
public class SqlWeatherSource extends WeatherSource {

  private final SqlDataSource dataSource;

  private static final String WHERE = " WHERE ";
  private static final String COORDINATE_AND = "=? AND ";
  private final String tableName;

  /**
   * Queries that are available within this source. Motivation to have them as field value is to
   * avoid creating a new string each time, bc they're always the same.
   */
  private final String queryTimeInterval;

  private final String queryTimeAndCoordinate;
  private final String queryLastBeforeAndCoordinate;
  private final String queryTimeIntervalAndCoordinates;
  private final String queryTimeKeysAfter;
  private final String queryCoordinateIds;
  private final String getQueryTimeKeysAfterAndCoordinate;

  /**
   * Initializes a new SqlWeatherSource
   *
   * @param connector the connector needed for database connection
   * @param idCoordinateSource a coordinate source to map ids to points
   * @param schemaName the database schema to use
   * @param weatherTableName the name of the table containing weather data
   * @param weatherFactory instance of a time based weather value factory
   */
  public SqlWeatherSource(
      SqlConnector connector,
      IdCoordinateSource idCoordinateSource,
      String schemaName,
      String weatherTableName,
      TimeBasedWeatherValueFactory weatherFactory)
      throws SourceException {
    super(idCoordinateSource, weatherFactory);
    String factoryCoordinateFieldName = weatherFactory.getCoordinateIdFieldString();
    this.dataSource = new SqlDataSource(connector, schemaName, new DatabaseNamingStrategy());
    this.tableName = weatherTableName;

    String dbTimeColumnName = dataSource.getDbColumnName(TIME, weatherTableName);
    String dbCoordinateIdColumnName =
        dataSource.getDbColumnName(factoryCoordinateFieldName, weatherTableName);

    // setup queries
    this.queryTimeInterval =
        createQueryStringForTimeInterval(schemaName, weatherTableName, dbTimeColumnName);
    this.queryTimeAndCoordinate =
        createQueryStringForTimeAndCoordinate(
            schemaName, weatherTableName, dbTimeColumnName, dbCoordinateIdColumnName);
    this.queryLastBeforeAndCoordinate =
        createQueryStringForLastBeforeAndCoordinate(
            schemaName, weatherTableName, dbTimeColumnName, dbCoordinateIdColumnName);
    this.queryTimeIntervalAndCoordinates =
        createQueryStringForTimeIntervalAndCoordinates(
            schemaName, weatherTableName, dbTimeColumnName, dbCoordinateIdColumnName);

    this.queryTimeKeysAfter =
        createQueryStringForTimeKeysAfter(schemaName, weatherTableName, dbTimeColumnName);
    this.getQueryTimeKeysAfterAndCoordinate =
        createQueryStringForTimeKeysAfterAndCoordinate(
            schemaName, weatherTableName, dbTimeColumnName, dbCoordinateIdColumnName);
    this.queryCoordinateIds =
        createQueryStringForCoordinateIds(schemaName, weatherTableName, dbCoordinateIdColumnName);

    checkCoordinateCompleteness();
  }

  @Override
  public Collection<Integer> getCoordinateIds() throws SourceException {
    return dataSource
        .executeQuery(queryCoordinateIds)
        .map(fieldMap -> Integer.parseInt(fieldMap.get(WEATHER_COORDINATE_ID)))
        .toList();
  }

  @Override
  public void validate() throws ValidationException {
    validate(getInputClass(), () -> dataSource.getSourceFields(tableName));
  }

  @Override
  public Map<Integer, IndividualTimeSeries<WeatherValue>> getWeather(
      ClosedInterval<ZonedDateTime> timeInterval) throws NoDataException, SourceException {
    List<TimeBasedValue<WeatherValue>> timeBasedValues =
        buildTimeBasedValues(
            weatherFactory,
            dataSource.executeQuery(
                queryTimeInterval,
                ps -> {
                  ps.setTimestamp(1, Timestamp.from(timeInterval.getLower().toInstant()));
                  ps.setTimestamp(2, Timestamp.from(timeInterval.getUpper().toInstant()));
                }));
    if (timeBasedValues.isEmpty()) {
      throw new NoDataException(
          "No weather data found for the given time interval: " + timeInterval);
    }
    return mapWeatherValuesToIds(timeBasedValues);
  }

  @Override
  public Map<Integer, IndividualTimeSeries<WeatherValue>> getWeather(
      ClosedInterval<ZonedDateTime> timeInterval, Collection<Integer> coordinateIds)
      throws SourceException, NoDataException {

    List<TimeBasedValue<WeatherValue>> timeBasedValues =
        buildTimeBasedValues(
            weatherFactory,
            dataSource.executeQuery(
                queryTimeIntervalAndCoordinates,
                ps -> {
                  Array coordinateIdArr =
                      ps.getConnection().createArrayOf("integer", coordinateIds.toArray());
                  ps.setArray(1, coordinateIdArr);
                  ps.setTimestamp(2, Timestamp.from(timeInterval.getLower().toInstant()));
                  ps.setTimestamp(3, Timestamp.from(timeInterval.getUpper().toInstant()));
                }));

    return validateAndWarnMissing(
        mapWeatherValuesToIds(timeBasedValues), coordinateIds, timeInterval);
  }

  @Override
  public TimeBasedValue<WeatherValue> getWeatherByPoint(ZonedDateTime date, Point coordinate)
      throws SourceException, NoDataException {
    int coordinateId = idCoordinateSource.getId(coordinate);

    List<TimeBasedValue<WeatherValue>> timeBasedValues =
        buildTimeBasedValues(
            weatherFactory,
            dataSource.executeQuery(
                queryTimeAndCoordinate,
                ps -> {
                  ps.setInt(1, coordinateId);
                  ps.setTimestamp(2, Timestamp.from(date.toInstant()));
                }));

    if (!timeBasedValues.isEmpty()) {
      if (timeBasedValues.size() > 1)
        log.warn("Retrieved more than one result value, using the first");
      return timeBasedValues.getFirst();
    }

    // Fallback: try the last known value before the requested date (within MAX_FALLBACK_STEPS)
    List<TimeBasedValue<WeatherValue>> fallbackValues =
        buildTimeBasedValues(
            weatherFactory,
            dataSource.executeQuery(
                queryLastBeforeAndCoordinate,
                ps -> {
                  ps.setInt(1, coordinateId);
                  ps.setTimestamp(2, Timestamp.from(date.toInstant()));
                }));

    return applyFallbackOrThrow(date, coordinate, fallbackValues);
  }

  @Override
  public Map<Integer, List<ZonedDateTime>> getTimeKeysAfter(ZonedDateTime time)
      throws SourceException {
    return toTimeKeys(
        dataSource.executeQuery(
            queryTimeKeysAfter, ps -> ps.setTimestamp(1, Timestamp.from(time.toInstant()))),
        weatherFactory);
  }

  @Override
  public List<ZonedDateTime> getTimeKeysAfterByPoint(ZonedDateTime time, Point coordinate)
      throws SourceException {
    int coordinateId = idCoordinateSource.getId(coordinate);

    return dataSource
        .executeQuery(
            getQueryTimeKeysAfterAndCoordinate,
            ps -> {
              ps.setInt(1, coordinateId);
              ps.setTimestamp(2, Timestamp.from(time.toInstant()));
            })
        .map(fieldMap -> weatherFactory.extractTime(fieldMap))
        .sorted()
        .toList();
  }

  // -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-

  /**
   * Creates a base query to retrieve all entities in the given time frame with the following
   * pattern: <br>
   * {@code <base query> WHERE <time column> BETWEEN ? AND ?;}
   *
   * @param schemaName the name of the database schema
   * @param weatherTableName the name of the database table
   * @param timeColumnName the name of the column holding the timestamp info
   * @return the query string
   */
  private static String createQueryStringForTimeInterval(
      String schemaName, String weatherTableName, String timeColumnName) {
    return createBaseQueryString(schemaName, weatherTableName)
        + WHERE
        + timeColumnName
        + " BETWEEN ? AND ?;";
  }

  /**
   * Creates a base query to retrieve all time keys after the given time with the following pattern:
   * <br>
   * {@code <base query> WHERE <time column> > ?;}
   *
   * @param schemaName the name of the database schema
   * @param weatherTableName the name of the database table
   * @param timeColumnName the name of the column holding the timestamp info
   * @return the query string
   */
  /**
   * Creates a query that hands back the distinct coordinate ids the weather data refers to.
   *
   * @param schemaName the name of the database schema
   * @param weatherTableName the name of the table holding the weather data
   * @param coordinateIdColumnName the name of the column holding the coordinate id
   * @return the query string
   */
  private static String createQueryStringForCoordinateIds(
      String schemaName, String weatherTableName, String coordinateIdColumnName) {
    return "SELECT DISTINCT "
        + coordinateIdColumnName
        + " FROM "
        + schemaName
        + "."
        + weatherTableName
        + ";";
  }

  private static String createQueryStringForTimeKeysAfter(
      String schemaName, String weatherTableName, String timeColumnName) {
    return "SELECT coordinate_id, time FROM "
        + schemaName
        + "."
        + weatherTableName
        + WHERE
        + timeColumnName
        + " > ?;";
  }

  /**
   * Creates a basic query to retrieve an entry for the given time and coordinate with the following
   * pattern: <br>
   * {@code <base query> WHERE <coordinate column>=? AND <time column> > ?;}
   *
   * @param schemaName the name of the database schema
   * @param weatherTableName the name of the database table
   * @param timeColumnName the name of the column holding the timestamp info
   * @param coordinateColumnName name of the column holding the coordinate id
   * @return the query string
   */
  private static String createQueryStringForTimeKeysAfterAndCoordinate(
      String schemaName,
      String weatherTableName,
      String timeColumnName,
      String coordinateColumnName) {
    return "SELECT coordinate_id, time FROM "
        + schemaName
        + "."
        + weatherTableName
        + WHERE
        + coordinateColumnName
        + COORDINATE_AND
        + timeColumnName
        + " > ?;";
  }

  /**
   * Creates a basic query to retrieve an entry for the given time and coordinate with the following
   * pattern: <br>
   * {@code <base query> WHERE <coordinate column>=? AND <time column>=?;}
   *
   * @param schemaName the name of the database schema
   * @param weatherTableName the name of the database table
   * @param timeColumnName the name of the column holding the timestamp info
   * @param coordinateColumnName name of the column holding the coordinate id
   * @return the query string
   */
  private String createQueryStringForTimeAndCoordinate(
      String schemaName,
      String weatherTableName,
      String timeColumnName,
      String coordinateColumnName) {
    return createBaseQueryString(schemaName, weatherTableName)
        + WHERE
        + coordinateColumnName
        + COORDINATE_AND
        + timeColumnName
        + "=?;";
  }

  /**
   * Creates a query to retrieve the most recent entry for the given coordinate strictly before the
   * given time with the following pattern: <br>
   * {@code <base query> WHERE <coordinate column>=? AND <time column> < ? ORDER BY <time column>
   * DESC LIMIT 2;}
   *
   * @param schemaName the name of the database schema
   * @param weatherTableName the name of the database table
   * @param timeColumnName the name of the column holding the timestamp info
   * @param coordinateColumnName name of the column holding the coordinate id
   * @return the query string
   */
  private String createQueryStringForLastBeforeAndCoordinate(
      String schemaName,
      String weatherTableName,
      String timeColumnName,
      String coordinateColumnName) {
    return createBaseQueryString(schemaName, weatherTableName)
        + WHERE
        + coordinateColumnName
        + COORDINATE_AND
        + timeColumnName
        + " < ? ORDER BY "
        + timeColumnName
        + " DESC LIMIT 2;";
  }

  /**
   * Creates a basic query to retrieve all entities in the given time frame and coordinates with the
   * following pattern: <br>
   * {@code <base query> WHERE <coordinate column>= ANY (?) AND <time column> BETWEEN ? AND ?;}
   *
   * @param schemaName the name of the database schema
   * @param weatherTableName the name of the database table
   * @param timeColumnName the name of the column holding the timestamp info
   * @param coordinateColumnName name of the column holding the coordinate id
   * @return the query string
   */
  private String createQueryStringForTimeIntervalAndCoordinates(
      String schemaName,
      String weatherTableName,
      String timeColumnName,
      String coordinateColumnName) {
    return createBaseQueryString(schemaName, weatherTableName)
        + WHERE
        + coordinateColumnName
        + "= ANY (?) AND "
        + timeColumnName
        + " BETWEEN ? AND ?;";
  }
}
