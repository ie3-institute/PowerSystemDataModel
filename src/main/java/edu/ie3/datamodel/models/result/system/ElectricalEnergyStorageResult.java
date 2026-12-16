/*
 * © 2021. TU Dortmund University,
 * Institute of Energy Systems, Energy Efficiency and Energy Economics,
 * Research group Distribution grid planning and operation
*/
package edu.ie3.datamodel.models.result.system;

import edu.ie3.datamodel.exceptions.EntityProcessorException;
import edu.ie3.datamodel.io.processor.EntityMap;
import edu.ie3.util.quantities.energy.ReactivePower;
import java.time.ZonedDateTime;
import java.util.Objects;
import java.util.UUID;
import squants.Dimensionless;
import squants.energy.Power;

/** Represents everything, that is capable of storing electric energy */
public abstract class ElectricalEnergyStorageResult extends SystemParticipantResult {

  /** State of Charge (SoC) in % */
  private final Dimensionless soc;

  protected ElectricalEnergyStorageResult(
      ZonedDateTime time, UUID inputModel, Power p, ReactivePower q, Dimensionless soc) {
    super(time, inputModel, p, q);
    this.soc = soc;
  }

  public Dimensionless getSoc() {
    return soc;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (!(o instanceof ElectricalEnergyStorageResult that)) return false;
    if (!super.equals(o)) return false;
    return soc.equals(that.soc);
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), soc);
  }

  @Override
  public String toString() {
    return "ElectricalEnergyStorageResult{"
        + "time="
        + getTime()
        + ", inputModel="
        + getInputModel()
        + ", p="
        + getP()
        + ", q="
        + getQ()
        + "soc="
        + soc
        + '}';
  }

  @Override
  public EntityMap asMap() throws EntityProcessorException {
    return super.asMap().add("soc", soc.toPercent());
  }
}
