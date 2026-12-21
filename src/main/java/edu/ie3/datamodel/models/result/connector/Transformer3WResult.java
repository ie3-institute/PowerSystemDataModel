/*
 * © 2021. TU Dortmund University,
 * Institute of Energy Systems, Energy Efficiency and Energy Economics,
 * Research group Distribution grid planning and operation
*/
package edu.ie3.datamodel.models.result.connector;

import static edu.ie3.datamodel.io.naming.FieldNamingStrategy.ICANG;
import static edu.ie3.datamodel.io.naming.FieldNamingStrategy.ICMAG;

import edu.ie3.datamodel.exceptions.EntityProcessorException;
import edu.ie3.datamodel.io.processor.EntityMap;
import java.time.ZonedDateTime;
import java.util.Objects;
import java.util.UUID;
import squants.electro.ElectricCurrent;
import squants.space.Angle;

public class Transformer3WResult extends TransformerResult {

  /** Electric current magnitude @ port C, normally provided in Ampere */
  private ElectricCurrent iCMag;

  /** Electric current angle @ Port C in degree ° */
  private Angle iCAng;

  /**
   * @param time date and time when the result is produced
   * @param inputModel uuid of the input model that produces the result
   * @param iAMag electric current magnitude @ port A, normally provided in Ampere
   * @param iAAng electric current angle @ Port A in degree
   * @param iBMag electric current magnitude @ port B, normally provided in Ampere
   * @param iBAng electric current angle @ Port B in degree
   * @param iCMag electric current magnitude @ port C, normally provided in Ampere
   * @param iCAng electric current angle @ Port C in degree
   * @param tapPos the current position of the transformers tap changer
   */
  public Transformer3WResult(
      ZonedDateTime time,
      UUID inputModel,
      ElectricCurrent iAMag,
      Angle iAAng,
      ElectricCurrent iBMag,
      Angle iBAng,
      ElectricCurrent iCMag,
      Angle iCAng,
      int tapPos) {
    super(time, inputModel, iAMag, iAAng, iBMag, iBAng, tapPos);
    this.iCMag = iCMag;
    this.iCAng = iCAng;
  }

  public ElectricCurrent getiCMag() {
    return iCMag;
  }

  public void setiCMag(ElectricCurrent iCMag) {
    this.iCMag = iCMag;
  }

  public Angle getiCAng() {
    return iCAng;
  }

  public void setiCAng(Angle iCAng) {
    this.iCAng = iCAng;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    if (!super.equals(o)) return false;
    Transformer3WResult that = (Transformer3WResult) o;
    return iCMag.equals(that.iCMag) && iCAng.equals(that.iCAng);
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), iCMag, iCAng);
  }

  @Override
  public String toString() {
    return "Transformer3WResult{"
        + "time="
        + getTime()
        + ", inputModel="
        + getInputModel()
        + ", iAMag="
        + getiAMag()
        + ", iAAng="
        + getiAAng()
        + ", iBMag="
        + getiBMag()
        + ", iBAng="
        + getiBAng()
        + ", tapPos="
        + getTapPos()
        + ", iCMag="
        + iCMag
        + ", iCAng="
        + iCAng
        + '}';
  }

  @Override
  public EntityMap asMap() throws EntityProcessorException {
    return super.asMap().add(ICMAG, iCMag.toAmperes()).add(ICANG, iCAng.toDegrees());
  }
}
