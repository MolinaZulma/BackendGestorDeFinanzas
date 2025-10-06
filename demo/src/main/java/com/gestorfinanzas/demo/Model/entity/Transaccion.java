package com.gestorfinanzas.demo.Model.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Entity
@AllArgsConstructor
@Table(name="transacciones")
public class Transaccion {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false)
    private BigDecimal monto; //Uso BigDecimal para manejo preciso de dinero

    @Column(nullable=false)
    private String tipo; //"INGRESO" o "EGRESO"

    @Column(nullable = false)
    private LocalDate fecha; //Fecha en que ocurrió la transacción

    private String descripcion; //Notas o descripción del movimiento

    //Relación 1: muchos a uno (M:1) con categoria
    //Cada transacción pertenece a una sola categoría
    @ManyToOne(fetch=FetchType.EAGER)
    @JoinColumn(name="categoria_id", nullable = false)
    private Categoria categoria;

    //Relación 2: muchos a uno (M:1) con Categoría
    //Cada transacción pertenece a una sola categoría
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="user_id", nullable = false)
    private User user;
}
