/*
 * © 2021. TU Dortmund University,
 * Institute of Energy Systems, Energy Efficiency and Energy Economics,
 * Research group Distribution grid planning and operation
*/
package edu.ie3.datamodel.models.input;

import static edu.ie3.datamodel.io.naming.FieldNamingStrategy.ID;

import edu.ie3.datamodel.exceptions.EntityProcessorException;
import edu.ie3.datamodel.io.processor.EntityMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/** Describes an operator, that operates assets */
public class OperatorInput extends UniqueInputEntity {

  public static final OperatorInput NO_OPERATOR_ASSIGNED =
      new OperatorInput(UUID.randomUUID(), "NO_OPERATOR_ASSIGNED");

  /** The id (=name) of this operator */
  private final String id;

  /**
   * Constructor for an Operator
   *
   * @param uuid Unique identifier
   * @param id Human-readable identifier
   */
  public OperatorInput(UUID uuid, String id) {
    super(uuid);
    this.id = id;
  }

  /**
   * Constructor for an Operator
   *
   * @param uuid Unique identifier
   * @param id Human readable identifier
   * @param additionalInformation That were provided by the source
   */
  public OperatorInput(UUID uuid, String id, Map<String, String> additionalInformation) {
    super(uuid);
    this.id = id;
    setAdditionalInformation(additionalInformation);
  }

  public String getId() {
    return id;
  }

  public OperatorInputCopyBuilder copy() {
    return new OperatorInputCopyBuilder(this);
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (!(o instanceof OperatorInput that)) return false;
    if (!super.equals(o)) return false;
    return Objects.equals(id, that.id);
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), id);
  }

  @Override
  public String toString() {
    return "OperatorInput{"
        + "uuid="
        + getUuid()
        + ", id='"
        + id
        + '\''
        + ", additionalInformation="
        + getAdditionalInformation()
        + '}';
  }

  @Override
  public EntityMap asMap() throws EntityProcessorException {
    return super.asMap().add(ID, id);
  }

  /**
   * A builder pattern based approach to create copies of {@link OperatorInput} entities with
   * altered field values. For detailed field descriptions refer to java docs of {@link
   * OperatorInput}
   *
   * @version 0.1
   * @since 05.06.20
   */
  public static class OperatorInputCopyBuilder
      extends UniqueInputEntityCopyBuilder<OperatorInputCopyBuilder> {

    private String id;

    private OperatorInputCopyBuilder(OperatorInput entity) {
      super(entity);
      this.id = entity.getId();
    }

    @Override
    public OperatorInput build() {
      return new OperatorInput(getUuid(), id, getAdditionalInformation());
    }

    public OperatorInputCopyBuilder id(String id) {
      this.id = id;
      return thisInstance();
    }

    @Override
    protected OperatorInputCopyBuilder thisInstance() {
      return this;
    }
  }
}
