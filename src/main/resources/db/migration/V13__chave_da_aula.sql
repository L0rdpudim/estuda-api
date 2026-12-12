-- Identificador estável da aula para o site (#024): o frontend escolhe a apresentação da aula (teoria,
-- simulações) por esta chave, que não muda entre bancos, ao contrário do id. Opcional: aulas sem
-- apresentação própria usam a página padrão com os materiais.
ALTER TABLE tb_aula
    ADD COLUMN chave VARCHAR(60),
    ADD CONSTRAINT uk_tb_aula_chave UNIQUE (chave),
    ADD CONSTRAINT ck_tb_aula_chave CHECK (chave ~ '^[a-z0-9]+(-[a-z0-9]+)*$');
