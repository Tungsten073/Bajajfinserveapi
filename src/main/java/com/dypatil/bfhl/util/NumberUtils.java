package com.dypatil.bfhl.util;

import java.math.BigDecimal;

/**
 * @deprecated Use {@link NumericUtils} instead.
 *             This class delegates to NumericUtils and will be removed in a future version.
 */
@Deprecated(since = "1.1.0", forRemoval = true)
public final class NumberUtils {

    private NumberUtils() {}

    /** @deprecated Use {@link NumericUtils#isOdd(BigDecimal)} */
    @Deprecated public static boolean isOdd(BigDecimal v)         { return NumericUtils.isOdd(v); }
    /** @deprecated Use {@link NumericUtils#isEven(BigDecimal)} */
    @Deprecated public static boolean isEven(BigDecimal v)        { return NumericUtils.isEven(v); }
    /** @deprecated Use {@link NumericUtils#isWholeNumber(BigDecimal)} */
    @Deprecated public static boolean isWholeNumber(BigDecimal v)  { return NumericUtils.isWholeNumber(v); }
    /** @deprecated Use {@link NumericUtils#safeParse(String)} */
    @Deprecated public static BigDecimal safeParse(String s)       { return NumericUtils.safeParse(s); }
}
