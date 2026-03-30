package org.example.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "country")
public class Country {

    @Id
    @Column(name = "country_id")
    private Integer id;

    @Column(name = "country")
    private String name;
}
