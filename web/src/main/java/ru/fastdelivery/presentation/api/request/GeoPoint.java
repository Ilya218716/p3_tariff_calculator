package ru.fastdelivery.presentation.api.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public class GeoPoint {

        @Schema(description = "Широта", example = "55.446008")
        @NotNull
        private Double latitude;

        @Schema(description = "Долгота", example = "65.339151")
        @NotNull
        private Double longitude;

        // Конструкторы
        public GeoPoint() {}

        public GeoPoint(Double latitude, Double longitude) {
                this.latitude = latitude;
                this.longitude = longitude;
        }

        // Геттеры и сеттеры
        public Double getLatitude() {
                return latitude;
        }

        public void setLatitude(Double latitude) {
                this.latitude = latitude;
        }

        public Double getLongitude() {
                return longitude;
        }

        public void setLongitude(Double longitude) {
                this.longitude = longitude;
        }
}