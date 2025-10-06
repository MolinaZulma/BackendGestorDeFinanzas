package com.gestorfinanzas.demo.Model.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DistribucionGastoDTO {
    private String categoria;
    private BigDecimal monto;
}