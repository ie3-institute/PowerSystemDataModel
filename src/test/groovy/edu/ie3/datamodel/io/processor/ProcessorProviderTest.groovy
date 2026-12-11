/*
 * © 2021. TU Dortmund University,
 * Institute of Energy Systems, Energy Efficiency and Energy Economics,
 * Research group Distribution grid planning and operation
 */
package edu.ie3.datamodel.io.processor

import edu.ie3.datamodel.exceptions.ProcessorProviderException
import edu.ie3.datamodel.io.processor.input.InputEntityProcessor
import edu.ie3.datamodel.io.processor.timeseries.TimeSeriesProcessor
import edu.ie3.datamodel.io.processor.timeseries.TimeSeriesProcessorKey
import edu.ie3.datamodel.io.source.TimeSeriesMappingSource
import edu.ie3.datamodel.models.input.*
import edu.ie3.datamodel.models.input.connector.*
import edu.ie3.datamodel.models.input.connector.type.CableTypeInput
import edu.ie3.datamodel.models.input.connector.type.LineTypeInput
import edu.ie3.datamodel.models.input.connector.type.Transformer2WTypeInput
import edu.ie3.datamodel.models.input.connector.type.Transformer3WTypeInput
import edu.ie3.datamodel.models.input.system.*
import edu.ie3.datamodel.models.input.system.type.*
import edu.ie3.datamodel.models.input.thermal.CylindricalStorageInput
import edu.ie3.datamodel.models.input.thermal.DomesticHotWaterStorageInput
import edu.ie3.datamodel.models.input.thermal.ThermalBusInput
import edu.ie3.datamodel.models.input.thermal.ThermalHouseInput
import edu.ie3.datamodel.models.result.system.PvResult
import edu.ie3.datamodel.models.result.system.WecResult
import edu.ie3.datamodel.models.timeseries.IntValue
import edu.ie3.datamodel.models.timeseries.TimeSeries
import edu.ie3.datamodel.models.timeseries.TimeSeriesEntry
import edu.ie3.datamodel.models.timeseries.individual.IndividualTimeSeries
import edu.ie3.datamodel.models.timeseries.individual.TimeBasedValue
import edu.ie3.datamodel.models.timeseries.repetitive.BdewLoadProfileTimeSeries
import edu.ie3.datamodel.models.timeseries.repetitive.LoadProfileEntry
import edu.ie3.datamodel.models.timeseries.repetitive.RandomLoadProfileTimeSeries
import edu.ie3.datamodel.models.value.*
import edu.ie3.datamodel.models.value.load.BdewLoadValues
import edu.ie3.datamodel.models.value.load.RandomLoadValues
import edu.ie3.datamodel.utils.Try
import edu.ie3.test.common.TimeSeriesTestData
import edu.ie3.util.TimeUtil
import edu.ie3.util.quantities.QuantityUtils
import edu.ie3.util.quantities.energy.ReactivePower
import spock.lang.Specification
import squants.energy.Power

class ProcessorProviderTest extends Specification implements TimeSeriesTestData {

  def "A ProcessorProvider should initialize all known EntityProcessors by default"() {
    given:
    ProcessorProvider provider = new ProcessorProvider()
    List knownEntityProcessors = [
      /* InputEntity */
      OperatorInput,
      TimeSeriesMappingSource.MappingEntry,
      IdCoordinateInput,
      /* - AssetInput */
      NodeInput,
      LineInput,
      SoilType,
      SoilLayer,
      Transformer2WInput,
      Transformer3WInput,
      SwitchInput,
      MeasurementUnitInput,
      ThermalBusInput,
      /* -- SystemParticipantInput */
      AcInput,
      BmInput,
      ChpInput,
      EvInput,
      EvcsInput,
      FixedFeedInInput,
      HpInput,
      LoadInput,
      PvInput,
      StorageInput,
      WecInput,
      EmInput,
      /* -- ThermalUnitInput */
      ThermalHouseInput,
      CylindricalStorageInput,
      DomesticHotWaterStorageInput,
      /* - AssetTypeInput */
      BmTypeInput,
      ChpTypeInput,
      EvTypeInput,
      AcTypeInput,
      HpTypeInput,
      LineTypeInput,
      CableTypeInput,
      CableDeploymentInput,
      Transformer2WTypeInput,
      Transformer3WTypeInput,
      StorageTypeInput,
      WecTypeInput,
    ]
    // currently known processors

    expect:
    provider.registeredClasses.size() == knownEntityProcessors.size()
    provider.registeredClasses.sort() == knownEntityProcessors.sort()
  }

  def "A ProcessorProvider should initialize all known TimeSeriesProcessors by default"() {
    given:
    ProcessorProvider provider = new ProcessorProvider()
    Set expected = [
      new TimeSeriesProcessorKey(IndividualTimeSeries, TimeBasedValue, EnergyPriceValue),
      new TimeSeriesProcessorKey(IndividualTimeSeries, TimeBasedValue, SolarIrradianceValue),
      new TimeSeriesProcessorKey(IndividualTimeSeries, TimeBasedValue, TemperatureValue),
      new TimeSeriesProcessorKey(IndividualTimeSeries, TimeBasedValue, WindValue),
      new TimeSeriesProcessorKey(IndividualTimeSeries, TimeBasedValue, WeatherValue),
      new TimeSeriesProcessorKey(IndividualTimeSeries, TimeBasedValue, HeatDemandValue),
      new TimeSeriesProcessorKey(IndividualTimeSeries, TimeBasedValue, PValue),
      new TimeSeriesProcessorKey(IndividualTimeSeries, TimeBasedValue, HeatAndPValue),
      new TimeSeriesProcessorKey(IndividualTimeSeries, TimeBasedValue, SValue),
      new TimeSeriesProcessorKey(IndividualTimeSeries, TimeBasedValue, HeatAndSValue),
      new TimeSeriesProcessorKey(BdewLoadProfileTimeSeries, LoadProfileEntry, BdewLoadValues, BdewLoadValues.BdewScheme.BDEW1999),
      new TimeSeriesProcessorKey(BdewLoadProfileTimeSeries, LoadProfileEntry, BdewLoadValues, BdewLoadValues.BdewScheme.BDEW2025),
      new TimeSeriesProcessorKey(RandomLoadProfileTimeSeries, LoadProfileEntry, RandomLoadValues)
    ] as Set

    when:
    Set<TimeSeriesProcessorKey> actual = provider.getRegisteredTimeSeriesCombinations()

    then:
    actual == expected
  }

  def "A ProcessorProvider should return the header elements for a entity class known by one of its processors and do nothing otherwise"() {
    given:
    ProcessorProvider provider = new ProcessorProvider([
      new InputEntityProcessor(TimeSeriesMappingSource.MappingEntry)
    ], [:] as Map<TimeSeriesProcessorKey, TimeSeriesProcessor<TimeSeries<TimeSeriesEntry<Value>, Value, Value>, TimeSeriesEntry<Value>, Value, Value>>)

    when:
    String[] headerResults = provider.getHeaderElements(TimeSeriesMappingSource.MappingEntry)

    then:
    headerResults == [
      "asset",
      "timeSeries"
    ] as String[]

    when:
    provider.getHeaderElements(WecResult)

    then:
    ProcessorProviderException exception = thrown(ProcessorProviderException)
    exception.message == "Error during determination of header elements for entity class 'WecResult'."
  }

  def "A ProcessorProvider should return the header elements for a time series key known by one of its processors and do nothing otherwise"() {
    given:
    TimeSeriesProcessorKey availableKey = new TimeSeriesProcessorKey(IndividualTimeSeries, TimeBasedValue, EnergyPriceValue)
    Map<TimeSeriesProcessorKey, TimeSeriesProcessor<TimeSeries<TimeSeriesEntry<Value>, Value, Value>, TimeSeriesEntry<Value>, Value, Value>> timeSeriesProcessors = new HashMap<>()
    timeSeriesProcessors.put(availableKey, new TimeSeriesProcessor<>(IndividualTimeSeries, TimeBasedValue, EnergyPriceValue))
    ProcessorProvider provider = new ProcessorProvider([], timeSeriesProcessors)

    when:
    String[] headerResults = provider.getHeaderElements(availableKey)

    then:
    headerResults == [
      "price",
      "time"
    ] as String[]

    when:
    provider.getHeaderElements(new TimeSeriesProcessorKey(IndividualTimeSeries, TimeBasedValue, IntValue))

    then:
    ProcessorProviderException exception = thrown(ProcessorProviderException)
    exception.message == "Error during determination of header elements for time series combination 'TimeSeriesProcessorKey{timeSeriesClass=class edu.ie3.datamodel.models.timeseries.individual.IndividualTimeSeries, entryClass=class edu.ie3.datamodel.models.timeseries.individual.TimeBasedValue, valueClass=class edu.ie3.datamodel.models.timeseries.IntValue, scheme=Optional.empty}'."
  }

  def "A ProcessorProvider should process an entity known by its underlying processors correctly and do nothing otherwise"() {
    given:
    ProcessorProvider provider = new ProcessorProvider([
      new InputEntityProcessor(TimeSeriesMappingSource.MappingEntry)
    ], [:] as Map<TimeSeriesProcessorKey, TimeSeriesProcessor<TimeSeries<TimeSeriesEntry<Value>, Value, Value>, TimeSeriesEntry<Value>, Value, Value>>)

    Map expectedMap = [
      "asset": "22bea5fc-2cb2-4c61-beb9-b476e0107f52",
      "timeSeries" : "a4bbcb77-b9d0-4b88-92be-b9a14a3e332b"]

    when:
    UUID asset = UUID.fromString("22bea5fc-2cb2-4c61-beb9-b476e0107f52")
    UUID timeSeries = UUID.fromString("a4bbcb77-b9d0-4b88-92be-b9a14a3e332b")
    TimeSeriesMappingSource.MappingEntry entry = new TimeSeriesMappingSource.MappingEntry(asset, timeSeries)

    and:
    Try<Map<String, String>, ProcessorProviderException> result = provider.handleEntity(entry)

    then:
    result.success
    Map<String, String> resultMap = result.data.get()

    resultMap.size() == 2
    resultMap == expectedMap

    when:
    Power p = QuantityUtils.kilowatt(10)
    ReactivePower q = QuantityUtils.kilovar(10)
    Try<Map<String, String>, ProcessorProviderException> entityTry = provider.handleEntity(new WecResult(TimeUtil.withDefaults.toZonedDateTime("2020-01-30T17:26:44Z"), asset, p, q))

    then:
    entityTry.failure
    ProcessorProviderException ex = entityTry.exception.get()
    [
      "Cannot find a suitable processor for provided class with name 'WecResult'. This provider's processors can process: ",
      "MappingEntry"
    ]
    .every { str -> ex.message.contains(str) }
  }

  def "A ProcessorProvider returns an empty Optional, if none of the assigned processors is able to handle a time series"() {
    given:
    TimeSeriesProcessorKey key = new TimeSeriesProcessorKey(IndividualTimeSeries, TimeBasedValue, EnergyPriceValue)
    TimeSeriesProcessor<IndividualTimeSeries, TimeBasedValue, EnergyPriceValue, EnergyPriceValue> processor = new TimeSeriesProcessor<>(IndividualTimeSeries, TimeBasedValue, EnergyPriceValue)
    Map<TimeSeriesProcessorKey, TimeSeriesProcessor> timeSeriesProcessorMap = new HashMap<>()
    timeSeriesProcessorMap.put(key, processor)
    ProcessorProvider provider = new ProcessorProvider([], timeSeriesProcessorMap)

    when:
    provider.handleTimeSeries(individualIntTimeSeries)

    then:
    Exception ex = thrown()
    ex.class == ProcessorProviderException
    ex.message == "Cannot find processor for time series combination 'TimeSeriesProcessorKey{timeSeriesClass=class edu.ie3.datamodel.models.timeseries.individual.IndividualTimeSeries, entryClass=class edu.ie3.datamodel.models.timeseries.individual.TimeBasedValue, valueClass=class edu.ie3.datamodel.models.timeseries.IntValue, scheme=Optional.empty}'. Either your provider is not properly initialized or there is no implementation to process this entity class!)"
  }

  def "A ProcessorProvider handles a time series correctly"() {
    given:
    TimeSeriesProcessorKey key = new TimeSeriesProcessorKey(IndividualTimeSeries, TimeBasedValue, EnergyPriceValue)
    TimeSeriesProcessor<IndividualTimeSeries, TimeBasedValue, EnergyPriceValue, EnergyPriceValue> processor = new TimeSeriesProcessor<>(IndividualTimeSeries, TimeBasedValue, EnergyPriceValue)
    Map<TimeSeriesProcessorKey, TimeSeriesProcessor> timeSeriesProcessorMap = new HashMap<>()
    timeSeriesProcessorMap.put(key, processor)
    ProcessorProvider provider = new ProcessorProvider([], timeSeriesProcessorMap)

    when:
    Set<Map<String, String>> actual = provider.handleTimeSeries(individualEnergyPriceTimeSeries)

    then:
    actual == individualEnergyPriceTimeSeriesProcessed
  }
}
