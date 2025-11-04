package ru.fastdelivery.domain.common.price;

import ru.fastdelivery.domain.common.currency.Currency;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Price {
    private final BigDecimal amount;
    private final Currency currency;

    public Price(BigDecimal amount, Currency currency) {
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Price Amount cannot be below Zero!");
        }
        this.amount = amount;
        this.currency = currency;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public Currency getCurrency() {
        return currency;
    }

    public Price multiply(BigDecimal multiplier) {
        BigDecimal result = amount.multiply(multiplier).setScale(2, RoundingMode.HALF_UP);
        System.out.println("Умножение цены: " + amount + " * " + multiplier + " = " + result);
        return new Price(result, currency);
    }

    public Price max(Price other) {
        System.out.println("=== СРАВНЕНИЕ ЦЕН В MAX() ===");
        System.out.println("Цена 1: " + this.amount + " " + this.currency.getCode());
        System.out.println("Цена 2: " + other.amount + " " + other.currency.getCode());

        if (!currency.equals(other.currency)) {
            System.out.println("ОШИБКА: Валюты не совпадают!");
            throw new IllegalArgumentException("Cannot compare Prices in difference Currency!");
        }

        BigDecimal maxAmount = amount.max(other.amount);
        System.out.println("Максимальная цена: " + maxAmount);

        Price result = new Price(maxAmount, currency);
        System.out.println("=== КОНЕЦ СРАВНЕНИЯ ===");

        return result;
    }
}