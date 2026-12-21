/*
 * © 2021. TU Dortmund University,
 * Institute of Energy Systems, Energy Efficiency and Energy Economics,
 * Research group Distribution grid planning and operation
*/
package edu.ie3.datamodel.io.factory.result;

import edu.ie3.datamodel.io.factory.FieldMap;
import edu.ie3.datamodel.models.result.NodeResult;
import java.time.ZonedDateTime;
import java.util.UUID;
import squants.Dimensionless;
import squants.Each;
import squants.space.Angle;
import squants.space.Degrees;

public class NodeResultFactory extends ResultEntityFactory<NodeResult, NodeResult> {

  public NodeResultFactory() {
    super(NodeResult.class);
  }

  @Override
  protected NodeResult buildModel(FieldMap data, ZonedDateTime time, UUID inputModel) {
    Dimensionless vMagValue = data.getQuantity(V_MAG, Each::apply);
    Angle vAngValue = data.getQuantity(V_ANG, Degrees::apply);

    return new NodeResult(time, inputModel, vMagValue, vAngValue);
  }
}
