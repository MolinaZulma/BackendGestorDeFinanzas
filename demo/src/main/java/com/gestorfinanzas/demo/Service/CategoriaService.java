package com.gestorfinanzas.demo.Service;

import java.util.List;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.gestorfinanzas.demo.Model.dto.CategoriaDTO;
import com.gestorfinanzas.demo.Model.entity.Categoria;
import com.gestorfinanzas.demo.Model.entity.User;
import com.gestorfinanzas.demo.Repository.CategoriaRepositor;
import com.gestorfinanzas.demo.Repository.TransaccionRepository;

@Service
public class CategoriaService {
    private final CategoriaRepositor categoriaRepositor;
    private final TransaccionRepository transaccionRepository;

    //Inyección de dependencia a través del constructor
    public CategoriaService(CategoriaRepositor categoriaRepositor, TransaccionRepository transaccionRepository){
        this.categoriaRepositor = categoriaRepositor;
        this.transaccionRepository = transaccionRepository;
    }

    /*Método auxiliar para obtener el usuario autenticado
     */
    private User getCurrentAuthenticatedUser(){
        //El objeto principal en el contexto de seguridad debe ser la entidad User
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }
    /*CREAR: guarda una nueva categor+ia para el usuario autenticado */
    public Categoria createCategoria(CategoriaDTO categoriaDTO){
        User currentUser = getCurrentAuthenticatedUser();

        Categoria categoria = new Categoria();
        categoria.setNombre(categoriaDTO.getNombre());
        categoria.setColor(categoriaDTO.getColor());
        //1. Asignar la categoría al usuario actual antes de guardar 
        categoria.setUser(currentUser);

        return categoriaRepositor.save(categoria);
    }
    /*LEER(Todos): obtiene todas las categorías que pertenecen al usuario autenticado */
    public List<Categoria> getAllCategorias(){
        User currentUser=getCurrentAuthenticatedUser();
        //Usamos el método personalizado del repositorio: findByUserId
        return categoriaRepositor.findByUserId(currentUser.getId());
    }

    /*LEER (Individual): Obtiene una categoría por ID, verificando que pertenezca al usuario */
    public Categoria getCategoriaById(Long id){
        User currentUser=getCurrentAuthenticatedUser();

        //Usamos el método seguro: findByIdAndUserId
        return categoriaRepositor.findByIdAndUserId(id, currentUser.getId())
            .orElseThrow(()-> new ResourceNotFoundException("Categoría no encontrada con ID: "+ id));
    }

    /*ACTUALIZAR: Actualiza una categoría existente, asegurando la propiedad del usuario */
    public Categoria updateCategoria(Long id, CategoriaDTO categoriaDTO){
        //1. Verificar si la categoría existe y pertenece al usuario
        Categoria categoria=getCategoriaById(id);

        //2. Actualizar los campos(nombre o color)
        categoria.setNombre(categoriaDTO.getNombre());
        categoria.setColor(categoriaDTO.getColor());

        //3. Guardar los cambios
        return categoriaRepositor.save(categoria);
    }
    //ELIMINAR: elimina una categoría por ID, asegurando la propiedad
    public void deleteCategoria(Long id){
        //1. usar getCategoriaById para verificar la existencia y propiedad
        Categoria categoria=getCategoriaById(id);

        //2. Verificar si la categoría tiene transacciones asociadas
        if (transaccionRepository.existsByCategoriaId(categoria.getId())) {
            throw new IllegalStateException("No se puede eliminar la categoría porque tiene transacciones asociadas.");
        }

        categoriaRepositor.delete(categoria);
    }
    
}
