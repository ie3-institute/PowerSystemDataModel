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

  private int lastIndex = 0;
  private final List<String> keys = new ArrayList<>();
  private final List<String> values = new ArrayList<>();

  public EntityMap() {}

  public EntityMap(LinkedHashMap<String, String> data) {
    data.sequencedEntrySet().forEach(e -> put(e.getKey(), e.getValue()));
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
    put(key, String.valueOf(value));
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
    put(key, String.valueOf(value));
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
    put(key, String.valueOf(value));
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
      case Optional<?> opt -> put(key, handleOptional(opt));
      case OperationTime time -> processOperationTime(time).forEach(this::put);
      default -> put(key, processObject(value));
    }
    return this;
  }

  /**
   * Method for adding additional information.
   *
   * <p>Note: The additional information will always appear after all other information.
   *
   * @param additionalInformation to add
   * @return the entity map.
   */
  public EntityMap add(Map<String, String> additionalInformation) {
    TreeMap<String, String> sorted = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
    sorted.putAll(additionalInformation);
    sorted.forEach(this::putAdditional);
    return this;
  }

  /** Returns the header of the file as an array. */
  public String[] getHeader() {
    return keys.toArray(String[]::new);
  }

  /** Returns the values of the file as an array. */
  public String[] getValues() {
    return values.toArray(String[]::new);
  }

  /** Returns the map as a {@link LinkedHashMap}. */
  public LinkedHashMap<String, String> get() {
    LinkedHashMap<String, String> copy = new LinkedHashMap<>();
    int size = keys.size();
    for (int i = 0; i < size; i++) {
      copy.put(keys.get(i), values.get(i));
    }
    return copy;
  }

  // -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
  // helper methods

  /**
   * Adds the additional information to the end of the data.
   *
   * @param key of the data
   * @param value of the data
   */
  private void putAdditional(String key, String value) {
    keys.add(key);
    values.add(String.valueOf(value));
  }

  /**
   * Add the information to the entity map.
   *
   * @param key of the data
   * @param value of the data
   */
  private void put(String key, String value) {
    keys.add(lastIndex, key);
    values.add(lastIndex, String.valueOf(value));
    lastIndex++;
  }

  private static final Set<String> directConversion =
      Set.of("UUID", "Integer", "Double", "String", "DayOfWeek", "Season", "ChargingPointType");

  private static final Set<String> nullable = Set.of("EmInput", "OperatorInput");

  /**
   * Method for handling optional data.
   *
   * @param optional to handle
   * @return the processed string
   * @throws EntityProcessorException - if an error occurs while processing an object
   */
  private String handleOptional(Optional<?> optional) throws EntityProcessorException {
    if (optional.isEmpty()) {
      return "";
    }

    return processObject(optional.get());
  }

  private <O> String processObject(O obj) throws EntityProcessorException {
    String className = obj.getClass().getSimpleName();

    if (nullable.contains(className)) {
      return "";
    }

    if (directConversion.contains(className)) {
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
    res.put(OPERATES_FROM, operationTime.getStartDate().map(this::processZonedDateTime).orElse(""));
    res.put(OPERATES_UNTIL, operationTime.getEndDate().map(this::processZonedDateTime).orElse(""));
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
