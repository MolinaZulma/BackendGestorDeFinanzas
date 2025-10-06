package com.gestorfinanzas.demo.Config;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.gestorfinanzas.demo.Auth.JwtUtil;
import com.gestorfinanzas.demo.Service.UserService;

import java.io.IOException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/*Su única tarea es interceptar cada petición, extraer el JWT del encabezado 
Authorization y validar si el usuario es auténtico antes de dejar 
que la petición continúe. */
@Component
public class JwtAuthFilter extends OncePerRequestFilter {
    private final JwtUtil jwtUtil;
    private final UserService userService; 

    /*Inyección de dependencias por constructor */
    public JwtAuthFilter(JwtUtil jwtUtil, UserService userService){
        this.jwtUtil = jwtUtil;
        this.userService = userService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException{
        final String authorizationHeader=request.getHeader("Authorization");
        
        String username = null;
        String jwt = null;
        
        /*1. EXTRAER EL TOKEN */
        if(authorizationHeader != null && authorizationHeader.startsWith("Bearer ")){
            jwt = authorizationHeader.substring(7); 
            username = jwtUtil.extractUsername(jwt);
        }

        /*2. VALIDAR Y AUTENTICAR */
        if(username != null && SecurityContextHolder.getContext().getAuthentication()==null){
            //Carga los detalles del usuario desde la base de datos
            UserDetails userDetails = this.userService.loadUserByUsername(username);
            //Valida el token
            if(jwtUtil.validateToken(jwt, userDetails)){
                //Si el token es válido, crea un objeto de autenticación y lo establece en el contexto de seguridad
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                    userDetails, null, userDetails.getAuthorities());
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }
        filterChain.doFilter(request, response);

    }
    
}
