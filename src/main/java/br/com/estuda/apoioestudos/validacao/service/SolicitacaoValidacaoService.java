package br.com.estuda.apoioestudos.validacao.service;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import br.com.estuda.apoioestudos.common.AcaoNaoPermitidaException;
import br.com.estuda.apoioestudos.common.ConflitoException;
import br.com.estuda.apoioestudos.common.RecursoNaoEncontradoException;
import br.com.estuda.apoioestudos.usuario.entity.StatusValidacaoProfessor;
import br.com.estuda.apoioestudos.usuario.entity.TipoPerfil;
import br.com.estuda.apoioestudos.usuario.service.UsuarioAutenticado;
import br.com.estuda.apoioestudos.validacao.dto.SolicitacaoValidacaoResponse;
import br.com.estuda.apoioestudos.validacao.entity.DocumentoValidacao;
import br.com.estuda.apoioestudos.validacao.entity.SituacaoSolicitacao;
import br.com.estuda.apoioestudos.validacao.entity.SolicitacaoValidacao;
import br.com.estuda.apoioestudos.validacao.entity.TipoDocumento;
import br.com.estuda.apoioestudos.validacao.repository.DocumentoValidacaoRepository;
import br.com.estuda.apoioestudos.validacao.repository.SolicitacaoValidacaoRepository;

/** Lado do professor (API pública): envia, acompanha e cancela a comprovação docente (RN-012, R1 a R9). */
@Service
public class SolicitacaoValidacaoService {

    public static final int MAXIMO_ARQUIVOS = 3;
    public static final int TAMANHO_MAXIMO = 5 * 1024 * 1024;

    private final SolicitacaoValidacaoRepository solicitacoes;
    private final DocumentoValidacaoRepository documentos;
    private final CifraDeDocumentos cifra;

    public SolicitacaoValidacaoService(SolicitacaoValidacaoRepository solicitacoes,
        DocumentoValidacaoRepository documentos, CifraDeDocumentos cifra) {
        this.solicitacoes = solicitacoes;
        this.documentos = documentos;
        this.cifra = cifra;
    }

    @Transactional
    public SolicitacaoValidacaoResponse enviar(UsuarioAutenticado professor, TipoDocumento tipo,
        List<MultipartFile> arquivos) {
        exigirProfessor(professor);
        if (professor.statusValidacaoProfessor() == StatusValidacaoProfessor.VALIDADO) {
            throw new ConflitoException("Sua conta de professor já está validada.");
        }
        if (tipo == null) {
            throw new IllegalArgumentException("Informe o tipo do documento.");
        }
        if (arquivos == null || arquivos.isEmpty() || arquivos.size() > MAXIMO_ARQUIVOS) {
            throw new IllegalArgumentException("Envie de 1 a " + MAXIMO_ARQUIVOS + " arquivos.");
        }
        // Lê e confere tudo antes de gravar: um arquivo inválido recusa o envio inteiro.
        List<byte[]> conteudos = arquivos.stream().map(SolicitacaoValidacaoService::ler).toList();
        List<TipoArquivo> tipos = conteudos.stream().map(conteudo -> TipoArquivo.detectar(conteudo)
            .orElseThrow(() -> new IllegalArgumentException("Envie arquivos PDF, JPG ou PNG."))).toList();

        if (solicitacoes.existsByProfessorIdAndSituacao(professor.id(), SituacaoSolicitacao.PENDENTE)) {
            throw new ConflitoException("Você já tem uma solicitação aguardando análise.");
        }
        SolicitacaoValidacao solicitacao;
        try {
            solicitacao = solicitacoes.saveAndFlush(new SolicitacaoValidacao(professor.id(), tipo));
        } catch (DataIntegrityViolationException e) {
            // Dois envios simultâneos: o índice de uma pendente por professor segura o segundo.
            throw new ConflitoException("Você já tem uma solicitação aguardando análise.");
        }
        List<DocumentoValidacao> cifrados = new ArrayList<>();
        for (int i = 0; i < conteudos.size(); i++) {
            byte[] conteudo = conteudos.get(i);
            String hash = CifraDeDocumentos.sha256(conteudo);
            var cifrado = cifra.cifrar(conteudo, hash);
            cifrados.add(new DocumentoValidacao(solicitacao.getId(), tipos.get(i).mime, conteudo.length, hash,
                cifrado.chave(), cifrado.conteudo()));
        }
        documentos.saveAllAndFlush(cifrados);
        return SolicitacaoValidacaoResponse.de(solicitacao, conteudos.size());
    }

    @Transactional(readOnly = true)
    public List<SolicitacaoValidacaoResponse> minhas(UsuarioAutenticado professor) {
        exigirProfessor(professor);
        var lista = solicitacoes.findByProfessorIdOrderByIdDesc(professor.id());
        Map<Long, Long> quantidades = new HashMap<>();
        if (!lista.isEmpty()) {
            documentos.contarPorSolicitacao(lista.stream().map(SolicitacaoValidacao::getId).toList())
                .forEach(linha -> quantidades.put((Long) linha[0], (Long) linha[1]));
        }
        return lista.stream().map(s -> SolicitacaoValidacaoResponse.de(s, quantidades.getOrDefault(s.getId(), 0L)))
            .toList();
    }

    /** Cancelar apaga os documentos na hora (R7). Solicitação de outro professor responde 404. */
    @Transactional
    public SolicitacaoValidacaoResponse cancelar(UsuarioAutenticado professor, Long id) {
        exigirProfessor(professor);
        var solicitacao = solicitacoes.travar(id).filter(s -> s.getProfessorId().equals(professor.id()))
            .orElseThrow(() -> new RecursoNaoEncontradoException("Solicitação não encontrada."));
        solicitacao.cancelar();
        int apagados = documentos.apagarConteudo(id);
        return SolicitacaoValidacaoResponse.de(solicitacao, apagados);
    }

    private static void exigirProfessor(UsuarioAutenticado usuario) {
        if (usuario.tipoPerfil() != TipoPerfil.PROFESSOR) {
            throw new AcaoNaoPermitidaException("Só professores enviam comprovação docente.");
        }
    }

    private static byte[] ler(MultipartFile arquivo) {
        if (arquivo.isEmpty() || arquivo.getSize() > TAMANHO_MAXIMO) {
            throw new IllegalArgumentException("Cada arquivo deve ter até 5 MB.");
        }
        try {
            return arquivo.getBytes();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
