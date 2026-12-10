/*
 * © 2021. TU Dortmund University,
 * Institute of Energy Systems, Energy Efficiency and Energy Economics,
 * Research group Distribution grid planning and operation
*/
package edu.ie3.datamodel.models.result.system;

import static edu.ie3.datamodel.io.naming.FieldNamingStrategy.P;
import static edu.ie3.datamodel.io.naming.FieldNamingStrategy.Q;

import edu.ie3.datamodel.exceptions.EntityProcessorException;
import edu.ie3.datamodel.io.processor.EntityMap;
import edu.ie3.datamodel.models.result.ResultEntity;
import edu.ie3.util.quantities.energy.ReactivePower;
import java.time.ZonedDateTime;
import java.util.Objects;
import java.util.UUID;
import squants.energy.Power;

/** Abstract class that holds values common to all other result entities */
public abstract class SystemParticipantResult extends ResultEntity {

  /** active power output normally provided in MW */
  private Power p;

  /** reactive power output normally provided in MVAr */
  private ReactivePower q;

  /**
   * @param time date and time when the result is produced
   * @param inputModel uuid of the input model that produces the result
   * @param p active power output normally provided in MW
   * @param q reactive power output normally provided in MVAr
   */
  protected SystemParticipantResult(ZonedDateTime time, UUID inputModel, Power p, ReactivePower q) {
    super(time, inputModel);
    this.p = p;
    this.q = q;
  }

  /**
   * Active power output of the decentralised energy resource asset. Convention: Generated powers
   * are given in negative values.
   *
   * @return Active power output in MW.
   */
  public Power getP() {
    return p;
  }

  public void setP(Power p) {
    this.p = p;
  }

  /**
   * Reactive power output of the decentralised energy resource asset. Convention: Generated powers
   * are given in negative values.
   *
   * @return Reactive power output in MVAr.
   */
  public ReactivePower getQ() {
    return q;
  }

  public void setQ(ReactivePower q) {
    this.q = q;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    if (!super.equals(o)) return false;
    SystemParticipantResult that = (SystemParticipantResult) o;
    return p.equals(that.p) && q.equals(that.q);
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), p, q);
  }

  @Override
  public String toString() {
    return "SystemParticipantResult{"
        + "time="
        + getTime()
        + ", inputModel="
        + getInputModel()
        + ", p="
        + p
        + ", q="
        + q
        + '}';
  }

  @Override
  public EntityMap asMap() throws EntityProcessorException {
    return super.asMap().add(P, p.toMegawatts()).add(Q, q.toMegavars());
  }
}
