/*
 * © 2021. TU Dortmund University,
 * Institute of Energy Systems, Energy Efficiency and Energy Economics,
 * Research group Distribution grid planning and operation
*/
package edu.ie3.datamodel.models.result.thermal;

import static edu.ie3.datamodel.io.naming.FieldNamingStrategy.ENERGY;

import edu.ie3.datamodel.exceptions.EntityProcessorException;
import edu.ie3.datamodel.io.processor.EntityMap;
import java.time.ZonedDateTime;
import java.util.Objects;
import java.util.UUID;
import squants.energy.Energy;
import squants.energy.Power;

/**
 * Represents calculation results of {@link
 * edu.ie3.datamodel.models.input.thermal.ThermalStorageInput}
 */
public abstract class ThermalStorageResult extends ThermalUnitResult {
  /** Currently stored energy */
  private Energy energy;

  /**
   * Constructs the result with
   *
   * @param time date and time when the result is produced
   * @param inputModel uuid of the input model that produces the result
   * @param energy Currently stored energy
   * @param qDot Heat power flowing into (&gt; 0) or coming from (&lt; 0) the storage
   */
  protected ThermalStorageResult(ZonedDateTime time, UUID inputModel, Energy energy, Power qDot) {
    super(time, inputModel, qDot);
    this.energy = energy;
  }

  public Energy getEnergy() {
    return energy;
  }

  public void setEnergy(Energy energy) {
    this.energy = energy;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    if (!super.equals(o)) return false;
    ThermalStorageResult that = (ThermalStorageResult) o;
    return energy.equals(that.energy);
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), energy);
  }

  @Override
  public String toString() {
    return "ThermalStorageResult{"
        + "time="
        + getTime()
        + ", inputModel="
        + getInputModel()
        + ", qDot="
        + getqDot()
        + ", energy="
        + energy
        + '}';
  }

  @Override
  public EntityMap asMap() throws EntityProcessorException {
    return super.asMap().add(ENERGY, energy.toMegawattHours());
  }
}
