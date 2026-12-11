-- Tarefa #016: estado de publicação das aulas (RN-006, RN-007, RN-037).
-- Os defaults iniciais marcam como publicadas as aulas já existentes, que eram exibidas no catálogo;
-- em seguida, aulas novas passam a nascer como rascunho.
ALTER TABLE tb_aula
    ADD COLUMN situacao VARCHAR(20) NOT NULL DEFAULT 'PUBLICADO'
        CONSTRAINT ck_tb_aula_situacao CHECK (situacao IN ('RASCUNHO', 'PUBLICADO')),
    ADD COLUMN publicada_em TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    ADD CONSTRAINT ck_tb_aula_publicada_em
        CHECK ((situacao = 'PUBLICADO') = (publicada_em IS NOT NULL));

ALTER TABLE tb_aula
    ALTER COLUMN situacao SET DEFAULT 'RASCUNHO',
    ALTER COLUMN publicada_em DROP DEFAULT;
