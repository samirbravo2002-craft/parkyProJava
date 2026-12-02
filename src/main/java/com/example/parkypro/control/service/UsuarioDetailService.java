package com.example.parkypro.control.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsPasswordService;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.parkypro.control.dao.UsuarioDao;
import com.example.parkypro.control.domain.Usuario;
import com.example.parkypro.shared.util.Texto;


@Service
public class UsuarioDetailService implements UserDetailsService, UserDetailsPasswordService {

    @Autowired
    private UsuarioDao usuarioDao;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String correo) throws UsernameNotFoundException {

        Usuario usuario = usuarioDao.findFirstByCorreoIgnoreCase(correo == null ? "" : correo.trim())
                .orElseThrow(() -> new UsernameNotFoundException("No existe el usuario: " + correo));

        String rol = Texto.normalizarRol(usuario.getRol() == null ? null : usuario.getRol().getNombre());
        if (!rol.equals("ADMINISTRADOR") && !rol.equals("CONTROLADOR")) {
            throw new UsernameNotFoundException("El usuario no tiene acceso al módulo de control: " + correo);
        }
        if (usuario.getContrasenia() == null || usuario.getContrasenia().isBlank()) {
            throw new UsernameNotFoundException("El usuario no tiene contraseña: " + correo);
        }

        return User.withUsername(usuario.getCorreo())
                .password(usuario.getContrasenia())
                .authorities("ROLE_" + rol)                 // ROLE_ADMINISTRADOR o ROLE_CONTROLADOR
                .disabled(!usuario.isActivo())              // estado_usuario = false -> no puede entrar
                .build();
    }

    // Guarda la contraseña en BCrypt cuando estaba en texto plano
    @Override
    @Transactional
    public UserDetails updatePassword(UserDetails user, String nuevaClaveCodificada) {
        usuarioDao.findFirstByCorreoIgnoreCase(user.getUsername()).ifPresent(u -> {
            u.setContrasenia(nuevaClaveCodificada);
            usuarioDao.save(u);
        });
        return User.withUserDetails(user).password(nuevaClaveCodificada).build();
    }
}
