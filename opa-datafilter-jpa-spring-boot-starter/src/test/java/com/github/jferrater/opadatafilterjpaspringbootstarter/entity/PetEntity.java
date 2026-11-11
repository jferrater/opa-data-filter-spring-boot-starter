package com.github.jferrater.opadatafilterjpaspringbootstarter.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "pets")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PetEntity {

    @Id
    private Long id;
    private String name;
    private String veterinarian;
    private String owner;
    private String clinic;
}
