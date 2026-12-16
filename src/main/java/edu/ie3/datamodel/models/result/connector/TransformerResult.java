/*
 * © 2021. TU Dortmund University,
 * Institute of Energy Systems, Energy Efficiency and Energy Economics,
 * Research group Distribution grid planning and operation
*/
package edu.ie3.datamodel.models.result.connector;

import static edu.ie3.datamodel.io.naming.FieldNamingStrategy.TAP_POS;

import edu.ie3.datamodel.exceptions.EntityProcessorException;
import edu.ie3.datamodel.io.processor.EntityMap;
import java.time.ZonedDateTime;
import java.util.Objects;
import java.util.UUID;
import squants.electro.ElectricCurrent;
import squants.space.Angle;

/**
 * Abstract class that adds a tap changer position attribute to the {@link ConnectorResult} which
 * actually creates a transformer representation.
 */
public abstract class TransformerResult extends ConnectorResult {

  /** Current tapping position if a transformer has a tap changer */
  private int tapPos;

  /**
   * Standard constructor with automatic uuid generation.
   *
   * @param time date and time when the result is produced
   * @param inputModel uuid of the input model that produces the result
   * @param iAMag electric current magnitude @ port A, normally provided in Ampere
   * @param iAAng electric current angle @ Port A in degree
   * @param iBMag electric current magnitude @ port B, normally provided in Ampere
   * @param iBAng electric current angle @ Port B in degree
   * @param tapPos the current position of the transformers tap changer
   */
  protected TransformerResult(
      ZonedDateTime time,
      UUID inputModel,
      ElectricCurrent iAMag,
      Angle iAAng,
      ElectricCurrent iBMag,
      Angle iBAng,
      int tapPos) {
    super(time, inputModel, iAMag, iAAng, iBMag, iBAng);
    this.tapPos = tapPos;
  }

  public int getTapPos() {
    return tapPos;
  }

  public void setTapPos(int tapPos) {
    this.tapPos = tapPos;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    if (!super.equals(o)) return false;
    TransformerResult that = (TransformerResult) o;
    return tapPos == that.tapPos;
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), tapPos);
  }

  @Override
  public String toString() {
    return "TransformerResult{"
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
        + tapPos
        + '}';
  }

  @Override
  public EntityMap asMap() throws EntityProcessorException {
    return super.asMap().add(TAP_POS, tapPos);
  }
}
