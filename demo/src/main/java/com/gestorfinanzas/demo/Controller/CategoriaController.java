package com.gestorfinanzas.demo.Controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gestorfinanzas.demo.Model.dto.CategoriaDTO;
import com.gestorfinanzas.demo.Model.dto.CategoriaResponseDTO;
import com.gestorfinanzas.demo.Model.entity.Categoria;
import com.gestorfinanzas.demo.Service.CategoriaService;
import jakarta.validation.Valid;

/*Maneja /api/categorias.
 * Permite al usuario crear y ver 
 * sus categorías personalizadas.
 */
@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {
    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService){
        this.categoriaService=categoriaService;
    }
    //POST /api/categorias: crea una nueva categoria para el usuario autenticado.
    @PostMapping
    public ResponseEntity<CategoriaResponseDTO> createCategoria(@Valid @RequestBody CategoriaDTO categoriaDTO){
        Categoria newCategoria=categoriaService.createCategoria(categoriaDTO);
        return new ResponseEntity<>(new CategoriaResponseDTO(newCategoria), HttpStatus.CREATED);
    }
    //GET /api/categorias: obtiene todas las categorías del usuario autenticado.
    @GetMapping
    public ResponseEntity<List<CategoriaResponseDTO>> getAllCategorias(){
        List<Categoria> categorias=categoriaService.getAllCategorias();
        List<CategoriaResponseDTO> categoriaResponseDTOs = categorias.stream()
                .map(CategoriaResponseDTO::new)
                .collect(Collectors.toList());
        return ResponseEntity.ok(categoriaResponseDTOs);
    }
    //GET /api/categorias/{id}: obtiene una categoría por ID.
    @GetMapping("/{id}")
    public ResponseEntity<CategoriaResponseDTO> getCategoriaById(@PathVariable Long id){
        Categoria categoria=categoriaService.getCategoriaById(id);
        return ResponseEntity.ok(new CategoriaResponseDTO(categoria));
  }
  //PUT /api/categorias/{id}: actualiza una categoría existente.
  @PutMapping("/{id}")
  public ResponseEntity<CategoriaResponseDTO> updateCategoria(@PathVariable Long id, @Valid @RequestBody CategoriaDTO categoriaDTO){
    Categoria updateCategoria = categoriaService.updateCategoria(id, categoriaDTO);
    return ResponseEntity.ok(new CategoriaResponseDTO(updateCategoria));
  }

  //DELETE /api/categorias/{id}: elimina una categoría por ID.
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteCategoria(@PathVariable Long id){
    categoriaService.deleteCategoria(id);
    return ResponseEntity.noContent().build();
  }
    
}
