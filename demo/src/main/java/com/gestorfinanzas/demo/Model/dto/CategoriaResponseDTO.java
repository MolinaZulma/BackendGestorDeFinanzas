package com.gestorfinanzas.demo.Model.dto;

import com.gestorfinanzas.demo.Model.entity.Categoria;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class CategoriaResponseDTO {
    private Long id;
    private String nombre;
    private String color;

    public CategoriaResponseDTO(Categoria categoria) {
        this.id = categoria.getId();
        this.nombre = categoria.getNombre();
        this.color = categoria.getColor();
    }
}