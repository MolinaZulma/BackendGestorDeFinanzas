package com.gestorfinanzas.demo.Model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

/*El núcleo del proyecto: monto, fecha
 * tipo(ingreso/egreso), relación a 
 * categoría y user. 
 */
@Data
public class TransaccionDTO {
    @Schema(description = "Monto de la transacción, debe ser un valor positivo.", example = "150.75")
    @NotNull(message = "El monto no puede ser nulo")
    @Positive(message = "El monto debe ser un valor positivo")
    private BigDecimal monto;

    @Schema(description = "Tipo de transacción.", example = "EGRESO", allowableValues = {"INGRESO", "EGRESO"})
    @NotBlank(message = "El tipo no puede estar vacío")
    @Pattern(regexp = "INGRESO|EGRESO", message = "El tipo debe ser 'INGRESO' o 'EGRESO'")
    private String tipo;

    @Schema(description = "Fecha en que se realizó la transacción. No puede ser una fecha futura.", example = "2023-10-27")
    @NotNull(message = "La fecha no puede ser nula")
    @PastOrPresent(message = "La fecha no puede ser futura")
    private LocalDate fecha;

    @Schema(description = "Descripción opcional de la transacción.", example = "Compra semanal en el supermercado")
    @Size(max = 255, message = "La descripción no puede exceder los 255 caracteres")
    private String descripcion;

    @Schema(description = "ID de la categoría a la que pertenece la transacción.", example = "1")
    @NotNull(message = "El ID de la categoría no puede ser nulo")
    private Long categoriaId;
}
