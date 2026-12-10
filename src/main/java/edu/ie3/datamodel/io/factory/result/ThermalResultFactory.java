/*
 * © 2021. TU Dortmund University,
 * Institute of Energy Systems, Energy Efficiency and Energy Economics,
 * Research group Distribution grid planning and operation
*/
package edu.ie3.datamodel.io.factory.result;

import edu.ie3.datamodel.exceptions.FactoryException;
import edu.ie3.datamodel.io.factory.FieldMap;
import edu.ie3.datamodel.models.result.thermal.CylindricalStorageResult;
import edu.ie3.datamodel.models.result.thermal.DomesticHotWaterStorageResult;
import edu.ie3.datamodel.models.result.thermal.ThermalHouseResult;
import edu.ie3.datamodel.models.result.thermal.ThermalUnitResult;
import java.time.ZonedDateTime;
import java.util.UUID;
import squants.Dimensionless;
import squants.Percent;
import squants.energy.Energy;
import squants.energy.MegawattHours;
import squants.energy.Megawatts;
import squants.energy.Power;
import squants.thermal.Celsius;
import squants.thermal.Temperature;

public class ThermalResultFactory<R extends ThermalUnitResult>
    extends ResultEntityFactory<ThermalUnitResult, R> {

  private final Class<R> targetClass;

  public ThermalResultFactory(Class<R> targetClass) {
    super(
        ThermalHouseResult.class,
        CylindricalStorageResult.class,
        DomesticHotWaterStorageResult.class);
    this.targetClass = targetClass;

    isSupportedClass(targetClass);
  }

  @Override
  @SuppressWarnings("unchecked")
  protected R buildModel(FieldMap data, ZonedDateTime time, UUID inputModel) {
    Power qDotQuantity = data.getQuantity(Q_DOT, Megawatts::apply);

    if (targetClass.equals(ThermalHouseResult.class)) {
      Temperature indoorTemperature = data.getQuantity(INDOOR_TEMPERATURE, Celsius::apply);

      return (R) new ThermalHouseResult(time, inputModel, qDotQuantity, indoorTemperature);
    } else if (targetClass.equals(CylindricalStorageResult.class)) {
      Energy energyQuantity = data.getQuantity(ENERGY, MegawattHours::apply);
      Dimensionless fillLevelQuantity = data.getQuantity(FILL_LEVEL, Percent::apply);

      return (R)
          new CylindricalStorageResult(
              time, inputModel, energyQuantity, qDotQuantity, fillLevelQuantity);
    } else if (targetClass.equals(DomesticHotWaterStorageResult.class)) {
      Energy energyQuantity = data.getQuantity(ENERGY, MegawattHours::apply);
      Dimensionless fillLevelQuantity = data.getQuantity(FILL_LEVEL, Percent::apply);

      return (R)
          new DomesticHotWaterStorageResult(
              time, inputModel, energyQuantity, qDotQuantity, fillLevelQuantity);
    } else {
      throw new FactoryException("Cannot process " + targetClass.getSimpleName() + ".class.");
    }
  }
}
