package com.gestorfinanzas.demo.Controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
 
import com.gestorfinanzas.demo.Model.dto.TransaccionDTO;
import com.gestorfinanzas.demo.Model.dto.DistribucionGastoDTO;
import com.gestorfinanzas.demo.Model.dto.TransaccionResponseDTO;
import com.gestorfinanzas.demo.Model.entity.Transaccion;
import com.gestorfinanzas.demo.Service.TransaccionService;
import jakarta.validation.Valid;

/*Maneja /api/transacciones.
 * Implementa el CRUD de transacciones, asegurándose de que 
 * el usuario solo acceda a sus propios datos.
 */
@RestController
@RequestMapping("/api/transacciones")
public class TransaccionController {
    private final TransaccionService transaccionService;
    public TransaccionController(TransaccionService transaccionService){
        this.transaccionService = transaccionService;
    }

    //CRUD Básico
    //POST /api/transacciones: crea una nueva transacción
    @PostMapping
    public ResponseEntity<TransaccionResponseDTO> createTransaccion(@Valid @RequestBody TransaccionDTO transaccionDTO){
        Transaccion newTransaccion = transaccionService.createTransaccion(transaccionDTO);
        return new ResponseEntity<>(new TransaccionResponseDTO(newTransaccion), HttpStatus.CREATED);
    }
    //GET /api/transacciones: lista todas las transacciones del usuario.
    @GetMapping
    public ResponseEntity<Page<TransaccionResponseDTO>> getAllTransacciones(
            Pageable pageable,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        Page<TransaccionResponseDTO> transacciones = transaccionService.getAllTransacciones(pageable, startDate, endDate);
        return ResponseEntity.ok(transacciones);
    }

    //GET /api/transacciones/{id}: obtiene los detalles de una transacción específica.
    @GetMapping("/{id}")
    public ResponseEntity<TransaccionResponseDTO> getTransaccionById(@PathVariable Long id) {
        Transaccion transaccion = transaccionService.getTransaccionById(id);
        return ResponseEntity.ok(new TransaccionResponseDTO(transaccion));
    }

    //PUT /api/transacciones/{id}: actualiza una transaccion existente.
    @PutMapping("/{id}")
    public ResponseEntity<TransaccionResponseDTO> updateTransaccion(@PathVariable Long id, @Valid @RequestBody TransaccionDTO transaccionDTO) {
        Transaccion updatedTransaccion = transaccionService.updateTransaccion(id, transaccionDTO);
        return ResponseEntity.ok(new TransaccionResponseDTO(updatedTransaccion));
    }

    //DELETE /api/transacciones/{id}: elimina una transaccion por ID.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTransaccion(@PathVariable Long id){
        transaccionService.deleteTransaccion(id);
        return ResponseEntity.noContent().build();
    }

    //ENDPOINTS DE REPORTES
    //GET /api/transacciones/reporte/mensual: obtiene un reporte mensual de transacciones.
    @GetMapping("/balance")
    public ResponseEntity<Map<String, BigDecimal>> getBalanceNeto(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        Map<String, BigDecimal> balance = transaccionService.getBalanceNeto(startDate, endDate);
        return ResponseEntity.ok(balance);
    }
    //GET /api/transacciones/reporte/mensual: obtiene un reporte mensual de transacciones.
    @GetMapping("/distribucion-categoria")
    public ResponseEntity<java.util.List<DistribucionGastoDTO>> getDistribucionPorCategoria(
            @RequestParam(defaultValue = "EGRESO") String tipo,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        java.util.List<DistribucionGastoDTO> distribucion = transaccionService.getDistribucionPorCategoria(tipo, startDate, endDate);
        return ResponseEntity.ok(distribucion);
    }
    
}
