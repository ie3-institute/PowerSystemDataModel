/*
 * © 2021. TU Dortmund University,
 * Institute of Energy Systems, Energy Efficiency and Energy Economics,
 * Research group Distribution grid planning and operation
*/
package edu.ie3.datamodel.io.factory.result;

import edu.ie3.datamodel.exceptions.FactoryException;
import edu.ie3.datamodel.io.factory.FieldMap;
import edu.ie3.datamodel.models.result.connector.ConnectorResult;
import edu.ie3.datamodel.models.result.connector.LineResult;
import edu.ie3.datamodel.models.result.connector.Transformer2WResult;
import edu.ie3.datamodel.models.result.connector.Transformer3WResult;
import java.time.ZonedDateTime;
import java.util.UUID;
import squants.electro.Amperes;
import squants.electro.ElectricCurrent;
import squants.space.Angle;
import squants.space.Degrees;

public class ConnectorResultFactory<R extends ConnectorResult>
    extends ResultEntityFactory<ConnectorResult, R> {

  private final Class<R> targetClass;

  public ConnectorResultFactory(Class<R> targetClass) {
    super(LineResult.class, Transformer2WResult.class, Transformer3WResult.class);
    this.targetClass = targetClass;

    isSupportedClass(targetClass);
  }

  @Override
  @SuppressWarnings("unchecked")
  protected R buildModel(FieldMap data, ZonedDateTime time, UUID inputModel) {
    ElectricCurrent iAMag = data.getQuantity(IAMAG, Amperes::apply);
    Angle iAAng = data.getQuantity(IAANG, Degrees::apply);
    ElectricCurrent iBMag = data.getQuantity(IBMAG, Amperes::apply);
    Angle iBAng = data.getQuantity(IBANG, Degrees::apply);

    if (targetClass.equals(LineResult.class))
      return (R) new LineResult(time, inputModel, iAMag, iAAng, iBMag, iBAng);
    else if (targetClass.equals(Transformer2WResult.class)) {
      int tapPos = data.getInt(TAP_POS);

      return (R) new Transformer2WResult(time, inputModel, iAMag, iAAng, iBMag, iBAng, tapPos);
    } else if (targetClass.equals(Transformer3WResult.class)) {
      ElectricCurrent iCMag = data.getQuantity(ICMAG, Amperes::apply);
      Angle iCAng = data.getQuantity(ICANG, Degrees::apply);
      int tapPos = data.getInt(TAP_POS);

      return (R)
          new Transformer3WResult(
              time, inputModel, iAMag, iAAng, iBMag, iBAng, iCMag, iCAng, tapPos);
    } else throw new FactoryException("Cannot process " + targetClass.getSimpleName() + ".class.");
  }
}
