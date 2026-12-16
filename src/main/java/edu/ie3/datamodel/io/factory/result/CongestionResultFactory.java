/*
 * © 2024. TU Dortmund University,
 * Institute of Energy Systems, Energy Efficiency and Energy Economics,
 * Research group Distribution grid planning and operation
*/
package edu.ie3.datamodel.io.factory.result;

import edu.ie3.datamodel.exceptions.FactoryException;
import edu.ie3.datamodel.exceptions.ParsingException;
import edu.ie3.datamodel.io.factory.FieldMap;
import edu.ie3.datamodel.models.result.CongestionResult;
import edu.ie3.datamodel.models.result.CongestionResult.InputModelType;
import edu.ie3.datamodel.utils.Try;
import java.time.ZonedDateTime;
import java.util.UUID;
import squants.Dimensionless;
import squants.Percent;

public class CongestionResultFactory
    extends ResultEntityFactory<CongestionResult, CongestionResult> {
  public CongestionResultFactory() {
    super(CongestionResult.class);
  }

  @Override
  protected CongestionResult buildModel(FieldMap data, ZonedDateTime time, UUID inputModel) {
    InputModelType type =
        Try.of(() -> InputModelType.parse(data.getField(TYPE)), ParsingException.class)
            .transformF(FactoryException::new)
            .getOrThrow();

    int subgrid = data.getInt(SUBGRID);
    Dimensionless value = data.getQuantity(VALUE, Percent::apply);
    Dimensionless min = data.getQuantity(MIN, Percent::apply);
    Dimensionless max = data.getQuantity(MAX, Percent::apply);

    return new CongestionResult(time, inputModel, type, subgrid, value, min, max);
  }
}
