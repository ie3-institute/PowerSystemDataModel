/*
 * © 2021. TU Dortmund University,
 * Institute of Energy Systems, Energy Efficiency and Energy Economics,
 * Research group Distribution grid planning and operation
*/
package edu.ie3.datamodel.models.result.connector;

import static edu.ie3.datamodel.io.naming.FieldNamingStrategy.*;

import edu.ie3.datamodel.exceptions.EntityProcessorException;
import edu.ie3.datamodel.io.processor.EntityMap;
import edu.ie3.datamodel.models.result.ResultEntity;
import java.time.ZonedDateTime;
import java.util.Objects;
import java.util.UUID;
import squants.electro.ElectricCurrent;
import squants.space.Angle;

/** Abstract class to hold most 'ElectricCurrent and Angle'-mappings common to all connectors */
public abstract class ConnectorResult extends ResultEntity {

  /** Electric current magnitude @ port A, normally provided in Ampere */
  private ElectricCurrent iAMag;

  /** Electric current angle @ Port A in degree ° */
  private Angle iAAng;

  /** Electric current magnitude @ port B, normally provided in Ampere */
  private ElectricCurrent iBMag;

  /** Electric current angle @ Port B in degree ° */
  private Angle iBAng;

  /**
   * Standard constructor with automatic uuid generation.
   *
   * @param time date and time when the result is produced
   * @param inputModel uuid of the input model that produces the result
   * @param iAMag electric current magnitude @ port A, normally provided in Ampere
   * @param iAAng electric current angle @ Port A in degree
   * @param iBMag electric current magnitude @ port B, normally provided in Ampere
   * @param iBAng electric current angle @ Port B in degree
   */
  protected ConnectorResult(
      ZonedDateTime time,
      UUID inputModel,
      ElectricCurrent iAMag,
      Angle iAAng,
      ElectricCurrent iBMag,
      Angle iBAng) {
    super(time, inputModel);
    this.iAMag = iAMag;
    this.iAAng = iAAng;
    this.iBMag = iBMag;
    this.iBAng = iBAng;
  }

  public ElectricCurrent getiAMag() {
    return iAMag;
  }

  public void setiAMag(ElectricCurrent iAMag) {
    this.iAMag = iAMag;
  }

  public Angle getiAAng() {
    return iAAng;
  }

  public void setiAAng(Angle iAAng) {
    this.iAAng = iAAng;
  }

  public ElectricCurrent getiBMag() {
    return iBMag;
  }

  public void setiBMag(ElectricCurrent iBMag) {
    this.iBMag = iBMag;
  }

  public Angle getiBAng() {
    return iBAng;
  }

  public void setiBAng(Angle iBAng) {
    this.iBAng = iBAng;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    if (!super.equals(o)) return false;
    ConnectorResult that = (ConnectorResult) o;
    return iAMag.equals(that.iAMag)
        && iAAng.equals(that.iAAng)
        && iBMag.equals(that.iBMag)
        && iBAng.equals(that.iBAng);
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), iAMag, iAAng, iBMag, iBAng);
  }

  @Override
  public String toString() {
    return "ConnectorResult{"
        + "time="
        + getTime()
        + ", inputModel="
        + getInputModel()
        + ", iAMag="
        + iAMag
        + ", iAAng="
        + iAAng
        + ", iBMag="
        + iBMag
        + ", iBAng="
        + iBAng
        + '}';
  }

  @Override
  public EntityMap asMap() throws EntityProcessorException {
    return super.asMap()
        .add(IAMAG, iAMag.toAmperes())
        .add(IAANG, iAAng.toDegrees())
        .add(IBMAG, iBMag.toAmperes())
        .add(IBANG, iBAng.toDegrees());
  }
}
