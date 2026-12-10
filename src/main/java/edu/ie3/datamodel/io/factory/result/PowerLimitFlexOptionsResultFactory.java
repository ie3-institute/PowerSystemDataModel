/*
 * © 2022. TU Dortmund University,
 * Institute of Energy Systems, Energy Efficiency and Energy Economics,
 * Research group Distribution grid planning and operation
*/
package edu.ie3.datamodel.io.factory.result;

import edu.ie3.datamodel.io.factory.FieldMap;
import edu.ie3.datamodel.models.result.system.PowerLimitFlexOptionsResult;
import java.time.ZonedDateTime;
import java.util.UUID;
import squants.energy.Megawatts;
import squants.energy.Power;

public class PowerLimitFlexOptionsResultFactory
    extends ResultEntityFactory<PowerLimitFlexOptionsResult, PowerLimitFlexOptionsResult> {

  public PowerLimitFlexOptionsResultFactory() {
    super(PowerLimitFlexOptionsResult.class);
  }

  @Override
  protected PowerLimitFlexOptionsResult buildModel(
      FieldMap data, ZonedDateTime time, UUID inputModel) {
    Power pRef = data.getQuantity(P_REF, Megawatts::apply);
    Power pMin = data.getQuantity(P_MIN, Megawatts::apply);
    Power pMax = data.getQuantity(P_MAX, Megawatts::apply);

    return new PowerLimitFlexOptionsResult(time, inputModel, pRef, pMin, pMax);
  }
}
