/*
 * © 2021. TU Dortmund University,
 * Institute of Energy Systems, Energy Efficiency and Energy Economics,
 * Research group Distribution grid planning and operation
*/
package edu.ie3.datamodel.models.result.thermal;

import static edu.ie3.datamodel.io.naming.FieldNamingStrategy.Q_DOT;

import edu.ie3.datamodel.exceptions.EntityProcessorException;
import edu.ie3.datamodel.io.processor.EntityMap;
import edu.ie3.datamodel.models.result.ResultEntity;
import java.time.ZonedDateTime;
import java.util.Objects;
import java.util.UUID;
import squants.energy.Power;

/** Representation of a result with regard to a thermal unit */
public abstract class ThermalUnitResult extends ResultEntity {

  /**
   * Average thermal power flowing into the thermal unit (+: Power flowing into unit, -: Power
   * flowing from unit)
   */
  private Power qDot;

  /**
   * Constructor for the thermal result with
   *
   * @param time The time, the result is related to
   * @param inputModel The input model's UUID, the result is related to
   * @param qDot Average thermal power exchanged with the unit
   */
  protected ThermalUnitResult(ZonedDateTime time, UUID inputModel, Power qDot) {
    super(time, inputModel);
    this.qDot = qDot;
  }

  public Power getqDot() {
    return qDot;
  }

  public void setqDot(Power qDot) {
    this.qDot = qDot;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    if (!super.equals(o)) return false;
    ThermalUnitResult that = (ThermalUnitResult) o;
    return qDot.equals(that.qDot);
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), qDot);
  }

  @Override
  public String toString() {
    return "ThermalUnitResult{"
        + "time="
        + getTime()
        + ", inputModel="
        + getInputModel()
        + ", qDot="
        + qDot
        + '}';
  }

  @Override
  public EntityMap asMap() throws EntityProcessorException {
    return super.asMap().add(Q_DOT, qDot.toMegawatts());
  }
}
