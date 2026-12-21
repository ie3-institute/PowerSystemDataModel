/*
 * © 2024. TU Dortmund University,
 * Institute of Energy Systems, Energy Efficiency and Energy Economics,
 * Research group Distribution grid planning and operation
*/
package edu.ie3.datamodel.models;

import edu.ie3.datamodel.exceptions.EntityProcessorException;
import edu.ie3.datamodel.io.processor.EntityMap;

/** Interface for all entities. */
public interface Entity {

  /**
   * Method to convert this object into a map.
   *
   * @return an entity map
   * @throws EntityProcessorException - if something went wrong during processing
   */
  default EntityMap asMap() throws EntityProcessorException {
    return new EntityMap();
  }
}
