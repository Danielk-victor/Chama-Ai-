# Defeitos e correções – Chama Aí

Registro dos defeitos encontrados durante o desenvolvimento e de como foram corrigidos. Os hashes apontam para commits do repositório. Linhas marcadas com **[confirmar]** vêm de memória do desenvolvimento e precisam de conferência do autor (hash do commit ou data) antes da entrega.

| # | Defeito | Como foi percebido | Causa | Correção | Commit / evidência |
|---|---|---|---|---|---|
| D01 | Front-end bloqueado pelo navegador ao abrir por `127.0.0.1` | Erro de CORS no console | Só `localhost:5173` estava liberado em `app.cors.origens` | Origem `http://127.0.0.1:5173` adicionada ao CORS padrão | `8a6dfd0` |
| D02 | Variáveis do arquivo `.env` ignoradas | API subia com valores padrão | O Spring Boot não lê `.env` sozinho | Documentado no README: definir as variáveis no terminal, no IntelliJ ou no `docker compose`; `.env.example` atualizado | README e `.env.example` desta entrega; commit original **[confirmar]** |
| D03 | Falha ao servir o front-end com `python3 -m http.server` | Comando não encontrado | Python ausente no ambiente | README orienta instalar Python 3 ou usar `npx serve -l 5173` | `frontend/README.md` **[confirmar]** |
| D04 | Busca de prestadores inexistente | Front-end recebia 404 em `GET /api/prestadores` | Endpoint ainda não implementado | Implementados `GET /api/prestadores` e `GET /api/prestadores/{id}` com filtros | `0925d8f` |
| D05 | Testes `*IT` não rodavam em `mvn verify` | Revisão do `pom.xml` | O plugin Failsafe não estava declarado; o Surefire só executa `*Test` | `maven-failsafe-plugin` declarado no `pom.xml` | `pom.xml` desta entrega |
| D06 | Perfis em rascunho apareciam na busca por padrão | Revisão da US09 ("somente aprovados") | `app.busca.incluir-rascunhos` era `true` por padrão, por falta de verificação | Padrão `false`; perfil só é publicado ao aprovar o documento; busca exige ao menos um serviço ativo | `application.yml`, `PrestadorPublicoService` |
| D07 | Fluxo de documento ausente (US04 a US06) | Comparação com o Product Backlog | Funcionalidade não implementada | Pacotes `documento` e `admin`, upload validado por conteúdo (JPG, PNG, PDF até 5 MB), consentimento e aprovação/rejeição com motivo | Testes `VerificacaoDocumentoApiIT`, `DocumentoServiceTest`, `AdminServiceTest` |
| D08 | Perfil público sem disponibilidade (US10) | Comparação com a US10 | Só havia a rota de horários livres | `GET /api/prestadores/{id}/disponibilidade` e bloco na tela | `HorariosController` |
| D09 | Mensagem do WhatsApp genérica (US14) | Comparação com a US14 | Texto não citava o serviço | Seletor de serviço e mensagem com o nome do serviço | `frontend/js/views.js` |
| D10 | README citava Lovable/React e Actuator | Revisão da documentação | Texto desatualizado (front em HTML/JS puro; Actuator removido) | README e `frontend/README.md` corrigidos | README desta entrega |
| D11 | Comentários no código | Pedido do autor | Resíduos de comentários e dados de demonstração | Comentários removidos; modo demo (`demo.js`) removido por não ter mais função | Esta entrega |
| D12 | Bloco de documento continuava em "Salve o seu perfil primeiro" depois de salvar o perfil | Relato do autor, com print | O bloco só consultava o perfil ao abrir a página | O bloco passa a recarregar quando o perfil é salvo; CPF incluído como tipo de documento (migração V7) | `documento.js`, `V7__documento_tipo_cpf.sql` |

## Observação sobre migrações Flyway
Os comentários das migrações SQL já aplicadas (`V1` a `V5`) foram mantidos de propósito: alterar uma migração aplicada muda o checksum e o Flyway recusa iniciar em bancos existentes.
