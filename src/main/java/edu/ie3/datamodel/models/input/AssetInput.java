/*
 * © 2021. TU Dortmund University,
 * Institute of Energy Systems, Energy Efficiency and Energy Economics,
 * Research group Distribution grid planning and operation
*/
package edu.ie3.datamodel.models.input;

import static edu.ie3.datamodel.io.naming.FieldNamingStrategy.ID;
import static edu.ie3.datamodel.io.naming.FieldNamingStrategy.OPERATOR;

import edu.ie3.datamodel.exceptions.EntityProcessorException;
import edu.ie3.datamodel.io.processor.EntityMap;
import edu.ie3.datamodel.models.Operable;
import edu.ie3.datamodel.models.OperationTime;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** Describes a grid asset under the assumption that every asset could be operable */
public abstract class AssetInput extends UniqueInputEntity implements Operable {
  /** Time for which the entity is operated */
  private final OperationTime operationTime;

  /** The operator of this asset */
  private final OperatorInput operator;

  /** Name or ID of the asset */
  private final String id;

  /**
   * Constructor for an asset with timely limited operation and specific operator
   *
   * @param uuid Unique identifier
   * @param id Human-readable identifier
   * @param operator Operator of the asset
   * @param operationTime Operation time limitation
   */
  protected AssetInput(UUID uuid, String id, OperatorInput operator, OperationTime operationTime) {
    super(uuid);
    this.operationTime = operationTime;
    this.operator = operator;
    this.id = id;
  }

  /**
   * Constructor for an asset with timely unlimited operation and unassigned operator
   *
   * @param uuid Unique identifier
   * @param id Human-readable identifier
   */
  protected AssetInput(UUID uuid, String id) {
    this(uuid, id, OperatorInput.NO_OPERATOR_ASSIGNED, OperationTime.notLimited());
  }

  @Override
  public OperationTime getOperationTime() {
    return operationTime;
  }

  @Override
  public OperatorInput getOperator() {
    return operator;
  }

  public String getId() {
    return id;
  }

  public abstract AssetInputCopyBuilder<?> copy();

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (!(o instanceof AssetInput that)) return false;
    if (!super.equals(o)) return false;
    return Objects.equals(operationTime, that.operationTime)
        && Objects.equals(operator, that.operator)
        && Objects.equals(id, that.id);
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), operationTime, operator, id);
  }

  @Override
  public String toString() {
    return "AssetInput{"
        + "uuid="
        + getUuid()
        + ", id="
        + id
        + ", operator="
        + operator.getUuid()
        + ", operationTime="
        + operationTime
        + '}';
  }

  @Override
  public EntityMap asMap() throws EntityProcessorException {
    Optional<OperatorInput> o =
        operator.getId().equals("NO_OPERATOR_ASSIGNED") ? Optional.empty() : Optional.of(operator);
    return super.asMap().add(ID, id).add(OPERATOR, o).add("", operationTime);
  }

  /**
   * Abstract class for all builder that build child entities of abstract class {@link AssetInput}
   *
   * @version 0.1
   * @since 05.06.20
   */
  public abstract static class AssetInputCopyBuilder<B extends AssetInputCopyBuilder<B>>
      extends UniqueInputEntityCopyBuilder<B> {

    private String id;
    private OperatorInput operator;
    private OperationTime operationTime;

    protected AssetInputCopyBuilder(AssetInput entity) {
      super(entity);
      this.id = entity.getId();
      this.operator = entity.getOperator();
      this.operationTime = entity.getOperationTime();
    }

    public B id(String id) {
      this.id = id;
      return thisInstance();
    }

    public B operator(OperatorInput operator) {
      this.operator = operator;
      return thisInstance();
    }

    public B operationTime(OperationTime operationTime) {
      this.operationTime = operationTime;
      return thisInstance();
    }

    protected String getId() {
      return id;
    }

    protected OperatorInput getOperator() {
      return operator;
    }

    protected OperationTime getOperationTime() {
      return operationTime;
    }

    @Override
    public abstract AssetInput build();

    @Override
    protected abstract B thisInstance();
  }
}
