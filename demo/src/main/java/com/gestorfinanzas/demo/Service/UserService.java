package com.gestorfinanzas.demo.Service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import com.gestorfinanzas.demo.Repository.UserRepository;

/*Lógica de negocio para usuarios, incluida la creación 
 * de nuevos usuarios y la validación de credenciales.
 */
@Service
public class UserService implements UserDetailsService {
    private final UserRepository userRepository;

    //Inyección de dependencias(constructor)
    public UserService(UserRepository userRepository){
        this.userRepository = userRepository;
    }

    //Implementación del método de UserDetailsService

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException{
        return userRepository.findByUsername(username)
            .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));
    }

    /*Métodos de lógica de negocio(Registro) */
    /*Método para crear un nuevo usuario(Se requiere un PasswordEncoder) */
    public com.gestorfinanzas.demo.Model.entity.User registerNewUser(com.gestorfinanzas.demo.Model.entity.User user){
        if(userRepository.existsByUsername(user.getUsername())){
            throw new RuntimeException("Nombre de usuario ya existe");
        }

        /*La contraseña debe ser cifrada antes de guardarse */
        return userRepository.save(user);
    }
    /*Opcional: método para obtener un usuario por ID */
    public com.gestorfinanzas.demo.Model.entity.User findById(Long id){
        return userRepository.findById(id)
            .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado con ID: "+id));
    }

}
