package com.github.jferrater.opadatafiltermongospringbootstarter.repository.document;

import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.MongoId;

import java.util.Objects;

@Document
public class PetDocument {

    @MongoId
    private String id;
    @Indexed
    private String name;
    @Indexed
    private String veterinarian;
    @Indexed
    private String owner;
    @Indexed
    private String clinic;

    public PetDocument() {
    }

    public PetDocument(String id, String name, String veterinarian, String owner, String clinic) {
        this.id = id;
        this.name = name;
        this.veterinarian = veterinarian;
        this.owner = owner;
        this.clinic = clinic;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PetDocument that = (PetDocument) o;
        return Objects.equals(id, that.id) &&
                Objects.equals(name, that.name) &&
                Objects.equals(veterinarian, that.veterinarian) &&
                Objects.equals(owner, that.owner) &&
                Objects.equals(clinic, that.clinic);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, veterinarian, owner, clinic);
    }

    @Override
    public String toString() {
        return "PetDocument{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", veterinarian='" + veterinarian + '\'' +
                ", owner='" + owner + '\'' +
                ", clinic='" + clinic + '\'' +
                '}';
    }
}
