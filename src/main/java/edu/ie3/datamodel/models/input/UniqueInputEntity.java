/*
 * © 2021. TU Dortmund University,
 * Institute of Energy Systems, Energy Efficiency and Energy Economics,
 * Research group Distribution grid planning and operation
*/
package edu.ie3.datamodel.models.input;

import edu.ie3.datamodel.exceptions.EntityProcessorException;
import edu.ie3.datamodel.io.processor.EntityMap;
import edu.ie3.datamodel.models.UniqueEntity;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Functionless class to describe that all subclasses are unique input classes */
public abstract class UniqueInputEntity extends UniqueEntity implements InputEntity {

  private final Map<String, String> additionalInformation = new HashMap<>();

  protected UniqueInputEntity(UUID uuid) {
    super(uuid);
  }

  /**
   * Method for adding additional information.
   *
   * @param additionalInformation That were provided by the source
   */
  protected void setAdditionalInformation(Map<String, String> additionalInformation) {
    if (additionalInformation == null) {
      return;
    }
    this.additionalInformation.putAll(additionalInformation);
  }

  @Override
  public Map<String, String> getAdditionalInformation() {
    return Collections.unmodifiableMap(additionalInformation);
  }

  public abstract UniqueInputEntityCopyBuilder<?> copy();

  @Override
  public EntityMap asMap() throws EntityProcessorException {
    return super.asMap().add(additionalInformation);
  }

  public abstract static class UniqueInputEntityCopyBuilder<
          B extends UniqueInputEntityCopyBuilder<B>>
      extends UniqueEntityCopyBuilder<B> {

    private Map<String, String> additionalInformation;

    protected UniqueInputEntityCopyBuilder(UniqueInputEntity entity) {
      super(entity);
      this.additionalInformation = new HashMap<>(entity.getAdditionalInformation());
    }

    public B additionalInformation(Map<String, String> additionalInformation) {
      this.additionalInformation = additionalInformation;
      return thisInstance();
    }

    protected Map<String, String> getAdditionalInformation() {
      return additionalInformation;
    }

    @Override
    public abstract UniqueInputEntity build();
  }
}
