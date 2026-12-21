/*
 * © 2024. TU Dortmund University,
 * Institute of Energy Systems, Energy Efficiency and Energy Economics,
 * Research group Distribution grid planning and operation
*/
package edu.ie3.datamodel.models.result.thermal;

import static edu.ie3.datamodel.io.naming.FieldNamingStrategy.FILL_LEVEL;

import edu.ie3.datamodel.exceptions.EntityProcessorException;
import edu.ie3.datamodel.io.processor.EntityMap;
import java.time.ZonedDateTime;
import java.util.Objects;
import java.util.UUID;
import squants.Dimensionless;
import squants.energy.Energy;
import squants.energy.Power;

/** Abstract class representing the common results of different types of thermal storages */
public abstract class AbstractThermalStorageResult extends ThermalStorageResult {
  /** Fill level of the storage */
  private Dimensionless fillLevel;

  /**
   * Constructs the result with
   *
   * @param time date and time when the result is produced
   * @param inputModel uuid of the input model that produces the result
   * @param energy Currently stored energy
   * @param qDot Heat power flowing into (&gt; 0) or coming from (&lt; 0) the storage
   * @param fillLevel Fill level of the storage
   */
  protected AbstractThermalStorageResult(
      ZonedDateTime time, UUID inputModel, Energy energy, Power qDot, Dimensionless fillLevel) {
    super(time, inputModel, energy, qDot);
    this.fillLevel = fillLevel;
  }

  public Dimensionless getFillLevel() {
    return fillLevel;
  }

  public void setFillLevel(Dimensionless fillLevel) {
    this.fillLevel = fillLevel;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    if (!super.equals(o)) return false;
    AbstractThermalStorageResult that = (AbstractThermalStorageResult) o;
    return fillLevel.equals(that.fillLevel);
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), fillLevel);
  }

  @Override
  public String toString() {
    return getClass().getSimpleName()
        + "{"
        + "time="
        + getTime()
        + ", inputModel="
        + getInputModel()
        + ", qDot="
        + getqDot()
        + ", energy="
        + getEnergy()
        + ", fillLevel="
        + fillLevel
        + '}';
  }

  @Override
  public EntityMap asMap() throws EntityProcessorException {
    return super.asMap().add(FILL_LEVEL, fillLevel.toPercent());
  }
}
