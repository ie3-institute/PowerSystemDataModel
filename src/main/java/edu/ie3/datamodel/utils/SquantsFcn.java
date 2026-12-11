/*
 * © 2026. TU Dortmund University,
 * Institute of Energy Systems, Energy Efficiency and Energy Economics,
 * Research group Distribution grid planning and operation
*/
package edu.ie3.datamodel.utils;

import edu.ie3.util.NumericUtils;
import scala.math.Numeric;
import squants.Quantity;

/**
 * Functional interface that simplifies the creation of a {@link Quantity}.
 *
 * @param <Q> type of quantity
 */
@FunctionalInterface
public interface SquantsFcn<Q extends Quantity<Q>> {

  Q apply(double value, Numeric<Object> numeric);

  default Q apply(double value) {
    return apply(value, NumericUtils.Double());
  }
}
