/*
 * © 2021. TU Dortmund University,
 * Institute of Energy Systems, Energy Efficiency and Energy Economics,
 * Research group Distribution grid planning and operation
*/
package edu.ie3.datamodel.models.result.system;

import edu.ie3.util.quantities.energy.ReactivePower;
import java.time.ZonedDateTime;
import java.util.UUID;
import squants.Dimensionless;
import squants.energy.Power;

/**
 * Represents calculation results of a {@link edu.ie3.datamodel.models.input.system.StorageInput}
 */
public class StorageResult extends ElectricalEnergyStorageResult {

  /**
   * Standard constructor with automatic uuid generation.
   *
   * @param time date and time when the result is produced
   * @param inputModel uuid of the input model that produces the result
   * @param p active power output normally provided in MW
   * @param q reactive power output normally provided in MVAr
   * @param soc the current state of charge of the storage
   */
  public StorageResult(
      ZonedDateTime time, UUID inputModel, Power p, ReactivePower q, Dimensionless soc) {
    super(time, inputModel, p, q, soc);
  }

  @Override
  public String toString() {
    return "StorageResult{"
        + "time="
        + getTime()
        + ", inputModel="
        + getInputModel()
        + ", p="
        + getP()
        + ", q="
        + getQ()
        + "soc="
        + getSoc()
        + '}';
  }
}
