package com.gestorfinanzas.demo.Repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

import com.gestorfinanzas.demo.Model.entity.User;
/*Métodos para buscar, guardar y gestionar
 * la entidad User.
 */
public interface UserRepository extends JpaRepository<User, Long> {
    //Método para Spring Security: buscar un usuario por su 
    //nombre de usuario (username)
    Optional<User> findByUsername(String username);

    //Opcional: para verificar si un nombre de usuario ya existe durante
    //el registro
    boolean existsByUsername(String username);

}
