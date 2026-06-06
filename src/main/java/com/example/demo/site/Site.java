package com.example.demo.site;

import lombok.*;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;

@ToString
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(
        name = "sites",
        indexes = {
                @Index(name = "idx_sites_site_name", columnList = "site_name"),
                @Index(name = "idx_sites_active", columnList = "active")
        }
)
public class Site {

    @Id
    @EqualsAndHashCode.Include
    @SequenceGenerator(
            name = "site_sequence",
            sequenceName = "site_sequence",
            allocationSize = 1
    )
    @GeneratedValue(
            generator = "site_sequence",
            strategy = GenerationType.SEQUENCE
    )
    private Long id;

    @NotBlank
    @Column(name = "site_name", nullable = false, length = 150)
    private String siteName;

    @NotBlank
    @Column(nullable = false, length = 250)
    private String location;

    @Column(nullable = false)
    private Boolean active = true;

    public Site(String siteName, String location, Boolean active) {
        this.siteName = siteName;
        this.location = location;
        this.active = active;
    }
}
