/*
 * © 2021. TU Dortmund University,
 * Institute of Energy Systems, Energy Efficiency and Energy Economics,
 * Research group Distribution grid planning and operation
*/
package edu.ie3.datamodel.models.result;

import static edu.ie3.datamodel.io.naming.FieldNamingStrategy.INPUT_MODEL;
import static edu.ie3.datamodel.io.naming.FieldNamingStrategy.TIME;

import edu.ie3.datamodel.exceptions.EntityProcessorException;
import edu.ie3.datamodel.io.processor.EntityMap;
import edu.ie3.datamodel.models.Entity;
import java.time.ZonedDateTime;
import java.util.Objects;
import java.util.UUID;

/** Abstract class to hold all mappings common to all result models */
public abstract class ResultEntity implements Entity {

  /** date and time of the produced result */
  private ZonedDateTime time;

  /** uuid of the input model that produces the result */
  private UUID inputModel;

  /**
   * Standard constructor for a result entity.
   *
   * @param time Date and time when the result is produced.
   * @param inputModel The UUID of the input model that produces the result.
   */
  protected ResultEntity(ZonedDateTime time, UUID inputModel) {
    this.time = time;
    this.inputModel = inputModel;
  }

  public UUID getInputModel() {
    return inputModel;
  }

  public void setInputModel(UUID inputID) {
    inputModel = inputID;
  }

  public ZonedDateTime getTime() {
    return time;
  }

  public void setTime(ZonedDateTime time) {
    this.time = time;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    ResultEntity that = (ResultEntity) o;
    return time.equals(that.time);
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), time);
  }

  @Override
  public String toString() {
    return "ResultEntity{time=" + time + '}';
  }

  /**
   * Method to convert this object into a map.
   *
   * @return an entity map
   * @throws EntityProcessorException - if something went wrong during processing
   */
  public EntityMap asMap() throws EntityProcessorException {
    return new EntityMap().add(TIME, time).add(INPUT_MODEL, inputModel);
  }
}
