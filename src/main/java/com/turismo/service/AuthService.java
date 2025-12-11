package com.turismo.service;

import com.turismo.dto.JwtResponse;
import com.turismo.dto.LoginRequest;
import com.turismo.dto.RegisterRequest;
import com.turismo.model.Usuario;
import com.turismo.repository.UsuarioRepository;
import com.turismo.security.JwtTokenProvider;
import com.turismo.security.UserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenProvider tokenProvider;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Transactional
    public Usuario register(RegisterRequest request) {
        if (usuarioRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email já está em uso");
        }
        if (usuarioRepository.existsByLogin(request.getLogin())) {
            throw new RuntimeException("Login já está em uso");
        }

        Usuario usuario = new Usuario();
        usuario.setLogin(request.getLogin());
        usuario.setEmail(request.getEmail());
        usuario.setSenhaHash(passwordEncoder.encode(request.getPassword()));
        usuario.setRole(Usuario.Role.USER);

        return usuarioRepository.save(usuario);
    }

    @Transactional
    public JwtResponse registerAndGenerateToken(RegisterRequest request) {
        // Registra o usuário
        Usuario usuario = register(request);
        
        // Gera o token JWT
        String jwt = tokenProvider.generateToken(usuario.getLogin(), usuario.getRole().name());
        
        return new JwtResponse(jwt, "Bearer", usuario.getId(), usuario.getLogin(), 
                usuario.getEmail(), usuario.getRole().name());
    }

    public JwtResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getLogin(), request.getSenha()));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();

        String jwt = tokenProvider.generateToken(userPrincipal.getUsername(), 
                userPrincipal.getAuthorities().iterator().next().getAuthority().replace("ROLE_", ""));

        Usuario usuario = usuarioRepository.findByLogin(userPrincipal.getUsername())
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

        return new JwtResponse(jwt, "Bearer", usuario.getId(), usuario.getLogin(), 
                usuario.getEmail(), usuario.getRole().name());
    }
}

