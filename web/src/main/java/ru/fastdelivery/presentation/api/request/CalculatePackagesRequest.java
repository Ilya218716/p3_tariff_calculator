package ru.fastdelivery.presentation.api.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

@Schema(description = "Данные для расчета стоимости доставки")
public class CalculatePackagesRequest {

    @Schema(description = "Список упаковок отправления", example = "[{\"weight\": 4056, \"length\": 345, \"width\": 589, \"height\": 234}]")
    @NotNull @NotEmpty
    private List<CargoPackage> packages;

    @Schema(description = "Трехбуквенный код валюты", example = "RUB")
    @NotNull
    private String currencyCode;

    @Schema(description = "Пункт отправления")
    @NotNull
    private GeoPoint departure;

    @Schema(description = "Пункт назначения")
    @NotNull
    private GeoPoint destination;

    // Конструкторы
    public CalculatePackagesRequest() {}

    public CalculatePackagesRequest(List<CargoPackage> packages, String currencyCode, GeoPoint departure, GeoPoint destination) {
        this.packages = packages;
        this.currencyCode = currencyCode;
        this.departure = departure;
        this.destination = destination;
    }

    // Геттеры
    public List<CargoPackage> getPackages() {
        return packages;
    }

    public String getCurrencyCode() {
        return currencyCode;
    }

    public GeoPoint getDeparture() {
        return departure;
    }

    public GeoPoint getDestination() {
        return destination;
    }

    // Сеттеры (нужны для Spring)
    public void setPackages(List<CargoPackage> packages) {
        this.packages = packages;
    }

    public void setCurrencyCode(String currencyCode) {
        this.currencyCode = currencyCode;
    }

    public void setDeparture(GeoPoint departure) {
        this.departure = departure;
    }

    public void setDestination(GeoPoint destination) {
        this.destination = destination;
    }
}