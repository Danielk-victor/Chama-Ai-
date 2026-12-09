# Chama Aí

Plataforma que conecta prestadores de serviço do interior a contratantes: perfil, valores, disponibilidade, agendamento e WhatsApp. O administrador verifica o documento do prestador antes de publicar o perfil.

Autor: Daniel Victor Bezerra · https://github.com/Danielk-victor/Chama-Ai-

## Estrutura

- `backend/`: API Java 21, Spring Boot 3.5, PostgreSQL
- `frontend/`: HTML, CSS e JavaScript puro
- `docs/`: artefatos, plano de testes, registro de IA

## Executar

```bash
docker compose up -d banco
cd backend && mvn spring-boot:run
```

Em outro terminal:

```bash
cd frontend && python -m http.server 5173
```

- Site: http://localhost:5173
- Swagger: http://localhost:8080/swagger-ui.html
- Testes: `mvn verify` em `backend/`

## Admin

Criado na primeira execução: `admin@chamaai.com.br` / `Chama@2026`. Troque com `ADMIN_EMAIL` e `ADMIN_SENHA`.

Variáveis de ambiente: ver `.env.example`. O Spring não lê o `.env`; defina no terminal ou no IntelliJ.

## Fluxo

1. Prestador se cadastra, monta o perfil e envia o documento.
2. Admin aprova em `#/admin`.
3. Contratante busca, chama no WhatsApp ou agenda.

Nunca versione documentos reais.
