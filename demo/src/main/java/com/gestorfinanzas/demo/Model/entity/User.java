package com.gestorfinanzas.demo.Model.entity;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import org.springframework.security.core.userdetails.UserDetails;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;


/*Representa al usuario en MySQL. 
 * Contiene credenciales (cifradas) y roles
 */
@Data //Anotación de Lombok para generar getters, setters, toString.
@NoArgsConstructor
@AllArgsConstructor
@Entity //Anotación de JPA para indicar que es una entidad
@Table(name = "users") //Nombre de la tabla en MySQL
public class User implements UserDetails{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username; //Se usará como login

    @Column (nullable=false)
    private String password; //La contraseña debe ser hasheada
    @Column(nullable=false)
    private String nombre;

    @OneToMany(mappedBy = "user", cascade=CascadeType.ALL, orphanRemoval=true)
    private List<Transaccion> transacciones;

    //Métodos de Spring Security (UserDetails)
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities(){
        return Collections.emptyList();  
    }

    //Indica si la cuenta del usuario no ha expirado
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    //Indica si la cuenta del usuario no ha expirado
    @Override
    public boolean isAccountNonLocked(){
        return true;
    }

    //Indica si el usuario esta habilitado(activo)
    @Override
    public boolean isEnabled(){
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }
}