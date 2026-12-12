-- Revisão da #015: o gatilho por linha da V7 não dispara em TRUNCATE, que apagaria a auditoria
-- inteira. Este gatilho por comando fecha a brecha (RN-011, RN-014).
CREATE TRIGGER tg_auditoria_sem_truncate
    BEFORE TRUNCATE ON tb_auditoria_administrativa
    FOR EACH STATEMENT EXECUTE FUNCTION fn_auditoria_somente_insercao();
