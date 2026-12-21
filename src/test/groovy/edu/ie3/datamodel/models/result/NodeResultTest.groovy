/*
 * © 2026. TU Dortmund University,
 * Institute of Energy Systems, Energy Efficiency and Energy Economics,
 * Research group Distribution grid planning and operation
 */
package edu.ie3.datamodel.models.result

import edu.ie3.util.quantities.QuantityUtils
import spock.lang.Specification
import squants.Dimensionless
import squants.space.Angle

import java.time.ZonedDateTime

class NodeResultTest extends Specification {

  def "A NodeResult can be converted into a map correctly"() {
    given:
    UUID inputModel = UUID.fromString("22bea5fc-2cb2-4c61-beb9-b476e0107f52")
    Dimensionless vMag = QuantityUtils.pu(0.95)
    Angle vAng = QuantityUtils.degreeGeom(45)

    def validResult = new NodeResult(ZonedDateTime.parse("2020-01-30T17:26:44Z"), inputModel, vMag, vAng)

    def expectedResults = [
      inputModel: '22bea5fc-2cb2-4c61-beb9-b476e0107f52',
      vAng : '45.0',
      vMag : '0.95',
      time : '2020-01-30T17:26:44Z']

    when:
    def validProcessedElement = validResult.asMap()

    then:
    validProcessedElement.header == [
      "time",
      "inputModel",
      "vMag",
      "vAng"
    ] as String[]
    validProcessedElement.values == [
      '2020-01-30T17:26:44Z',
      '22bea5fc-2cb2-4c61-beb9-b476e0107f52',
      '0.95',
      '45.0'
    ] as String[]
    validProcessedElement.get() == expectedResults
  }
}
