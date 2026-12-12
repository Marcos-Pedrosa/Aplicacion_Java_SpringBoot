package com.example.miaplicacion3.dto;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/** Datos de un Pokémon tal y como los devuelve la PokéAPI (solo los campos que usamos). */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Pokemon {

    private int id;
    private String name;
    private int height; // decímetros
    private int weight; // hectogramos
    private Sprites sprites;
    private List<TypeSlot> types = new ArrayList<>();

    public Pokemon() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public int getWeight() {
        return weight;
    }

    public void setWeight(int weight) {
        this.weight = weight;
    }

    public Sprites getSprites() {
        return sprites;
    }

    public void setSprites(Sprites sprites) {
        this.sprites = sprites;
    }

    public List<TypeSlot> getTypes() {
        return types;
    }

    public void setTypes(List<TypeSlot> types) {
        this.types = types;
    }

    /** Altura en metros (la API la da en decímetros). */
    public double getAlturaMetros() {
        return height / 10.0;
    }

    /** Peso en kilos (la API lo da en hectogramos). */
    public double getPesoKg() {
        return weight / 10.0;
    }

    /** URL de la imagen frontal, o null si no hay. */
    public String getImagen() {
        return sprites == null ? null : sprites.getFrontDefault();
    }

    /** Tipos separados por comas, por ejemplo "electric, flying". */
    public String getTiposTexto() {
        List<String> nombres = new ArrayList<>();
        if (types != null) {
            for (TypeSlot slot : types) {
                if (slot.getType() != null) {
                    nombres.add(slot.getType().getName());
                }
            }
        }
        return String.join(", ", nombres);
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Sprites {

        @JsonProperty("front_default")
        private String frontDefault;

        public String getFrontDefault() {
            return frontDefault;
        }

        public void setFrontDefault(String frontDefault) {
            this.frontDefault = frontDefault;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class TypeSlot {

        private TypeInfo type;

        public TypeInfo getType() {
            return type;
        }

        public void setType(TypeInfo type) {
            this.type = type;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class TypeInfo {

        private String name;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }
}
