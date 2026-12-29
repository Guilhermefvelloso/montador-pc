package com.montadorpc.salvas;

import java.util.List;
import java.util.stream.IntStream;

import com.montadorpc.conta.UsuarioRepository;
import com.montadorpc.montagem.MontagemService;
import com.montadorpc.montagem.MontagemService.MontagemGuardada;
import com.montadorpc.montagem.Selecao;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class MontagemSalvaService {

    private final MontagemSalvaRepository salvas;
    private final UsuarioRepository usuarios;
    private final MontagemService montagens;

    MontagemSalvaService(MontagemSalvaRepository salvas, UsuarioRepository usuarios, MontagemService montagens) {
        this.salvas = salvas;
        this.usuarios = usuarios;
        this.montagens = montagens;
    }

    /** Da mexida por último para a mais antiga. */
    @Transactional(readOnly = true)
    public List<MontagemSalvaResponse> listar(Long usuarioId) {
        List<MontagemSalva> lista = salvas.findAllByUsuarioIdOrderByAtualizadaEmDescIdDesc(usuarioId);
        List<MontagemGuardada> guardadas = montagens.conferirGuardadas(
                lista.stream().map(MontagemSalva::getPecas).toList());
        return IntStream.range(0, lista.size())
                .mapToObj(i -> MontagemSalvaResponse.de(lista.get(i), guardadas.get(i)))
                .toList();
    }

    @Transactional(readOnly = true)
    public MontagemSalvaResponse abrir(Long usuarioId, Long id) {
        return responder(buscar(usuarioId, id));
    }

    public MontagemSalvaResponse salvarNova(Long usuarioId, SalvarRequest pedido) {
        conferirPecas(pedido.pecas());
        if (!usuarios.existsById(usuarioId)) { // a conta foi apagada em outro navegador
            throw new AuthenticationCredentialsNotFoundException("A conta não existe mais");
        }
        return responder(salvas.save(new MontagemSalva(usuarioId, pedido.nome(), pedido.pecas())));
    }

    public MontagemSalvaResponse salvarPorCima(Long usuarioId, Long id, SalvarRequest pedido) {
        MontagemSalva salva = buscar(usuarioId, id);
        conferirPecas(pedido.pecas());
        salva.salvarPorCima(pedido.nome(), pedido.pecas());
        return responder(salva);
    }

    public MontagemSalvaResponse renomear(Long usuarioId, Long id, RenomearRequest pedido) {
        MontagemSalva salva = buscar(usuarioId, id);
        salva.renomear(pedido.nome());
        return responder(salva);
    }

    public void apagar(Long usuarioId, Long id) {
        salvas.delete(buscar(usuarioId, id));
    }

    /** A de outra pessoa responde igual à que não existe. */
    private MontagemSalva buscar(Long usuarioId, Long id) {
        return salvas.findByIdAndUsuarioId(id, usuarioId).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Essa montagem não existe ou não é sua."));
    }

    /** Montagem pela metade ou que não combina pode ser salva; vazia ou com código errado, não. */
    private void conferirPecas(Selecao pecas) {
        if (pecas.codigos().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT,
                    "Escolha pelo menos uma peça antes de salvar.");
        }
        montagens.verificar(pecas);
    }

    private MontagemSalvaResponse responder(MontagemSalva salva) {
        return MontagemSalvaResponse.de(salva, montagens.conferirGuardadas(List.of(salva.getPecas())).getFirst());
    }
}
