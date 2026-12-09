# Front-end Chama Aí

Site responsivo (mobile e desktop) em **HTML + CSS + JavaScript puro**, sem build e sem dependências. Consome a API REST Java. Foi desenvolvido com apoio do Claude (o plano inicial previa o Lovable, que não foi usado; veja o registro de IA em `docs/`).

## Como rodar
1. Suba a API (`mvn spring-boot:run`, porta 8080).
2. Nesta pasta: `python3 -m http.server 5173` (ou `npx serve -l 5173`).
3. Abra http://localhost:5173

A porta **5173** já é a origem liberada no CORS do backend (`CORS_ORIGENS`), tanto para `localhost` quanto para `127.0.0.1`. Para outra porta ou domínio, ajuste `CORS_ORIGENS` na API.

## Configuração
`config.js`: `API_URL` (endereço da API).

## Telas e endpoints usados
| Tela (rota) | Endpoints |
|---|---|
| Início `#/` | `GET /api/categorias`, `GET /api/cidades?busca=` |
| Cadastro `#/cadastro` | `POST /api/auth/cadastro`, depois `POST /api/auth/login` |
| Login `#/login` | `POST /api/auth/login`, `GET /api/auth/me` |
| Resultados `#/buscar` | `GET /api/prestadores` |
| Perfil público `#/prestador/:id` | `GET /api/prestadores/{id}`, `/disponibilidade`, `/horarios`, `POST /api/agendamentos`, link `wa.me` |
| Painel do prestador `#/painel` | perfil, serviços, `GET/POST /api/prestador/documento`, `GET/PUT /api/prestador/disponibilidade` |
| Agendamentos `#/agendamentos` | `GET /api/agendamentos`, `PATCH /api/agendamentos/{id}/{confirmar,recusar,cancelar,concluir}` |
| Conversa `#/conversa/:id` | `GET/POST /api/agendamentos/{id}/mensagens` |
| Verificação (admin) `#/admin` | `GET /api/admin/documentos`, `GET .../{id}/arquivo`, `PATCH .../{id}/{aprovar,rejeitar}` |
| Conta `#/conta` | `GET /api/auth/me` |

O JWT fica no `localStorage` e vai em `Authorization: Bearer`. Sessão expirada (401) leva ao login.
