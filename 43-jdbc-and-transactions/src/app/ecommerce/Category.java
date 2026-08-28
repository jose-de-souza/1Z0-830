package ecommerce;

import dev.education.jpamini.Column;
import dev.education.jpamini.Entity;
import dev.education.jpamini.GeneratedValue;
import dev.education.jpamini.Id;
import dev.education.jpamini.Table;

@Entity
@Table(name = "CATEGORY")
public record Category(
        @Id @GeneratedValue @Column Long id,
        @Column(length = 50, unique = true) String name) {
}