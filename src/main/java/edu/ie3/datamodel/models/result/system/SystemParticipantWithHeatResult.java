/*
 * © 2021. TU Dortmund University,
 * Institute of Energy Systems, Energy Efficiency and Energy Economics,
 * Research group Distribution grid planning and operation
*/
package edu.ie3.datamodel.models.result.system;

import static edu.ie3.datamodel.io.naming.FieldNamingStrategy.Q_DOT;

import edu.ie3.datamodel.exceptions.EntityProcessorException;
import edu.ie3.datamodel.io.processor.EntityMap;
import edu.ie3.util.quantities.energy.ReactivePower;
import java.time.ZonedDateTime;
import java.util.Objects;
import java.util.UUID;
import squants.energy.Power;

/** Abstract class that holds values common to result entities having heat result */
public abstract class SystemParticipantWithHeatResult extends SystemParticipantResult {
  /** The thermal power output normally provided in MW */
  private final Power qDot;

  /**
   * @param time date and time when the result is produced
   * @param inputModel uuid of the input model that produces the result
   * @param p active power output normally provided in MW
   * @param q reactive power output normally provided in MVAr
   * @param qDot thermal power output normally provided in MW
   */
  protected SystemParticipantWithHeatResult(
      ZonedDateTime time, UUID inputModel, Power p, ReactivePower q, Power qDot) {
    super(time, inputModel, p, q);
    this.qDot = qDot;
  }

  /**
   * Thermal power output of the decentralised energy resource asset. Convention: Generated powers
   * are given in negative values.
   *
   * @return Thermal power output in MW.
   */
  public Power getqDot() {
    return qDot;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    if (!super.equals(o)) return false;
    SystemParticipantWithHeatResult that = (SystemParticipantWithHeatResult) o;
    return qDot.equals(that.qDot);
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), qDot);
  }

  @Override
  public String toString() {
    return "SystemParticipantWithHeatResult{"
        + "time="
        + getTime()
        + ", inputModel="
        + getInputModel()
        + ", p="
        + getP()
        + ", q="
        + getQ()
        + ", qDot="
        + getqDot()
        + '}';
  }

  @Override
  public EntityMap asMap() throws EntityProcessorException {
    return super.asMap().add(Q_DOT, qDot.toMegawatts());
  }
}
