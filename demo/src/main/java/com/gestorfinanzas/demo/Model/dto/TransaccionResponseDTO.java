package com.gestorfinanzas.demo.Model.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.gestorfinanzas.demo.Model.entity.Transaccion;

import lombok.Data;

@Data
public class TransaccionResponseDTO {
    private Long id;
    private BigDecimal monto;
    private String tipo;
    private LocalDate fecha;
    private String descripcion;
    private String categoriaNombre;

    public TransaccionResponseDTO(Transaccion transaccion) {
        this.id = transaccion.getId();
        this.monto = transaccion.getMonto();
        this.tipo = transaccion.getTipo();
        this.fecha = transaccion.getFecha();
        this.descripcion = transaccion.getDescripcion();
        this.categoriaNombre = transaccion.getCategoria() != null ? transaccion.getCategoria().getNombre() : null;
    }
}