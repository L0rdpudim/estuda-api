-- Usuários de banco com permissões mínimas por instância (#026, RN-036).
-- Rodar como dono do banco DEPOIS das migrations, e de novo a cada migration nova
-- (as permissões valem para as tabelas existentes). Idempotente.
-- Senhas não ficam neste arquivo: defina depois com \password estuda_publico e \password estuda_admin.
--
-- Uso: psql -U postgres -d estuda -f scripts/db/usuarios-banco.sql
-- As instâncias passam a usar DB_USERNAME=estuda_publico (pública) e
-- ADMIN_DB_USERNAME=estuda_admin (administrativa), com FLYWAY_ENABLED=false:
-- migrations e o comando criar-admin rodam com o dono do banco, na etapa de implantação.

DO $$
BEGIN
    IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'estuda_publico') THEN
        CREATE ROLE estuda_publico LOGIN;
    END IF;
    IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'estuda_admin') THEN
        CREATE ROLE estuda_admin LOGIN;
    END IF;
    EXECUTE format('GRANT CONNECT ON DATABASE %I TO estuda_publico, estuda_admin', current_database());
END
$$;

-- Parte do zero a cada execução: nada além do que está listado abaixo.
REVOKE ALL ON ALL TABLES IN SCHEMA public FROM estuda_publico, estuda_admin;
REVOKE ALL ON ALL SEQUENCES IN SCHEMA public FROM estuda_publico, estuda_admin;
GRANT USAGE ON SCHEMA public TO estuda_publico, estuda_admin;

-- Instância pública: cadastro e login; catálogo e questões só leitura (o gabarito é lido só pela correção); nenhum acesso à auditoria.
-- O perfil é só inserido: quem muda o status de validação é a instância administrativa (#014).
GRANT SELECT, INSERT, UPDATE ON tb_usuario TO estuda_publico;
GRANT SELECT, INSERT ON tb_perfil_usuario TO estuda_publico;
GRANT SELECT ON tb_etapa_ensino, tb_ano_escolar, tb_disciplina, tb_aula, tb_material_didatico,
    tb_prova_enem, tb_questao TO estuda_publico;
-- Tentativas (#011): inclusão e leitura; UPDATE só para finalizar (os gatilhos da V10 barram o resto).
GRANT SELECT, INSERT ON tb_tentativa_questao, tb_resposta_tentativa TO estuda_publico;
GRANT SELECT, INSERT, UPDATE ON tb_tentativa TO estuda_publico;
-- Validação docente (#014, RN-015/RN-016): o professor envia e cancela, mas não aprova (sem as colunas
-- da análise) nem lê os documentos (só id e solicitação, para a contagem); ao cancelar, só apaga o conteúdo.
GRANT SELECT, INSERT ON tb_solicitacao_validacao TO estuda_publico;
GRANT UPDATE (situacao, documentos_excluidos_em) ON tb_solicitacao_validacao TO estuda_publico;
GRANT INSERT ON tb_documento_validacao TO estuda_publico;
GRANT SELECT (id, solicitacao_id) ON tb_documento_validacao TO estuda_publico;
GRANT UPDATE (chave_cifrada, conteudo_cifrado) ON tb_documento_validacao TO estuda_publico;
-- Preferências do questionário (#017): o estudante responde, ignora e atualiza; atualizar troca as listas
-- (DELETE só nas tabelas das listas). A administração não lê preferências: não precisa delas.
GRANT SELECT, INSERT, UPDATE ON tb_preferencia_estudo TO estuda_publico;
GRANT SELECT, INSERT, DELETE ON tb_preferencia_disciplina, tb_preferencia_metodologia TO estuda_publico;
GRANT USAGE ON ALL SEQUENCES IN SCHEMA public TO estuda_publico;

-- Instância administrativa: consulta contas e atualiza perfis (validação de professores, #014);
-- auditoria só inclusão e leitura (o gatilho da V7 já recusa UPDATE/DELETE); catálogo leitura.
GRANT SELECT, UPDATE ON tb_usuario, tb_perfil_usuario TO estuda_admin;
GRANT SELECT, INSERT ON tb_auditoria_administrativa TO estuda_admin;
GRANT SELECT ON tb_etapa_ensino, tb_ano_escolar, tb_disciplina, tb_aula, tb_material_didatico,
    tb_prova_enem, tb_questao TO estuda_admin;
GRANT SELECT ON tb_tentativa, tb_tentativa_questao, tb_resposta_tentativa TO estuda_admin;
-- Análise da validação docente: lê tudo; decide; apaga o conteúdo vencido (o gatilho da V12 barra o resto).
GRANT SELECT ON tb_solicitacao_validacao, tb_documento_validacao TO estuda_admin;
GRANT UPDATE (situacao, analisada_em, analisada_por, motivo_recusa, observacao, documentos_excluidos_em)
    ON tb_solicitacao_validacao TO estuda_admin;
GRANT UPDATE (chave_cifrada, conteudo_cifrado) ON tb_documento_validacao TO estuda_admin;
GRANT USAGE ON ALL SEQUENCES IN SCHEMA public TO estuda_admin;
