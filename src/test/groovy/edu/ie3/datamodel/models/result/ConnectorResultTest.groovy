/*
 * © 2026. TU Dortmund University,
 * Institute of Energy Systems, Energy Efficiency and Energy Economics,
 * Research group Distribution grid planning and operation
 */
package edu.ie3.datamodel.models.result

import edu.ie3.datamodel.models.result.connector.LineResult
import edu.ie3.datamodel.models.result.connector.SwitchResult
import edu.ie3.datamodel.models.result.connector.Transformer2WResult
import edu.ie3.datamodel.models.result.connector.Transformer3WResult
import edu.ie3.util.quantities.QuantityUtils
import spock.lang.Shared
import spock.lang.Specification
import squants.electro.ElectricCurrent
import squants.space.Angle

import java.time.ZonedDateTime

class ConnectorResultTest extends Specification {

  @Shared
  UUID inputModel = UUID.fromString("22bea5fc-2cb2-4c61-beb9-b476e0107f52")
  @Shared
  ElectricCurrent iAMag = QuantityUtils.ampere(100)
  @Shared
  Angle iAAng = QuantityUtils.degreeGeom(45)
  @Shared
  ElectricCurrent iBMag = QuantityUtils.ampere(150)
  @Shared
  Angle iBAng = QuantityUtils.degreeGeom(30)
  @Shared
  int tapPos = 5

  def "A LineResult can be converted into a map correctly"() {
    given:
    def validResult = new LineResult(ZonedDateTime.parse("2020-01-30T17:26:44Z"), inputModel, iAMag, iAAng, iBMag, iBAng)

    def expectedResults = [
      inputModel: '22bea5fc-2cb2-4c61-beb9-b476e0107f52',
      iAMag : '100.0',
      iAAng : '45.0',
      iBMag : '150.0',
      iBAng : '30.0',
      time : '2020-01-30T17:26:44Z']

    when:
    def validProcessedElement = validResult.asMap()

    then:
    validProcessedElement.header == [
      "time",
      "inputModel",
      "iAMag",
      "iAAng",
      "iBMag",
      "iBAng"
    ] as String[]
    validProcessedElement.values == [
      '2020-01-30T17:26:44Z',
      '22bea5fc-2cb2-4c61-beb9-b476e0107f52',
      '100.0',
      '45.0',
      '150.0',
      '30.0'
    ] as String[]
    validProcessedElement.get() == expectedResults
  }

  def "A SwitchResult can be converted into a map correctly"() {
    given:
    def validResult = new SwitchResult(ZonedDateTime.parse("2020-01-30T17:26:44Z"), inputModel, true)

    def expectedResults = [
      inputModel: '22bea5fc-2cb2-4c61-beb9-b476e0107f52',
      closed : 'true',
      time : '2020-01-30T17:26:44Z']

    when:
    def validProcessedElement = validResult.asMap()

    then:
    validProcessedElement.header == [
      "time",
      "inputModel",
      "closed"
    ] as String[]
    validProcessedElement.values == [
      '2020-01-30T17:26:44Z',
      '22bea5fc-2cb2-4c61-beb9-b476e0107f52',
      'true'
    ] as String[]
    validProcessedElement.get() == expectedResults
  }

  def "A Transformer2WResult can be converted into a map correctly"() {
    given:
    def validResult = new Transformer2WResult(ZonedDateTime.parse("2020-01-30T17:26:44Z"), inputModel, iAMag, iAAng, iBMag, iBAng, tapPos)

    def expectedResults = [
      inputModel: '22bea5fc-2cb2-4c61-beb9-b476e0107f52',
      iAMag : '100.0',
      iAAng : '45.0',
      iBMag : '150.0',
      iBAng : '30.0',
      tapPos : '5',
      time : '2020-01-30T17:26:44Z']

    when:
    def validProcessedElement = validResult.asMap()

    then:
    validProcessedElement.header == [
      "time",
      "inputModel",
      "iAMag",
      "iAAng",
      "iBMag",
      "iBAng",
      "tapPos"
    ] as String[]
    validProcessedElement.values == [
      '2020-01-30T17:26:44Z',
      '22bea5fc-2cb2-4c61-beb9-b476e0107f52',
      '100.0',
      '45.0',
      '150.0',
      '30.0',
      '5'
    ] as String[]
    validProcessedElement.get() == expectedResults
  }

  def "A Transformer3WResult can be converted into a map correctly"() {
    given:
    ElectricCurrent iCMag = QuantityUtils.ampere(300)
    Angle iCAng = QuantityUtils.degreeGeom(70)

    def validResult = new Transformer3WResult(ZonedDateTime.parse("2020-01-30T17:26:44Z"), inputModel, iAMag, iAAng, iBMag, iBAng, iCMag, iCAng, tapPos)

    def expectedResults = [
      inputModel: '22bea5fc-2cb2-4c61-beb9-b476e0107f52',
      iAMag : '100.0',
      iAAng : '45.0',
      iBMag : '150.0',
      iBAng : '30.0',
      iCMag : '300.0',
      iCAng : '70.0',
      tapPos : '5',
      time : '2020-01-30T17:26:44Z']

    when:
    def validProcessedElement = validResult.asMap()

    then:
    validProcessedElement.header == [
      "time",
      "inputModel",
      "iAMag",
      "iAAng",
      "iBMag",
      "iBAng",
      "tapPos",
      "iCMag",
      "iCAng"
    ] as String[]
    validProcessedElement.values == [
      '2020-01-30T17:26:44Z',
      '22bea5fc-2cb2-4c61-beb9-b476e0107f52',
      '100.0',
      '45.0',
      '150.0',
      '30.0',
      '5',
      '300.0',
      '70.0'
    ] as String[]
    validProcessedElement.get() == expectedResults
  }
}
