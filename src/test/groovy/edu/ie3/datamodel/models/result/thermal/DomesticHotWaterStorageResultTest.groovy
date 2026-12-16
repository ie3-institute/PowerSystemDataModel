/*
 * © 2026. TU Dortmund University,
 * Institute of Energy Systems, Energy Efficiency and Energy Economics,
 * Research group Distribution grid planning and operation
 */
package edu.ie3.datamodel.models.result.thermal

import edu.ie3.util.quantities.QuantityUtils
import spock.lang.Specification
import squants.Dimensionless
import squants.energy.Energy
import squants.energy.Power

import java.time.ZonedDateTime

class DomesticHotWaterStorageResultTest extends Specification {

  def "A DomesticHotWaterStorageResult can be converted into a map correctly"() {
    given:
    UUID inputModel = UUID.fromString("22bea5fc-2cb2-4c61-beb9-b476e0107f52")
    Power qDot = QuantityUtils.megawatt(2)
    Energy energy = QuantityUtils.megawattHour(3)
    Dimensionless fillLevel = QuantityUtils.percent(20)

    def validResult = new DomesticHotWaterStorageResult(ZonedDateTime.parse("2020-01-30T17:26:44Z"), inputModel, energy, qDot, fillLevel)

    def expectedResults = [
      energy : '3.0',
      fillLevel : '20.0',
      inputModel: '22bea5fc-2cb2-4c61-beb9-b476e0107f52',
      qDot : '2.0',
      time : '2020-01-30T17:26:44Z']

    when:
    def validProcessedElement = validResult.asMap()

    then:
    validProcessedElement.header == [
      "time",
      "inputModel",
      "qDot",
      "energy",
      "fillLevel"
    ] as String[]
    validProcessedElement.values == [
      '2020-01-30T17:26:44Z',
      '22bea5fc-2cb2-4c61-beb9-b476e0107f52',
      '2.0',
      '3.0',
      '20.0'
    ] as String[]
    validProcessedElement.get() == expectedResults
  }
}
