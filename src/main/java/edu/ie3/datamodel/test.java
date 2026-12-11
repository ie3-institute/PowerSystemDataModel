/*
 * © 2026. TU Dortmund University,
 * Institute of Energy Systems, Energy Efficiency and Energy Economics,
 * Research group Distribution grid planning and operation
*/
package edu.ie3.datamodel;

import edu.ie3.datamodel.exceptions.EntityProcessorException;
import edu.ie3.datamodel.io.processor.ProcessorProvider;
import edu.ie3.datamodel.models.OperationTime;
import edu.ie3.datamodel.models.input.EmInput;
import edu.ie3.datamodel.models.input.OperatorInput;
import java.util.Map;
import java.util.UUID;

public class test {

  public static void main(String[] args) throws EntityProcessorException {
    ProcessorProvider p = new ProcessorProvider();

    var em =
        new EmInput(
            UUID.randomUUID(),
            "id",
            OperatorInput.NO_OPERATOR_ASSIGNED,
            OperationTime.notLimited(),
            "strategy",
            null,
            Map.of("abc", "a"));

    var res = p.handleEntity(em);

    var map = em.asMap();
    res.isSuccess();
  }
}
