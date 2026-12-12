-- Questionário de personalização (#017, RN-017 a RN-019, DT-012). Uma linha por estudante, criada ao
-- responder ou ignorar; sem linha, o questionário está pendente. A chave é o próprio usuário (1—1).
CREATE TABLE tb_preferencia_estudo (
    usuario_id BIGINT PRIMARY KEY REFERENCES tb_usuario (id),
    situacao VARCHAR(20) NOT NULL,
    ano_escolar_id BIGINT REFERENCES tb_ano_escolar (id),
    interesse_enem BOOLEAN,
    atualizada_em TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT ck_tb_preferencia_estudo_situacao CHECK (situacao IN ('RESPONDIDO', 'IGNORADO')),
    -- Respondido tem o interesse no ENEM; ignorado não guarda respostas.
    CONSTRAINT ck_tb_preferencia_estudo_respostas CHECK (
        (situacao = 'RESPONDIDO' AND interesse_enem IS NOT NULL)
        OR (situacao = 'IGNORADO' AND interesse_enem IS NULL AND ano_escolar_id IS NULL))
);

CREATE TABLE tb_preferencia_disciplina (
    usuario_id BIGINT NOT NULL REFERENCES tb_preferencia_estudo (usuario_id) ON DELETE CASCADE,
    disciplina_id BIGINT NOT NULL REFERENCES tb_disciplina (id),
    PRIMARY KEY (usuario_id, disciplina_id)
);

CREATE TABLE tb_preferencia_metodologia (
    usuario_id BIGINT NOT NULL REFERENCES tb_preferencia_estudo (usuario_id) ON DELETE CASCADE,
    metodologia VARCHAR(30) NOT NULL,
    PRIMARY KEY (usuario_id, metodologia),
    CONSTRAINT ck_tb_preferencia_metodologia CHECK (metodologia IN ('TEXTO', 'VIDEO', 'ATIVIDADES_PRATICAS'))
);
