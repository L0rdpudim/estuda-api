-- Perfil interno de administração (RN-036). Só o professor tem status de validação.
ALTER TABLE tb_perfil_usuario
    DROP CONSTRAINT ck_tb_perfil_usuario_tipo,
    DROP CONSTRAINT ck_tb_perfil_usuario_validacao,
    ADD CONSTRAINT ck_tb_perfil_usuario_tipo
        CHECK (tipo_perfil IN ('ESTUDANTE', 'PROFESSOR', 'ADMINISTRACAO')),
    ADD CONSTRAINT ck_tb_perfil_usuario_validacao
        CHECK (
            (tipo_perfil = 'PROFESSOR') = (status_validacao_professor IS NOT NULL)
            AND (status_validacao_professor IS NULL
                OR status_validacao_professor IN ('PENDENTE', 'VALIDADO', 'REJEITADO'))
        );

-- Auditoria das ações administrativas (RN-011, RN-014): quem, o quê, sobre o quê e quando.
-- responsavel_id nulo indica ação de script interno (detalhe registra a origem).
CREATE TABLE tb_auditoria_administrativa (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    responsavel_id BIGINT REFERENCES tb_usuario (id),
    acao VARCHAR(40) NOT NULL,
    alvo_id BIGINT,
    detalhe VARCHAR(500),
    registrado_em TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Registro imutável: nem a aplicação nem um erro de código alteram ou apagam o histórico.
CREATE FUNCTION fn_auditoria_somente_insercao() RETURNS trigger AS $$
BEGIN
    RAISE EXCEPTION 'A auditoria administrativa não pode ser alterada nem excluída.';
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER tg_auditoria_somente_insercao
    BEFORE UPDATE OR DELETE ON tb_auditoria_administrativa
    FOR EACH ROW EXECUTE FUNCTION fn_auditoria_somente_insercao();
