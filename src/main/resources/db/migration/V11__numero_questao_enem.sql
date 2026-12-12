-- Tarefa #013: número da questão na prova do ENEM, que dá a ordem da prova completa (RN-029).
-- A coluna "ordem" já existia para as questões de aula; agora vale também para as do ENEM,
-- é obrigatória nelas e não se repete dentro da mesma prova.

ALTER TABLE tb_questao DROP CONSTRAINT ck_tb_questao_ordem;

ALTER TABLE tb_questao
    ADD CONSTRAINT ck_tb_questao_ordem
        CHECK (ordem IS NULL OR (ordem > 0 AND (aula_id IS NOT NULL OR prova_enem_id IS NOT NULL))),
    ADD CONSTRAINT ck_tb_questao_enem_numero CHECK (uso <> 'ENEM' OR ordem IS NOT NULL),
    ADD CONSTRAINT uk_tb_questao_prova_numero UNIQUE (prova_enem_id, ordem);
