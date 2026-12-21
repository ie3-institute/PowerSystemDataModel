/*
 * © 2022. TU Dortmund University,
 * Institute of Energy Systems, Energy Efficiency and Energy Economics,
 * Research group Distribution grid planning and operation
*/
package edu.ie3.datamodel.io.factory.result;

import edu.ie3.datamodel.io.factory.FieldMap;
import edu.ie3.datamodel.models.result.system.EnergyBoundariesFlexOptionsResult;
import java.time.ZonedDateTime;
import java.util.UUID;
import squants.energy.Energy;
import squants.energy.MegawattHours;
import squants.energy.Megawatts;
import squants.energy.Power;

public class EnergyBoundariesFlexOptionsResultFactory
    extends ResultEntityFactory<
        EnergyBoundariesFlexOptionsResult, EnergyBoundariesFlexOptionsResult> {

  public EnergyBoundariesFlexOptionsResultFactory() {
    super(EnergyBoundariesFlexOptionsResult.class);
  }

  @Override
  protected EnergyBoundariesFlexOptionsResult buildModel(
      FieldMap data, ZonedDateTime time, UUID inputModel) {
    Energy eState = data.getQuantity(E_STATE, MegawattHours::apply);
    Energy eMin = data.getQuantity(E_MIN, MegawattHours::apply);
    Energy eMax = data.getQuantity(E_MAX, MegawattHours::apply);
    Power pMin = data.getQuantity(P_MIN, Megawatts::apply);
    Power pMax = data.getQuantity(P_MAX, Megawatts::apply);

    return new EnergyBoundariesFlexOptionsResult(time, inputModel, eState, eMin, eMax, pMin, pMax);
  }
}
