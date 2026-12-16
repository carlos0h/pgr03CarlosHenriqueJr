-- perfil de acesso: quem se cadastra pela tela e USUARIO; o ADMIN e promovido direto no banco
ALTER TABLE usuarios ADD COLUMN perfil VARCHAR(20) NOT NULL DEFAULT 'USUARIO';
ALTER TABLE usuarios ADD CONSTRAINT ck_usuarios_perfil CHECK (perfil IN ('ADMIN', 'USUARIO'));