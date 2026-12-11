/*
 * © 2021. TU Dortmund University,
 * Institute of Energy Systems, Energy Efficiency and Energy Economics,
 * Research group Distribution grid planning and operation
*/
package edu.ie3.datamodel.models.result.thermal;

import edu.ie3.datamodel.exceptions.EntityProcessorException;
import edu.ie3.datamodel.io.processor.EntityMap;
import java.time.ZonedDateTime;
import java.util.Objects;
import java.util.UUID;
import squants.energy.Power;
import squants.thermal.Temperature;

/** Represents the results of {@link edu.ie3.datamodel.models.input.thermal.ThermalHouseInput} */
public class ThermalHouseResult extends ThermalSinkResult {
  /** Indoor room temperature of the house */
  private Temperature indoorTemperature;

  /**
   * Standard constructor which includes auto generation of the resulting output models uuid.
   *
   * @param time date and time when the result is produced
   * @param inputModel uuid of the input model that produces the result
   * @param qDot thermal heat demand of the sink
   * @param indoorTemperature Indoor room temperature
   */
  public ThermalHouseResult(
      ZonedDateTime time, UUID inputModel, Power qDot, Temperature indoorTemperature) {
    super(time, inputModel, qDot);
    this.indoorTemperature = indoorTemperature;
  }

  public Temperature getIndoorTemperature() {
    return indoorTemperature;
  }

  public void setIndoorTemperature(Temperature indoorTemperature) {
    this.indoorTemperature = indoorTemperature;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    if (!super.equals(o)) return false;
    ThermalHouseResult that = (ThermalHouseResult) o;
    return indoorTemperature.equals(that.indoorTemperature);
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), indoorTemperature);
  }

  @Override
  public String toString() {
    return "ThermalHouseResult{"
        + "time="
        + getTime()
        + ", inputModel="
        + getInputModel()
        + ", qDot="
        + getqDot()
        + ", indoorTemperature="
        + indoorTemperature
        + '}';
  }

  @Override
  public EntityMap asMap() throws EntityProcessorException {
    return super.asMap().add("indoor_temperature", indoorTemperature.toCelsiusDegrees());
  }
}
