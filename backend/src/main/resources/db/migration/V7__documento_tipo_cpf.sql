ALTER TABLE documento_identificacao DROP CONSTRAINT ck_doc_tipo;
ALTER TABLE documento_identificacao ADD CONSTRAINT ck_doc_tipo CHECK (tipo_documento IN ('CPF', 'RG', 'CNH', 'OUTRO'));
