package com.gestorfinanzas.demo.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.gestorfinanzas.demo.Model.dto.TransaccionDTO;
import com.gestorfinanzas.demo.Model.dto.DistribucionGastoDTO;
import com.gestorfinanzas.demo.Model.dto.TransaccionResponseDTO;
import com.gestorfinanzas.demo.Model.entity.Categoria;
import com.gestorfinanzas.demo.Model.entity.Transaccion;
import com.gestorfinanzas.demo.Model.entity.User;
import com.gestorfinanzas.demo.Repository.CategoriaRepositor;
import com.gestorfinanzas.demo.Repository.TransaccionRepository;

/*El cerebro de las finanzas. Contien la lógica para 
 * calcular balances, agregar o eliminar transacciones y 
 * aplicar filtros.
 */
@Service
public class TransaccionService {
    private final TransaccionRepository transaccionRepository;
    private final UserService userService;
    private final CategoriaRepositor categoriaRepositor;

    //Inyección de dependencias
    public TransaccionService(TransaccionRepository transaccionRepository, UserService userService, CategoriaRepositor categoriaRepositor){
        this.transaccionRepository=transaccionRepository;
        this.userService=userService;
        this.categoriaRepositor = categoriaRepositor;
    }
    /*Método auxiliar para obtener el usuario autenticado */
    private User getCurrentAuthenticatedUser(){
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    //LOGICA CRUD BÁSICA
    //CREAR: guarda una nueva transacción para el usuario autenticado
    public Transaccion createTransaccion(TransaccionDTO transaccionDTO){
        User currentUser=getCurrentAuthenticatedUser();

        // Buscamos la categoría para asegurarnos de que existe y pertenece al usuario
        Categoria categoria = categoriaRepositor.findByIdAndUserId(transaccionDTO.getCategoriaId(), currentUser.getId())
            .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada con ID: " + transaccionDTO.getCategoriaId()));

        // Creamos la entidad Transaccion a partir del DTO
        Transaccion transaccion = new Transaccion();
        transaccion.setMonto(transaccionDTO.getMonto());
        transaccion.setTipo(transaccionDTO.getTipo());
        transaccion.setFecha(transaccionDTO.getFecha());
        transaccion.setDescripcion(transaccionDTO.getDescripcion());
        transaccion.setCategoria(categoria);
        transaccion.setUser(currentUser);

        return transaccionRepository.save(transaccion);
    }
    /*LEER (Todos): Obtiene todas las transacciones del usuario autenticado */
    public Page<TransaccionResponseDTO> getAllTransacciones(Pageable pageable, LocalDate startDate, LocalDate endDate){
        User currentUser=getCurrentAuthenticatedUser();
        Page<Transaccion> transaccionesPage = transaccionRepository.findByUserIdWithFilters(currentUser.getId(), startDate, endDate, pageable);
        return transaccionesPage.map(TransaccionResponseDTO::new);
    }
    /*LEER (Individual): Obtiene una transacción por ID, verificando que pertenezca al usuario */
    public Transaccion getTransaccionById(Long id) {
        User currentUser = getCurrentAuthenticatedUser();
        return transaccionRepository.findByIdAndUserId(id, currentUser.getId())
            .orElseThrow(() -> new ResourceNotFoundException("Transacción no encontrada con ID: " + id));
    }

    /*ACTUALIZAR: actualiza una transacción existente, asegurando la propiedad del usuario */
    public Transaccion updateTransaccion(Long id, TransaccionDTO transaccionDTO) {
        User currentUser = getCurrentAuthenticatedUser();

        // 1. Verificar si la transacción existe y pertenece al usuario
        Transaccion transaccion = transaccionRepository.findByIdAndUserId(id, currentUser.getId())
            .orElseThrow(() -> new ResourceNotFoundException("Transacción no encontrada con ID: " + id));

        // 2. Verificar que la nueva categoría también pertenezca al usuario
        Categoria categoria = categoriaRepositor.findByIdAndUserId(transaccionDTO.getCategoriaId(), currentUser.getId())
            .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada con ID: " + transaccionDTO.getCategoriaId()));

        // 3. Actualizar los campos de la transacción
        transaccion.setMonto(transaccionDTO.getMonto());
        transaccion.setTipo(transaccionDTO.getTipo());
        transaccion.setFecha(transaccionDTO.getFecha());
        transaccion.setDescripcion(transaccionDTO.getDescripcion());
        transaccion.setCategoria(categoria);

        // 4. Guardar los cambios
        return transaccionRepository.save(transaccion);
    }
    /*ELIMINAR: elimina una transacción por ID verificando la propiedad */
    public void deleteTransaccion(Long id){
        User currentUser = getCurrentAuthenticatedUser();
        Transaccion transaccion = transaccionRepository.findByIdAndUserId(id, currentUser.getId())
            .orElseThrow(() -> new ResourceNotFoundException("Transacción no encontrada con ID: " + id));
        transaccionRepository.delete(transaccion);
    }
    //LÓGICA DE REPORTES Y AGREGACIÓN
    //Reportes: calcular el balance neto(Ingresos-Egresos)del usuario
    public Map<String, BigDecimal> getBalanceNeto(LocalDate startDate, LocalDate endDate){
        User currentUser = getCurrentAuthenticatedUser();
        Long userId = currentUser.getId();

        BigDecimal ingresos = transaccionRepository.sumMontoByUserIdAndTipo(userId, "INGRESO", startDate, endDate);
        BigDecimal egresos = transaccionRepository.sumMontoByUserIdAndTipo(userId, "EGRESO", startDate, endDate);

        //Si los valores son nulos no hay transacciones, usamos BigDecimal.ZERO
        ingresos = (ingresos == null)? BigDecimal.ZERO: ingresos;
        egresos = (egresos ==null)? BigDecimal.ZERO: egresos;

        BigDecimal balance = ingresos.subtract(egresos);

        //Devuelve los resultados como un Map para el frontend
        Map<String, BigDecimal> balanceData = new HashMap<>();
        balanceData.put("ingresos", ingresos);
        balanceData.put("egresos", egresos);
        balanceData.put("balanceNeto", balance);

        return balanceData;
    }
    //REPORTES: obtiene la distribución de gastos por categoría en un rango de fechas
    public List<DistribucionGastoDTO> getDistribucionPorCategoria(String tipo, LocalDate startDate, LocalDate endDate){
        User currentUser = getCurrentAuthenticatedUser();
        Long userId = currentUser.getId();

        //usamos la consulta compleja de JPQL para agregación
        List<Object[]> results = transaccionRepository.sumByCategoryAndDateRange(
            userId,
            tipo,
            startDate,
            endDate
        );
        //Convertir el resultado de Object[] a una lista de mapas
        return results.stream()
            .map(row -> new DistribucionGastoDTO((String) row[0], (BigDecimal) row[1]))
            .collect(Collectors.toList());
    }
    
}
