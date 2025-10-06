package com.gestorfinanzas.demo.Controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gestorfinanzas.demo.Auth.JwtUtil;
import com.gestorfinanzas.demo.Model.dto.AuthResponse;
import com.gestorfinanzas.demo.Model.dto.LoginRequest;
import com.gestorfinanzas.demo.Model.entity.User;
import com.gestorfinanzas.demo.Service.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/*Maneja /api/auth/login y /api/auth/register.
 * Genera y devuelve el JWT al usuario.
 */
@RestController
@Tag(name = "1. Autenticación", description = "Endpoints para registro e inicio de sesión.")
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final UserService userService;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    //Inyección de dependencias 
    public AuthController(AuthenticationManager authenticationManager, UserService userService, JwtUtil jwtUtil, PasswordEncoder passwordEncoder){
        this.authenticationManager= authenticationManager;
        this.userService=userService;
        this.jwtUtil=jwtUtil;
        this.passwordEncoder=passwordEncoder;

    }
    /*Endpoint para iniciar sesión y obtener el JWT
     * Ruta: POST /api/auth/login
     */
    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión de usuario", description = "Autentica las credenciales de un usuario y devuelve un token JWT si son correctas.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Inicio de sesión exitoso"),
        @ApiResponse(responseCode = "401", description = "Credenciales inválidas")
    })
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest loginRequest){
        // El try-catch ya no es necesario. El AuthEntryPoint se encargará de las credenciales inválidas.
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword())
        );
        /*Si es exitoso, cargar los detalles del usuario */
        final UserDetails userDetails = userService.loadUserByUsername(loginRequest.getUsername());
        /*Generar el JWT */
        final String jwt = jwtUtil.generateToken(userDetails);
        /*Devolver el token al frontend */
        return ResponseEntity.ok(new AuthResponse(jwt, "Inicio de sesión exitoso"));
    }

    /*Endpoint para registrar un nuevo usuario
     * Ruta: POST /api/auth/register
     */
    @PostMapping("/register")
    @Operation(summary = "Registrar un nuevo usuario", description = "Crea una nueva cuenta de usuario en el sistema.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Usuario registrado exitosamente"),
        @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos o el nombre de usuario ya existe")
    })
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest registerRequest){
        // Ya no se necesita el bloque try-catch. El GlobalExceptionHandler se encargará.
        User newUser = new User();
        newUser.setUsername(registerRequest.getUsername());
        newUser.setNombre(registerRequest.getNombre());

        //Cifrar la contraseña antes de guardar
        String encodedPassword = passwordEncoder.encode(registerRequest.getPassword());
        newUser.setPassword(encodedPassword);

        userService.registerNewUser(newUser);

        return new ResponseEntity<>(new AuthResponse(null, "Usuario registrado exitosamente"), HttpStatus.CREATED);
    }  
    
}
