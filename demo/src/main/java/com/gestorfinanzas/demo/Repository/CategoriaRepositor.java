package com.gestorfinanzas.demo.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gestorfinanzas.demo.Model.entity.Categoria;

/*Métodos para gestionar las categorias. */
public interface CategoriaRepositor extends JpaRepository<Categoria, Long> {
    /*Devuelve todas las categorías que pertenecen a un usuario específico
     * @param userIde El ID del usuario propietario de las categorías.
     * @return Una lista de categorías
     */
    List<Categoria> findByUserId(Long userId);

    /*Busca una categoría por su ID y se asegura de que pertenezca a un usuario específico
     * @param id El ID de la categoría.
     * @param userId El ID del usuario propietario de la categoría.
     * @return Una categoría envuelta en un Optional, que puede estar vacía si no
     */
    Optional<Categoria> findByIdAndUserId(Long id, Long userId);
    
}
