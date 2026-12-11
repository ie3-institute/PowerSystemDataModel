/*
 * © 2026. TU Dortmund University,
 * Institute of Energy Systems, Energy Efficiency and Energy Economics,
 * Research group Distribution grid planning and operation
*/
package edu.ie3.datamodel.io.processor;

import static edu.ie3.datamodel.io.naming.FieldNamingStrategy.OPERATES_FROM;
import static edu.ie3.datamodel.io.naming.FieldNamingStrategy.OPERATES_UNTIL;

import edu.ie3.datamodel.exceptions.EntityProcessorException;
import edu.ie3.datamodel.models.OperationTime;
import edu.ie3.util.TimeUtil;
import java.time.ZonedDateTime;
import java.util.*;
import tech.units.indriya.ComparableQuantity;

/**
 * Container class that contains a fields to attributes map that can be used to convert an {@link
 * edu.ie3.datamodel.models.Entity} into a map.
 */
public class EntityMap {

  private final LinkedHashMap<String, String> map = new LinkedHashMap<>();

  public EntityMap() {}

  public EntityMap(LinkedHashMap<String, String> data) {
    data.sequencedEntrySet().forEach(e -> map.put(e.getKey(), e.getValue()));
  }

  /**
   * Method for adding an integer value to the map.
   *
   * <p>Note: This method prevents auto-boxing operations.
   *
   * @param key the field name
   * @param value the value of the field
   * @return the entity map.
   */
  public EntityMap add(String key, int value) {
    map.put(key, String.valueOf(value));
    return this;
  }

  /**
   * Method for adding a double value to the map.
   *
   * <p>Note: This method prevents auto-boxing operations.
   *
   * @param key the field name
   * @param value the value of the field
   * @return the entity map.
   */
  public EntityMap add(String key, double value) {
    map.put(key, String.valueOf(value));
    return this;
  }

  /**
   * Method for adding a boolean value to the map.
   *
   * <p>Note: This method prevents auto-boxing operations.
   *
   * @param key the field name
   * @param value the value of the field
   * @return the entity map.
   */
  public EntityMap add(String key, boolean value) {
    map.put(key, String.valueOf(value));
    return this;
  }

  /**
   * Method for adding a value to the map.
   *
   * @param key the field name
   * @param value the value of the field
   * @return the entity map.
   */
  public EntityMap add(String key, Object value) throws EntityProcessorException {
    switch (value) {
      case OperationTime time -> map.putAll(processOperationTime(time));
      default -> map.put(key, processObject(value));
    }
    return this;
  }

  /** Returns the header of the file as an array. */
  public String[] getHeader() {
    return map.sequencedKeySet().toArray(String[]::new);
  }

  /** Returns the values of the file as an array. */
  public String[] getValues() {
    return map.sequencedValues().toArray(String[]::new);
  }

  /** Returns the map as a {@link LinkedHashMap}. */
  public LinkedHashMap<String, String> get() {
    return new LinkedHashMap<>(map);
  }

  // -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
  // helper methods

  private static final Set<String> directConversion =
      Set.of("UUID", "Integer", "Double", "String", "DayOfWeek", "Season", "ChargingPointType");

  private <O> String processObject(O obj) throws EntityProcessorException {
    if (directConversion.contains(obj.getClass().getSimpleName())) {
      return obj.toString();
    }

    return switch (obj) {
      case UUID uuid -> uuid.toString();
      case ZonedDateTime time -> processZonedDateTime(time);
      case ComparableQuantity<?> quantity -> Double.toString(quantity.getValue().doubleValue());
      case null, default ->
          throw new EntityProcessorException("Unable to process value for object '" + obj + "'.");
    };
  }

  /**
   * Handling of elements of type {@link OperationTime}
   *
   * @param operationTime the operation time that should be processed
   * @return the resulting string of a OperationTime attribute value for the provided field or an
   *     empty string when an invalid field name is provided
   */
  private Map<String, String> processOperationTime(OperationTime operationTime) {
    Map<String, String> res = new HashMap<>();
    operationTime.getStartDate().ifPresent(s -> res.put(OPERATES_FROM, processZonedDateTime(s)));
    operationTime.getEndDate().ifPresent(e -> res.put(OPERATES_UNTIL, processZonedDateTime(e)));
    return res;
  }

  /**
   * Standard method to process a ZonedDateTime to a String based on a method return object NOTE:
   * this method does NOT check if the provided object is of type ZonedDateTime. This has to be done
   * manually BEFORE calling this method!
   *
   * @param zonedDateTime representation of the ZonedDateTime
   * @return ISO 8601 conform string representation of the ZonedDateTime
   */
  private String processZonedDateTime(ZonedDateTime zonedDateTime) {
    return TimeUtil.withDefaults.toString(zonedDateTime);
  }
}
