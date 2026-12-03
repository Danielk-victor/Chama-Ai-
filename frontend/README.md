# Front-end Chama Aí

Site responsivo (mobile e desktop) em **HTML + CSS + JavaScript puro**, sem build e sem dependências. Consome a API REST Java; cores: branco, azul e preto.

## Como rodar
1. Suba a API (`mvn spring-boot:run`, porta 8080).
2. Nesta pasta: `python3 -m http.server 5173` (ou `npx serve -l 5173`).
3. Abra http://localhost:5173

A porta **5173** já é a origem liberada no CORS do backend (`CORS_ORIGENS`). Para outra porta/domínio, ajuste `CORS_ORIGENS` no `.env` da API.

## Configuração
`config.js`: `API_URL` (endereço da API) e `MODO_DEMO`.

## Telas e endpoints usados
| Tela (rota) | Endpoints |
|---|---|
| Início `#/` | `GET /api/categorias`, `GET /api/cidades?busca=` |
| Cadastro `#/cadastro` | `POST /api/auth/cadastro`, depois `POST /api/auth/login` |
| Login `#/login` | `POST /api/auth/login`, `GET /api/auth/me` |
| Painel do prestador `#/painel` | `GET/PUT /api/prestador/perfil`, `GET/POST/PUT/DELETE /api/prestador/servicos` |
| Conta `#/conta` | `GET /api/auth/me` |
| Resultados `#/buscar` e Perfil `#/prestador/:id` | `GET /api/prestadores` e `GET /api/prestadores/{id}` |

O JWT fica no `localStorage` e vai em `Authorization: Bearer`. Sessão expirada (401) leva ao login.

## O que falta no backend
Agendamento, envio de documento e área admin (protótipos P04, P07, P10, P11) ainda não têm API e não foram implementados no front.

`MODO_DEMO` em `config.js` mostra perfis fictícios só se `GET /api/prestadores` responder 404.
