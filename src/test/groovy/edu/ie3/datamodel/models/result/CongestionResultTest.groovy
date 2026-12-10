/*
 * © 2026. TU Dortmund University,
 * Institute of Energy Systems, Energy Efficiency and Energy Economics,
 * Research group Distribution grid planning and operation
 */
package edu.ie3.datamodel.models.result

import edu.ie3.util.quantities.QuantityUtils
import spock.lang.Specification

import java.time.ZonedDateTime

class CongestionResultTest extends Specification {

  def "A CongestionResult can be converted into a map correctly"() {
    given:
    UUID inputModel = UUID.fromString("22bea5fc-2cb2-4c61-beb9-b476e0107f52")

    def validResult = new CongestionResult(
        ZonedDateTime.parse("2020-01-30T17:26:44Z"),
        inputModel,
        CongestionResult.InputModelType.LINE,
        3,
        QuantityUtils.percent(110),
        QuantityUtils.percent(0),
        QuantityUtils.percent(100),
    )

    def expectedResults = [
      inputModel: '22bea5fc-2cb2-4c61-beb9-b476e0107f52',
      max : '100.0',
      min : '0.0',
      subgrid : '3',
      time : '2020-01-30T17:26:44Z',
      type : 'line',
      value : '110.0'
    ]

    when:
    def validProcessedElement = validResult.asMap()

    then:
    validProcessedElement.header == [
      "time",
      "inputModel",
      "subgrid",
      "type",
      "value",
      "min",
      "max"
    ] as String[]
    validProcessedElement.values == [
      '2020-01-30T17:26:44Z',
      '22bea5fc-2cb2-4c61-beb9-b476e0107f52',
      '3',
      'line',
      '110.0',
      '0.0',
      '100.0'
    ] as String[]
    validProcessedElement.get() == expectedResults
  }
}
