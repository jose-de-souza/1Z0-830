package ecommerce;

import dev.education.jpamini.Column;
import dev.education.jpamini.Embedded;
import dev.education.jpamini.Entity;
import dev.education.jpamini.Enumerated;
import dev.education.jpamini.GeneratedValue;
import dev.education.jpamini.Id;
import dev.education.jpamini.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "CUSTOMER")
public record Customer(
        @Id @GeneratedValue @Column Long id,
        @Column(length = 120) String name,
        @Column(length = 180, unique = true) String email,
        @Enumerated @Column(length = 16) CustomerTier tier,
        @Embedded(prefix = "ADDRESS_") Address address,
        @Column LocalDateTime registeredAt) {
}