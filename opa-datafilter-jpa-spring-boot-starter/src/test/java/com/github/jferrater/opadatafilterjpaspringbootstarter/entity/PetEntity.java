package com.github.jferrater.opadatafilterjpaspringbootstarter.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.Objects;

@Entity
@Table(name = "pets")
public class PetEntity {

    @Id
    private Long id;
    private String name;
    private String veterinarian;
    private String owner;
    private String clinic;
    private Double price;
    private Boolean active;

    public PetEntity() {
    }

    public PetEntity(Long id, String name, String veterinarian, String owner, String clinic) {
        this.id = id;
        this.name = name;
        this.veterinarian = veterinarian;
        this.owner = owner;
        this.clinic = clinic;
    }

    public PetEntity(Long id, String name, String veterinarian, String owner, String clinic, Double price, Boolean active) {
        this.id = id;
        this.name = name;
        this.veterinarian = veterinarian;
        this.owner = owner;
        this.clinic = clinic;
        this.price = price;
        this.active = active;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getVeterinarian() {
        return veterinarian;
    }

    public void setVeterinarian(String veterinarian) {
        this.veterinarian = veterinarian;
    }

    public String getOwner() {
        return owner;
    }

    public void setOwner(String owner) {
        this.owner = owner;
    }

    public String getClinic() {
        return clinic;
    }

    public void setClinic(String clinic) {
        this.clinic = clinic;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PetEntity petEntity = (PetEntity) o;
        return Objects.equals(id, petEntity.id) &&
                Objects.equals(name, petEntity.name) &&
                Objects.equals(veterinarian, petEntity.veterinarian) &&
                Objects.equals(owner, petEntity.owner) &&
                Objects.equals(clinic, petEntity.clinic) &&
                Objects.equals(price, petEntity.price) &&
                Objects.equals(active, petEntity.active);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, veterinarian, owner, clinic, price, active);
    }

    @Override
    public String toString() {
        return "PetEntity{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", veterinarian='" + veterinarian + '\'' +
                ", owner='" + owner + '\'' +
                ", clinic='" + clinic + '\'' +
                ", price=" + price +
                ", active=" + active +
                '}';
    }
}
