package com.montadorpc.conta;

import java.util.Locale;
import java.util.Optional;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ContaService {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder senhas;
    private final AuthenticationManager autenticador;
    private final LimiteDeTentativas limite;

    public ContaService(UsuarioRepository usuarios, PasswordEncoder senhas, AuthenticationManager autenticador,
                        LimiteDeTentativas limite) {
        this.usuarios = usuarios;
        this.senhas = senhas;
        this.autenticador = autenticador;
        this.limite = limite;
    }

    static String normalizar(String email) {
        return email == null ? null : email.strip().toLowerCase(Locale.ROOT);
    }

    /** Cria a conta e já devolve a pessoa autenticada. */
    public Authentication criar(CadastroRequest pedido) {
        if (usuarios.existsByEmail(pedido.email())) {
            throw emailRepetido();
        }
        Usuario usuario = new Usuario(pedido.nome(), pedido.email(), senhas.encode(pedido.senha()));
        try {
            usuarios.saveAndFlush(usuario);
        } catch (DataIntegrityViolationException e) { // dois cadastros iguais ao mesmo tempo
            throw emailRepetido();
        }
        return autenticador.authenticate(credenciais(pedido.email(), pedido.senha()));
    }

    /** Erra do mesmo jeito, e no mesmo tempo, com senha errada ou e-mail sem conta. */
    public Authentication entrar(EntradaRequest pedido) {
        return conferir(normalizar(pedido.email()), pedido.senha());
    }

    /** As montagens salvas vão junto, pelo ON DELETE CASCADE do banco. */
    public void apagar(ContaLogada conta, ExclusaoRequest pedido) {
        try {
            conferir(conta.getUsername(), pedido.senha());
        } catch (BadCredentialsException e) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, "A senha não confere.");
        }
        usuarios.deleteById(conta.getId());
    }

    /** A conta da sessão, se ela ainda existir: pode ter sido apagada em outro navegador. */
    public Optional<ContaLogada> atual(ContaLogada conta) {
        return Optional.ofNullable(conta).filter(c -> usuarios.existsById(c.getId()));
    }

    private Authentication conferir(String email, String senha) {
        limite.contar(email);
        Authentication pessoa = autenticador.authenticate(credenciais(email, senha));
        limite.zerar(email);
        return pessoa;
    }

    private static Authentication credenciais(String email, String senha) {
        return UsernamePasswordAuthenticationToken.unauthenticated(email, senha);
    }

    private static ResponseStatusException emailRepetido() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "Já existe uma conta com esse e-mail.");
    }
}
