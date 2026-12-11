-- URLs de materiais aceitam apenas http(s): esquemas como javascript: e data: permitiriam XSS
-- no frontend. A regra fica no banco porque conteúdos também podem ser inseridos por SQL.
ALTER TABLE tb_material_didatico
    ADD CONSTRAINT ck_tb_material_didatico_url_http
        CHECK (url IS NULL OR url ~* '^https?://\S+$');
