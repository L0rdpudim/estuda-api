package br.com.estuda.apoioestudos.personalizacao.service;

import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.estuda.apoioestudos.common.AcaoNaoPermitidaException;
import br.com.estuda.apoioestudos.common.ConflitoException;
import br.com.estuda.apoioestudos.personalizacao.dto.PreferenciasRequest;
import br.com.estuda.apoioestudos.personalizacao.dto.PreferenciasResponse;
import br.com.estuda.apoioestudos.personalizacao.entity.PreferenciaEstudo;
import br.com.estuda.apoioestudos.personalizacao.entity.SituacaoQuestionario;
import br.com.estuda.apoioestudos.personalizacao.repository.PreferenciaEstudoRepository;
import br.com.estuda.apoioestudos.usuario.entity.TipoPerfil;
import br.com.estuda.apoioestudos.usuario.service.UsuarioAutenticado;

/**
 * Questionário de personalização (#017, RN-017 a RN-019, DT-012). Só estudantes: nada de preferência
 * é gravado para professores (RN-039). Opcional: ignorar não bloqueia nada e pode ser revisto depois.
 */
@Service
@Transactional(readOnly = true)
public class PreferenciaService {

    private final PreferenciaEstudoRepository preferencias;

    public PreferenciaService(PreferenciaEstudoRepository preferencias) {
        this.preferencias = preferencias;
    }

    public PreferenciasResponse consultar(UsuarioAutenticado usuario) {
        exigirEstudante(usuario);
        return preferencias.findById(usuario.id()).map(this::resposta).orElseGet(PreferenciasResponse::pendente);
    }

    /** Responde pela primeira vez ou substitui as respostas anteriores (RN-019). */
    @Transactional
    public PreferenciasResponse responder(UsuarioAutenticado usuario, PreferenciasRequest pedido) {
        exigirEstudante(usuario);
        if (pedido.anoEscolarId() == null) {
            exigir(pedido.disciplinaIds().isEmpty(), "Escolha o ano escolar para indicar disciplinas de interesse.");
        } else {
            exigir(preferencias.ano(pedido.anoEscolarId()).isPresent(), "Ano escolar não encontrado.");
            exigir(pedido.disciplinaIds().isEmpty()
                    || preferencias.disciplinasDoAno(pedido.disciplinaIds(), pedido.anoEscolarId()).size() == pedido.disciplinaIds().size(),
                "As disciplinas de interesse devem ser do ano escolar escolhido.");
        }
        preferencias.travarDoEstudante(usuario.id());
        PreferenciaEstudo preferencia = preferencias.findById(usuario.id()).orElseGet(() -> new PreferenciaEstudo(usuario.id()));
        preferencia.responder(pedido.anoEscolarId(), pedido.disciplinaIds(), pedido.metodologias(), pedido.interesseEnem());
        return resposta(preferencias.saveAndFlush(preferencia));
    }

    /** Ignorar só vale enquanto não respondeu; repetir não muda nada (RN-018). */
    @Transactional
    public void ignorar(UsuarioAutenticado usuario) {
        exigirEstudante(usuario);
        preferencias.travarDoEstudante(usuario.id());
        var atual = preferencias.findById(usuario.id());
        if (atual.isPresent()) {
            if (atual.get().getSituacao() == SituacaoQuestionario.RESPONDIDO) {
                throw new ConflitoException("Você já respondeu o questionário; atualize suas preferências quando quiser.");
            }
            return;
        }
        PreferenciaEstudo preferencia = new PreferenciaEstudo(usuario.id());
        preferencia.ignorar();
        preferencias.saveAndFlush(preferencia);
    }

    private PreferenciasResponse resposta(PreferenciaEstudo p) {
        var ano = p.getAnoEscolarId() == null ? null : preferencias.ano(p.getAnoEscolarId()).orElse(null);
        var disciplinas = p.getDisciplinaIds().isEmpty() || ano == null
            ? List.<PreferenciasResponse.Disciplina>of()
            : preferencias.disciplinasDoAno(p.getDisciplinaIds(), ano.id());
        var metodologias = p.getMetodologias().stream().sorted(Comparator.naturalOrder()).toList();
        return new PreferenciasResponse(p.getSituacao(), ano, disciplinas, metodologias, p.getInteresseEnem(), p.getAtualizadaEm());
    }

    private static void exigirEstudante(UsuarioAutenticado usuario) {
        if (usuario.tipoPerfil() != TipoPerfil.ESTUDANTE) {
            throw new AcaoNaoPermitidaException("O questionário de personalização é para estudantes.");
        }
    }

    private static void exigir(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new IllegalArgumentException(mensagem);
        }
    }
}
