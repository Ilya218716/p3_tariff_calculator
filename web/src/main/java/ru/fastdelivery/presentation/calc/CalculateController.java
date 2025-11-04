package ru.fastdelivery.presentation.calc;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import ru.fastdelivery.domain.common.currency.CurrencyFactory;
import ru.fastdelivery.domain.common.price.Price;
import ru.fastdelivery.domain.common.weight.Weight;
import ru.fastdelivery.domain.delivery.pack.Pack;
import ru.fastdelivery.domain.delivery.shipment.Shipment;
import ru.fastdelivery.presentation.api.request.CalculatePackagesRequest;
import ru.fastdelivery.presentation.api.request.CargoPackage;
import ru.fastdelivery.presentation.api.request.GeoPoint;
import ru.fastdelivery.presentation.api.response.CalculatePackagesResponse;
import ru.fastdelivery.usecase.TariffCalculateUseCase;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/calculate")
@RequiredArgsConstructor
@Tag(name = "Расчеты стоимости доставки")
@Slf4j
public class CalculateController {

    private final TariffCalculateUseCase tariffCalculateUseCase;
    private final CurrencyFactory currencyFactory;

    // Настройки
    private static final int MIN_DIMENSION = 0;
    private static final int MAX_DIMENSION = 1500;
    private static final double MIN_DISTANCE_KM = 450;

    // Настройки координат
    private static final double MIN_LATITUDE = 45.0;
    private static final double MAX_LATITUDE = 65.0;
    private static final double MIN_LONGITUDE = 30.0;
    private static final double MAX_LONGITUDE = 96.0;

    @PostMapping
    @Operation(summary = "Расчет стоимости по упаковкам груза")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successful operation"),
            @ApiResponse(responseCode = "400", description = "Invalid input provided")
    })
    public CalculatePackagesResponse calculate(@Valid @RequestBody CalculatePackagesRequest request) {
        log.info("=== НАЧАЛО ОБРАБОТКИ ЗАПРОСА ===");
        log.info("Получен запрос на расчет стоимости");

        // Валидация координат
        log.info("Валидация координат...");
        validateCoordinates(request.getDeparture(), request.getDestination());
        log.info("Координаты валидны");

        // Создаем упаковки
        log.info("Создание упаковок...");
        List<Pack> packs = request.getPackages().stream()
                .map(this::validateAndCreatePack)
                .collect(Collectors.toList());
        log.info("Создано {} упаковок", packs.size());

        // Расчет расстояния
        log.info("Расчет расстояния...");
        double distance = calculateDistance(request.getDeparture(), request.getDestination());
        log.info("Расстояние между пунктами: {} км", distance);

        // Создаем shipment с расстоянием
        log.info("Создание shipment...");
        Shipment shipment = new Shipment(packs, currencyFactory.create(request.getCurrencyCode()), BigDecimal.valueOf(distance));
        log.info("Создан shipment с валютой: {}", request.getCurrencyCode());

        // Расчет цены по весу
        log.info("Начинаем расчет цены по весу...");
        Price priceByWeight = tariffCalculateUseCase.calc(shipment);
        log.info("Цена по весу: {} {}", priceByWeight.getAmount(), priceByWeight.getCurrency().getCode());

        System.out.println("=== РАСЧЕТ В TARIFFCALCULATEUSECASE ЗАВЕРШЕН ===");
        System.out.println("Результат расчета: " + priceByWeight.getAmount() + " " + priceByWeight.getCurrency().getCode());

        // ВРЕМЕННО ИСПОЛЬЗУЕМ ТОЛЬКО ЦЕНУ ПО ВЕСУ
        Price basePrice = priceByWeight;
        log.info("Базовая цена: {} {}", basePrice.getAmount(), basePrice.getCurrency().getCode());

        // Получаем минимальную цену
        log.info("Получаем минимальную цену...");
        Price minimalPrice = tariffCalculateUseCase.minimalPrice();
        log.info("Минимальная цена: {} {}", minimalPrice.getAmount(), minimalPrice.getCurrency().getCode());

        // Расчет с учетом расстояния
        log.info("Расчет с учетом расстояния...");
        double factor = Math.max(1, distance / MIN_DISTANCE_KM);
        log.info("Коэффициент расстояния: {}", factor);

        System.out.println("=== РАСЧЕТ С УЧЕТОМ РАССТОЯНИЯ ===");
        System.out.println("Базовая цена: " + basePrice.getAmount());
        System.out.println("Коэффициент: " + factor);

        BigDecimal total = basePrice.getAmount().multiply(BigDecimal.valueOf(factor))
                .setScale(2, RoundingMode.CEILING);
        System.out.println("Итоговая сумма: " + total);

        Price totalPrice = new Price(total, basePrice.getCurrency());
        log.info("Итоговая цена: {} {}", totalPrice.getAmount(), totalPrice.getCurrency().getCode());

        // Создаем ответ
        System.out.println("=== СОЗДАНИЕ ОТВЕТА ===");
        CalculatePackagesResponse response = new CalculatePackagesResponse(totalPrice, minimalPrice);
        System.out.println("Ответ создан: totalPrice=" + response.getTotalPrice() + ", minimalPrice=" + response.getMinimalPrice());

        log.info("=== ЗАВЕРШЕНИЕ ОБРАБОТКИ ЗАПРОСА ===");
        System.out.println("=== ВОЗВРАТ ОТВЕТА ИЗ КОНТРОЛЛЕРА ===");

        return response;
    }

    private void validateCoordinates(GeoPoint departure, GeoPoint destination) {
        log.info("Координаты отправления: lat={}, lon={}", departure.getLatitude(), departure.getLongitude());
        log.info("Координаты назначения: lat={}, lon={}", destination.getLatitude(), destination.getLongitude());

        validateCoordinate(departure.getLatitude(), "departure latitude", MIN_LATITUDE, MAX_LATITUDE);
        validateCoordinate(departure.getLongitude(), "departure longitude", MIN_LONGITUDE, MAX_LONGITUDE);
        validateCoordinate(destination.getLatitude(), "destination latitude", MIN_LATITUDE, MAX_LATITUDE);
        validateCoordinate(destination.getLongitude(), "destination longitude", MIN_LONGITUDE, MAX_LONGITUDE);
    }

    private void validateCoordinate(double value, String coordinateName, double min, double max) {
        log.info("Проверка {}: значение={}, мин={}, макс={}", coordinateName, value, min, max);
        if (value < min || value > max) {
            throw new IllegalArgumentException(coordinateName + " must be between " + min + " and " + max);
        }
    }

    private Pack validateAndCreatePack(CargoPackage pkg) {
        log.info("Создание упаковки: weight={}, length={}, width={}, height={}",
                pkg.getWeight(), pkg.getLength(), pkg.getWidth(), pkg.getHeight());

        if (pkg.getWeight() == null || pkg.getWeight().compareTo(BigInteger.ZERO) < 0) {
            throw new IllegalArgumentException("Weight cannot be less than 0");
        }

        // Проверка габаритов
        if (pkg.getLength() != null && (pkg.getLength() < MIN_DIMENSION || pkg.getLength() > MAX_DIMENSION)) {
            throw new IllegalArgumentException("Length must be between " + MIN_DIMENSION + " and " + MAX_DIMENSION);
        }
        if (pkg.getWidth() != null && (pkg.getWidth() < MIN_DIMENSION || pkg.getWidth() > MAX_DIMENSION)) {
            throw new IllegalArgumentException("Width must be between " + MIN_DIMENSION + " and " + MAX_DIMENSION);
        }
        if (pkg.getHeight() != null && (pkg.getHeight() < MIN_DIMENSION || pkg.getHeight() > MAX_DIMENSION)) {
            throw new IllegalArgumentException("Height must be between " + MIN_DIMENSION + " and " + MAX_DIMENSION);
        }

        // Создаем упаковку с габаритами (если они указаны)
        BigDecimal length = pkg.getLength() != null ? BigDecimal.valueOf(pkg.getLength()) : BigDecimal.ZERO;
        BigDecimal width = pkg.getWidth() != null ? BigDecimal.valueOf(pkg.getWidth()) : BigDecimal.ZERO;
        BigDecimal height = pkg.getHeight() != null ? BigDecimal.valueOf(pkg.getHeight()) : BigDecimal.ZERO;

        log.info("Упаковка создана: weight={}, length={}, width={}, height={}",
                pkg.getWeight(), length, width, height);

        return new Pack(new Weight(pkg.getWeight()), length, width, height);
    }

    // Формула гаверсинусов для расстояния
    private double calculateDistance(GeoPoint p1, GeoPoint p2) {
        log.info("Расчет расстояния между: p1=({}, {}), p2=({}, {})",
                p1.getLatitude(), p1.getLongitude(), p2.getLatitude(), p2.getLongitude());

        double R = 6371; // радиус Земли в км
        double lat1 = Math.toRadians(p1.getLatitude());
        double lat2 = Math.toRadians(p2.getLatitude());
        double deltaLat = Math.toRadians(p2.getLatitude() - p1.getLatitude());
        double deltaLon = Math.toRadians(p2.getLongitude() - p1.getLongitude());

        log.info("Разницы координат: deltaLat={}, deltaLon={}", deltaLat, deltaLon);

        double a = Math.sin(deltaLat / 2) * Math.sin(deltaLat / 2) +
                Math.cos(lat1) * Math.cos(lat2) *
                        Math.sin(deltaLon / 2) * Math.sin(deltaLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        double distance = R * c;

        log.info("Результат расчета: a={}, c={}, distance={} км", a, c, distance);
        return distance;
    }
}