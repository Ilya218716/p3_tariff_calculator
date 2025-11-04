package ru.fastdelivery.presentation.api.response;

import ru.fastdelivery.domain.common.price.Price;

import java.math.BigDecimal;

public class CalculatePackagesResponse {
    private final BigDecimal totalPrice;
    private final BigDecimal minimalPrice;
    private final String currencyCode;

    // Конструктор для прямого создания
    public CalculatePackagesResponse(BigDecimal totalPrice, BigDecimal minimalPrice, String currencyCode) {
        this.totalPrice = totalPrice;
        this.minimalPrice = minimalPrice;
        this.currencyCode = currencyCode;
    }

    // Конструктор из Price объектов
    public CalculatePackagesResponse(Price totalPrice, Price minimalPrice) {
        if (!totalPrice.getCurrency().equals(minimalPrice.getCurrency())) {
            throw new IllegalArgumentException("Currency codes must be the same");
        }
        this.totalPrice = totalPrice.getAmount();
        this.minimalPrice = minimalPrice.getAmount();
        this.currencyCode = totalPrice.getCurrency().getCode();
    }

    // Геттеры
    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public BigDecimal getMinimalPrice() {
        return minimalPrice;
    }

    public String getCurrencyCode() {
        return currencyCode;
    }

    // equals и hashCode (опционально, но рекомендуется)
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        CalculatePackagesResponse that = (CalculatePackagesResponse) o;

        if (!totalPrice.equals(that.totalPrice)) return false;
        if (!minimalPrice.equals(that.minimalPrice)) return false;
        return currencyCode.equals(that.currencyCode);
    }

    @Override
    public int hashCode() {
        int result = totalPrice.hashCode();
        result = 31 * result + minimalPrice.hashCode();
        result = 31 * result + currencyCode.hashCode();
        return result;
    }

    // toString (опционально, но полезно для дебага)
    @Override
    public String toString() {
        return "CalculatePackagesResponse{" +
                "totalPrice=" + totalPrice +
                ", minimalPrice=" + minimalPrice +
                ", currencyCode='" + currencyCode + '\'' +
                '}';
    }
}