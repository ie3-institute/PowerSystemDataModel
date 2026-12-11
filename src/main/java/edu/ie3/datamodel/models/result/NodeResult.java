/*
 * © 2021. TU Dortmund University,
 * Institute of Energy Systems, Energy Efficiency and Energy Economics,
 * Research group Distribution grid planning and operation
*/
package edu.ie3.datamodel.models.result;

import static edu.ie3.datamodel.io.naming.FieldNamingStrategy.V_ANG;
import static edu.ie3.datamodel.io.naming.FieldNamingStrategy.V_MAG;

import edu.ie3.datamodel.exceptions.EntityProcessorException;
import edu.ie3.datamodel.io.processor.EntityMap;
import java.time.ZonedDateTime;
import java.util.Objects;
import java.util.UUID;
import squants.Dimensionless;
import squants.space.Angle;

/** Represents calculation results of a {@link edu.ie3.datamodel.models.input.NodeInput} */
public class NodeResult extends ResultEntity {

  /** Voltage magnitude @ this node in p.u. */
  private Dimensionless vMag;

  /** Voltage angle @ this node in degree */
  private Angle vAng;

  /**
   * Standard constructor which includes auto generation of the resulting output models uuid.
   *
   * @param time date and time when the result is produced
   * @param inputModel uuid of the input model that produces the result
   * @param vMag voltage magnitude @ this node in p.u.
   * @param vAng voltage angle @ this node in degree
   */
  public NodeResult(ZonedDateTime time, UUID inputModel, Dimensionless vMag, Angle vAng) {
    super(time, inputModel);
    this.vMag = vMag;
    this.vAng = vAng;
  }

  public Dimensionless getvMag() {
    return vMag;
  }

  public void setvMag(Dimensionless vMag) {
    this.vMag = vMag;
  }

  public Angle getvAng() {
    return vAng;
  }

  public void setvAng(Angle vAng) {
    this.vAng = vAng;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    if (!super.equals(o)) return false;
    NodeResult that = (NodeResult) o;
    return vMag.equals(that.vMag) && vAng.equals(that.vAng);
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), vMag, vAng);
  }

  @Override
  public String toString() {
    return "NodeResult{"
        + "time="
        + getTime()
        + ", inputModel="
        + getInputModel()
        + ", vMag="
        + vMag
        + ", vAng="
        + vAng
        + '}';
  }

  @Override
  public EntityMap asMap() throws EntityProcessorException {
    return super.asMap().add(V_MAG, vMag.toEach()).add(V_ANG, vAng.toDegrees());
  }
}
