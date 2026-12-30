package com.hcl.fees;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Calculates overdue library / late-return fees based on days overdue and member tier.
 * Rules:
 * - 0 days: $0.00
 * - 1..5 days: $1.00 / day
 * - 6..15 days: $5.00 + $2.00 / day over 5
 * - >15 days: $25.00 + $5.00 / day over 15 (capped at $100.00 before tier discount)
 * - PREMIUM tier receives a 50% discount on calculated fees.
 */
public class FeeCalculator {

    public enum MemberTier {
        STANDARD,
        PREMIUM
    }

    private static final BigDecimal MAX_BASE_FEE = new BigDecimal("100.00");

    public BigDecimal calculateFee(int overdueDays, MemberTier tier) {
        if (overdueDays < 0) {
            throw new IllegalArgumentException("overdueDays must not be negative: " + overdueDays);
        }
        if (tier == null) {
            throw new IllegalArgumentException("tier must not be null");
        }
        if (overdueDays == 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        BigDecimal baseFee;
        if (overdueDays <= 5) {
            baseFee = BigDecimal.valueOf(overdueDays);
        } else if (overdueDays <= 15) {
            baseFee = BigDecimal.valueOf(5 + (overdueDays - 5) * 2L);
        } else {
            baseFee = BigDecimal.valueOf(25 + (overdueDays - 15) * 5L);
            if (baseFee.compareTo(MAX_BASE_FEE) > 0) {
                baseFee = MAX_BASE_FEE;
            }
        }

        if (tier == MemberTier.PREMIUM) {
            baseFee = baseFee.multiply(new BigDecimal("0.50"));
        }

        return baseFee.setScale(2, RoundingMode.HALF_UP);
    }
}
