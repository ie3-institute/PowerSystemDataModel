/*
 * © 2026. TU Dortmund University,
 * Institute of Energy Systems, Energy Efficiency and Energy Economics,
 * Research group Distribution grid planning and operation
*/
package edu.ie3.datamodel.models.result.thermal;

import static edu.ie3.datamodel.io.naming.FieldNamingStrategy.GROUND_TEMPERATURE;
import static edu.ie3.datamodel.io.naming.FieldNamingStrategy.LINE_SEGMENT_TEMPERATURE;

import edu.ie3.datamodel.exceptions.EntityProcessorException;
import edu.ie3.datamodel.io.processor.EntityMap;
import edu.ie3.datamodel.models.result.ResultEntity;
import java.time.ZonedDateTime;
import java.util.Objects;
import java.util.UUID;
import squants.thermal.Temperature;

/** Represents calculation results of a thermal line segment. */
public class ThermalLineSegmentResult extends ResultEntity {

  /** Temperature of the thermal line segment in standard units. */
  private final Temperature lineSegmentTemperature;

  /** Ground temperature in standard units. */
  private final Temperature groundTemperature;

  /**
   * Creates a new thermal line segment result.
   *
   * @param dateTime the point in time for which the result is valid
   * @param lineSegmentUuid the UUID of the corresponding thermal line segment
   * @param lineSegmentTemperature the temperature of the thermal line segment
   * @param groundTemperature the ground temperature
   */
  public ThermalLineSegmentResult(
      ZonedDateTime dateTime,
      UUID lineSegmentUuid,
      Temperature lineSegmentTemperature,
      Temperature groundTemperature) {
    super(dateTime, lineSegmentUuid);
    this.lineSegmentTemperature = lineSegmentTemperature;
    this.groundTemperature = groundTemperature;
  }

  /**
   * @return the temperature of the thermal line segment in standard units
   */
  public Temperature getLineSegmentTemperature() {
    return lineSegmentTemperature;
  }

  /**
   * @return the ground temperature in standard units
   */
  public Temperature getGroundTemperature() {
    return groundTemperature;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    if (!super.equals(o)) return false;

    ThermalLineSegmentResult that = (ThermalLineSegmentResult) o;

    return Objects.equals(lineSegmentTemperature, that.lineSegmentTemperature)
        && Objects.equals(groundTemperature, that.groundTemperature);
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), lineSegmentTemperature, groundTemperature);
  }

  @Override
  public String toString() {
    return "ThermalLineSegmentResult{"
        + "time="
        + getTime()
        + ", lineSegmentUuid="
        + getInputModel()
        + ", lineSegmentTemperature="
        + lineSegmentTemperature
        + ", groundTemperature="
        + groundTemperature
        + '}';
  }

  @Override
  public EntityMap asMap() throws EntityProcessorException {
    return super.asMap()
        .add(LINE_SEGMENT_TEMPERATURE, lineSegmentTemperature.toCelsiusDegrees())
        .add(GROUND_TEMPERATURE, groundTemperature.toCelsiusDegrees());
  }
}
