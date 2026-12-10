/*
 * © 2021. TU Dortmund University,
 * Institute of Energy Systems, Energy Efficiency and Energy Economics,
 * Research group Distribution grid planning and operation
*/
package edu.ie3.datamodel.models.result.system;

import edu.ie3.util.quantities.energy.ReactivePower;
import java.time.ZonedDateTime;
import java.util.UUID;
import squants.energy.Power;

/**
 * Represents calculation results of a {@link
 * edu.ie3.datamodel.models.input.system.FixedFeedInInput}
 */
public class FixedFeedInResult extends SystemParticipantResult {

  /**
   * Standard constructor with automatic uuid generation.
   *
   * @param time date and time when the result is produced
   * @param inputModel uuid of the input model that produces the result
   * @param p active power output normally provided in MW
   * @param q reactive power output normally provided in MVAr
   */
  public FixedFeedInResult(ZonedDateTime time, UUID inputModel, Power p, ReactivePower q) {
    super(time, inputModel, p, q);
  }

  @Override
  public String toString() {
    return "FixedFeedInResult{"
        + "time="
        + getTime()
        + ", inputModel="
        + getInputModel()
        + ", p="
        + getP()
        + ", q="
        + getQ()
        + '}';
  }
}
