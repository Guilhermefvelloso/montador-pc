package com.montadorpc.conta;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/** Como o Spring Security acha a conta na hora do login. */
@Service
class ContaPorEmail implements UserDetailsService {

    private final UsuarioRepository usuarios;

    ContaPorEmail(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    @Override
    public UserDetails loadUserByUsername(String email) {
        return usuarios.findByEmail(email).map(ContaLogada::new)
                .orElseThrow(() -> new UsernameNotFoundException("Conta não encontrada"));
    }
}
