/*
 * © 2026. TU Dortmund University,
 * Institute of Energy Systems, Energy Efficiency and Energy Economics,
 * Research group Distribution grid planning and operation
 */
package edu.ie3.datamodel.models.result.thermal

import edu.ie3.util.quantities.QuantityUtils
import spock.lang.Specification
import squants.thermal.Temperature

import java.time.ZonedDateTime

class ThermalLineSegmentResultTest extends Specification {

  def "A CylindricalStorageResult can be converted into a map correctly"() {
    given:
    UUID inputModel = UUID.fromString("22bea5fc-2cb2-4c61-beb9-b476e0107f52")
    Temperature lineSegTemp = QuantityUtils.celsius(40)
    Temperature groundTemp = QuantityUtils.celsius(12)

    def validResult = new ThermalLineSegmentResult(ZonedDateTime.parse("2020-01-30T17:26:44Z"), inputModel, lineSegTemp, groundTemp)

    def expectedResults = [
      inputModel : '22bea5fc-2cb2-4c61-beb9-b476e0107f52',
      groundTemperature : '12.0',
      lineSegmentTemperature : '40.0',
      time : '2020-01-30T17:26:44Z']

    when:
    def validProcessedElement = validResult.asMap()

    then:
    validProcessedElement.header == [
      "time",
      "inputModel",
      "lineSegmentTemperature",
      "groundTemperature"
    ] as String[]
    validProcessedElement.values == [
      '2020-01-30T17:26:44Z',
      '22bea5fc-2cb2-4c61-beb9-b476e0107f52',
      '40.0',
      '12.0'
    ] as String[]
    validProcessedElement.get() == expectedResults
  }
}
