/*
 * © 2021. TU Dortmund University,
 * Institute of Energy Systems, Energy Efficiency and Energy Economics,
 * Research group Distribution grid planning and operation
*/
package edu.ie3.datamodel.io.factory.result;

import edu.ie3.datamodel.exceptions.FactoryException;
import edu.ie3.datamodel.io.factory.FieldMap;
import edu.ie3.datamodel.models.result.system.*;
import edu.ie3.util.quantities.energy.Megavars;
import edu.ie3.util.quantities.energy.ReactivePower;
import java.time.ZonedDateTime;
import java.util.UUID;
import squants.Dimensionless;
import squants.Percent;
import squants.energy.Megawatts;
import squants.energy.Power;

/** Factory class for creating {@link SystemParticipantResult} entities. */
public class SystemParticipantResultFactory<R extends SystemParticipantResult>
    extends ResultEntityFactory<SystemParticipantResult, R> {

  private final Class<R> targetClass;

  public SystemParticipantResultFactory(Class<R> targetClass) {
    super(
        LoadResult.class,
        FixedFeedInResult.class,
        AcResult.class,
        BmResult.class,
        PvResult.class,
        ChpResult.class,
        WecResult.class,
        StorageResult.class,
        EvcsResult.class,
        EvResult.class,
        HpResult.class,
        EmResult.class);
    this.targetClass = targetClass;

    isSupportedClass(targetClass);
  }

  @Override
  protected R buildModel(FieldMap data, ZonedDateTime time, UUID inputModel) {
    Power p = data.getQuantity(POWER, Megawatts::apply);
    ReactivePower q = data.getQuantity(REACTIVE_POWER, Megavars::apply);

    if (SystemParticipantWithHeatResult.class.isAssignableFrom(targetClass)) {
      return buildModelWithHeat(data, time, inputModel, p, q);
    } else if (ElectricalEnergyStorageResult.class.isAssignableFrom(targetClass)) {
      return buildModelWithSoc(data, time, inputModel, p, q);
    } else {
      return buildModel(time, inputModel, p, q);
    }
  }

  @SuppressWarnings("unchecked")
  private R buildModel(ZonedDateTime time, UUID inputModel, Power p, ReactivePower q) {
    if (targetClass.equals(BmResult.class)) {
      return (R) new BmResult(time, inputModel, p, q);
    } else if (targetClass.equals(EmResult.class)) {
      return (R) new EmResult(time, inputModel, p, q);
    } else if (targetClass.equals(EvcsResult.class)) {
      return (R) new EvcsResult(time, inputModel, p, q);
    } else if (targetClass.equals(FixedFeedInResult.class)) {
      return (R) new FixedFeedInResult(time, inputModel, p, q);
    } else if (targetClass.equals(LoadResult.class)) {
      return (R) new LoadResult(time, inputModel, p, q);
    } else if (targetClass.equals(PvResult.class)) {
      return (R) new PvResult(time, inputModel, p, q);
    } else if (targetClass.equals(WecResult.class)) {
      return (R) new WecResult(time, inputModel, p, q);
    } else {
      throw new FactoryException("Cannot process " + targetClass.getSimpleName() + ".class.");
    }
  }

  @SuppressWarnings("unchecked")
  private R buildModelWithHeat(
      FieldMap data, ZonedDateTime time, UUID inputModel, Power p, ReactivePower q) {
    /* The following classes all have a heat component as well */
    Power qDot = data.getQuantity(Q_DOT, Megawatts::apply);

    if (targetClass.equals(ChpResult.class)) {
      return (R) new ChpResult(time, inputModel, p, q, qDot);
    } else if (targetClass.equals(HpResult.class)) {
      return (R) new HpResult(time, inputModel, p, q, qDot);
    } else if (targetClass.equals(AcResult.class)) {
      return (R) new AcResult(time, inputModel, p, q, qDot);
    } else {
      throw new FactoryException("Cannot process " + targetClass.getSimpleName() + ".class.");
    }
  }

  @SuppressWarnings("unchecked")
  private R buildModelWithSoc(
      FieldMap data, ZonedDateTime time, UUID inputModel, Power p, ReactivePower q) {
    /* The following classes all have a soc component as well */
    Dimensionless socQuantity = data.getQuantity(SOC, Percent::apply);

    if (targetClass.equals(EvResult.class)) {
      return (R) new EvResult(time, inputModel, p, q, socQuantity);
    } else if (targetClass.equals(StorageResult.class)) {
      return (R) new StorageResult(time, inputModel, p, q, socQuantity);
    } else {
      throw new FactoryException("Cannot process " + targetClass.getSimpleName() + ".class.");
    }
  }
}
