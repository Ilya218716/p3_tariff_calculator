package ru.fastdelivery.presentation.api.request;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigInteger;

public class CargoPackage {

        @Schema(description = "Вес упаковки, граммы", example = "5667")
        private BigInteger weight;

        @Schema(description = "Длина, мм", example = "345")
        private Integer length;

        @Schema(description = "Ширина, мм", example = "589")
        private Integer width;

        @Schema(description = "Высота, мм", example = "234")
        private Integer height;

        // Конструкторы
        public CargoPackage() {}

        public CargoPackage(BigInteger weight, Integer length, Integer width, Integer height) {
                this.weight = weight;
                this.length = length;
                this.width = width;
                this.height = height;
        }

        // Геттеры и сеттеры
        public BigInteger getWeight() {
                return weight;
        }

        public void setWeight(BigInteger weight) {
                this.weight = weight;
        }

        public Integer getLength() {
                return length;
        }

        public void setLength(Integer length) {
                this.length = length;
        }

        public Integer getWidth() {
                return width;
        }

        public void setWidth(Integer width) {
                this.width = width;
        }

        public Integer getHeight() {
                return height;
        }

        public void setHeight(Integer height) {
                this.height = height;
        }
}