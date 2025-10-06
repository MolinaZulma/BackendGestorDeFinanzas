package com.gestorfinanzas.demo.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.gestorfinanzas.demo.Model.entity.Transaccion;

/*Métodos para acceder a las transacciones
 * ejemplo: findByUserId(), findByUserIdAndCategory().
 */
public interface TransaccionRepository extends JpaRepository<Transaccion, Long> {
    /*Devuelve todas las transacciones que pertenecen a un usuario específico */
    @Query(value = "SELECT t FROM Transaccion t JOIN FETCH t.categoria c WHERE t.user.id = :userId " +
                   "AND (cast(:startDate as date) IS NULL OR t.fecha >= :startDate) " +
                   "AND (cast(:endDate as date) IS NULL OR t.fecha <= :endDate)",
           countQuery = "SELECT count(t) FROM Transaccion t WHERE t.user.id = :userId " +
                        "AND (cast(:startDate as date) IS NULL OR t.fecha >= :startDate) " +
                        "AND (cast(:endDate as date) IS NULL OR t.fecha <= :endDate)")
    Page<Transaccion> findByUserIdWithFilters(@Param("userId") Long userId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate, Pageable pageable);

    /*Busca una transacción por su ID y se asegura de que pertenezca a un usuario específico */
    Optional<Transaccion> findByIdAndUserId(Long id, Long userId);

    /*CONSULTA PARA REPORTES */
    //Calcula la suma total de las transacciones de un usuario específico
    //Uso JPQL para definir la consulta personalizada
    @Query("SELECT SUM(t.monto) FROM Transaccion t WHERE t.user.id=:userId AND t.tipo=:tipo " +
           "AND (cast(:startDate as date) IS NULL OR t.fecha >= :startDate) " +
           "AND (cast(:endDate as date) IS NULL OR t.fecha <= :endDate)")
    BigDecimal sumMontoByUserIdAndTipo(
            @Param("userId") Long userId,
            @Param("tipo") String tipo,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);
    
    /*Obtiene el total de ingreso/egresos agrupado por categoría en un rango de fechas */
    //El resulta sería una lista de arrays de Object:
    @Query("SELECT t.categoria.nombre, SUM(t.monto)FROM Transaccion t"+
           " WHERE t.user.id=:userId AND t.tipo=:tipo "+
           "AND (cast(:startDate as date) IS NULL OR t.fecha >= :startDate) AND (cast(:endDate as date) IS NULL OR t.fecha <= :endDate) " +
           "GROUP BY t.categoria.nombre "+
           "ORDER BY SUM(t.monto) DESC")
    List<Object[]> sumByCategoryAndDateRange(
        @Param("userId")Long userId, 
        @Param("tipo")String tipo,
        @Param("startDate")LocalDate startDate,
        @Param("endDate")LocalDate endDate
    );

    /** Verifica si existen transacciones asociadas a un ID de categoría. */
    boolean existsByCategoriaId(Long categoriaId);
}
