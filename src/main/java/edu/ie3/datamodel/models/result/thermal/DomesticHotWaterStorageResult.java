/*
 * © 2024. TU Dortmund University,
 * Institute of Energy Systems, Energy Efficiency and Energy Economics,
 * Research group Distribution grid planning and operation
*/
package edu.ie3.datamodel.models.result.thermal;

import java.time.ZonedDateTime;
import java.util.UUID;
import squants.Dimensionless;
import squants.energy.Energy;
import squants.energy.Power;

/** Represents the results of Domestic Hot Water Storage */
public class DomesticHotWaterStorageResult extends AbstractThermalStorageResult {

  public DomesticHotWaterStorageResult(
      ZonedDateTime time, UUID inputModel, Energy energy, Power qDot, Dimensionless fillLevel) {
    super(time, inputModel, energy, qDot, fillLevel);
  }
}
