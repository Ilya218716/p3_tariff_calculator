package ru.fastdelivery.domain.common.weight;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;

public class Weight implements Comparable<Weight> {
    private final BigInteger weightGrams;

    public Weight(BigInteger weightGrams) {
        if (weightGrams.compareTo(BigInteger.ZERO) < 0) {
            throw new IllegalArgumentException("Weight cannot be below Zero!");
        }
        this.weightGrams = weightGrams;
    }

    public BigInteger getWeightGrams() {
        return weightGrams;
    }

    public BigDecimal kilograms() {
        return new BigDecimal(weightGrams).divide(BigDecimal.valueOf(1000), 2, RoundingMode.HALF_UP);
    }

    public Weight add(Weight other) {
        return new Weight(this.weightGrams.add(other.weightGrams));
    }

    public boolean greaterThan(Weight other) {
        return this.weightGrams.compareTo(other.weightGrams) > 0;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == null || !(obj instanceof Weight)) return false;
        return weightGrams.equals(((Weight) obj).weightGrams);
    }

    @Override
    public int hashCode() {
        return weightGrams.hashCode();
    }

    @Override
    public int compareTo(Weight o) {
        return this.weightGrams.compareTo(o.weightGrams);
    }

    public static Weight zero() {
        return new Weight(BigInteger.ZERO);
    }
}