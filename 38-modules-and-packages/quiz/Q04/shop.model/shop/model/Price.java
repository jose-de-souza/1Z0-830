package shop.model;

import shop.core.Sku;

public record Price(Sku sku, int cents) {
}
