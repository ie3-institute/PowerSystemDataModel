/*
 * © 2026. TU Dortmund University,
 * Institute of Energy Systems, Energy Efficiency and Energy Economics,
 * Research group Distribution grid planning and operation
 */
package edu.ie3.datamodel.models.result.system

import edu.ie3.util.quantities.QuantityUtils
import edu.ie3.util.quantities.energy.ReactivePower
import spock.lang.Shared
import spock.lang.Specification
import squants.Dimensionless
import squants.energy.Power

import java.time.ZonedDateTime

class SystemParticipantResultTest extends Specification {

  @Shared
  UUID inputModel = UUID.fromString("22bea5fc-2cb2-4c61-beb9-b476e0107f52")
  @Shared
  Power p = QuantityUtils.kilowatt(10)
  @Shared
  ReactivePower q = QuantityUtils.kilovar(9.0)
  @Shared
  Power qDot = QuantityUtils.megawatt(1)
  @Shared
  Dimensionless soc = QuantityUtils.percent(50)

  def "A SystemParticipantResult can be converted into a map correctly"() {
    given:
    def validResult = validSystemParticipantResult

    def expectedResults = [
      inputModel: '22bea5fc-2cb2-4c61-beb9-b476e0107f52',
      p : '0.01',
      q : '0.009',
      time : '2020-01-30T17:26:44Z']

    when:
    def validProcessedElement = validResult.asMap()

    then:
    validProcessedElement.header == [
      "time",
      "inputModel",
      "p",
      "q"
    ] as String[]
    validProcessedElement.values == [
      '2020-01-30T17:26:44Z',
      '22bea5fc-2cb2-4c61-beb9-b476e0107f52',
      '0.01',
      '0.009'
    ] as String[]
    validProcessedElement.get() == expectedResults

    where:
    modelClass | validSystemParticipantResult
    LoadResult | new LoadResult(ZonedDateTime.parse("2020-01-30T17:26:44Z"), inputModel, p, q)
    FixedFeedInResult | new FixedFeedInResult(ZonedDateTime.parse("2020-01-30T17:26:44Z"), inputModel, p, q)
    BmResult | new BmResult(ZonedDateTime.parse("2020-01-30T17:26:44Z"), inputModel, p, q)
    PvResult | new PvResult(ZonedDateTime.parse("2020-01-30T17:26:44Z"), inputModel, p, q)
    EvcsResult | new EvcsResult(ZonedDateTime.parse("2020-01-30T17:26:44Z"), inputModel, p, q)
    WecResult | new WecResult(ZonedDateTime.parse("2020-01-30T17:26:44Z"), inputModel, p, q)
    EmResult | new EmResult(ZonedDateTime.parse("2020-01-30T17:26:44Z"), inputModel, p, q)
  }

  def "A SystemParticipantWithHeatResult can be converted into a map correctly"() {
    given:
    def validResult = validSystemParticipantResult

    def expectedResults = [
      inputModel: '22bea5fc-2cb2-4c61-beb9-b476e0107f52',
      p : '0.01',
      q : '0.009',
      time : '2020-01-30T17:26:44Z',
      qDot : '1.0']

    when:
    def validProcessedElement = validResult.asMap()

    then:
    validProcessedElement.header == [
      "time",
      "inputModel",
      "p",
      "q",
      "qDot"
    ] as String[]
    validProcessedElement.values == [
      '2020-01-30T17:26:44Z',
      '22bea5fc-2cb2-4c61-beb9-b476e0107f52',
      '0.01',
      '0.009',
      '1.0'
    ] as String[]
    validProcessedElement.get() == expectedResults

    where:
    modelClass | validSystemParticipantResult
    ChpResult | new ChpResult(ZonedDateTime.parse("2020-01-30T17:26:44Z"), inputModel, p, q, qDot)
    HpResult | new HpResult(ZonedDateTime.parse("2020-01-30T17:26:44Z"), inputModel, p, q, qDot)
    AcResult | new AcResult(ZonedDateTime.parse("2020-01-30T17:26:44Z"), inputModel, p, q, qDot)
  }

  def "A ElectricalEnergyStorageResult can be converted into a map correctly"() {
    given:
    def validResult = validSystemParticipantResult

    def expectedResults = [
      inputModel: '22bea5fc-2cb2-4c61-beb9-b476e0107f52',
      p : '0.01',
      q : '0.009',
      time : '2020-01-30T17:26:44Z',
      soc : '50.0']

    when:
    def validProcessedElement = validResult.asMap()

    then:
    validProcessedElement.header == [
      "time",
      "inputModel",
      "p",
      "q",
      "soc"
    ] as String[]
    validProcessedElement.values == [
      '2020-01-30T17:26:44Z',
      '22bea5fc-2cb2-4c61-beb9-b476e0107f52',
      '0.01',
      '0.009',
      '50.0'
    ] as String[]
    validProcessedElement.get() == expectedResults

    where:
    modelClass | validSystemParticipantResult
    EvResult | new EvResult(ZonedDateTime.parse("2020-01-30T17:26:44Z"), inputModel, p, q, soc)
    StorageResult | new StorageResult(ZonedDateTime.parse("2020-01-30T17:26:44Z"), inputModel, p, q, soc)
  }
}
