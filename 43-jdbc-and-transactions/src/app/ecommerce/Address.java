package ecommerce;

import dev.education.jpamini.Column;
import dev.education.jpamini.Embeddable;

@Embeddable
public record Address(
        @Column(length = 120) String street,
        @Column(length = 80) String city,
        @Column(length = 16) String postalCode,
        @Column(length = 2) String country) {
}