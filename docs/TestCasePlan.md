# TestCasePlan – Chama Aí

Plano de casos de teste do MVP. Os casos **automatizados** correspondem 1 a 1 aos métodos JUnit do repositório (`mvn verify` em `backend/`). Os casos **manuais** cobrem o front-end e devem ser executados no navegador.

**Como preencher:** execute cada caso, marque o resultado (Passou / Falhou), anote a data e guarde a evidência (print do IntelliJ ou do GitHub Actions, para os automatizados; print da tela, para os manuais) na pasta `docs/evidencias/`. Este arquivo não traz resultados preenchidos: eles só valem se vierem da sua execução.

**Critério de aprovação geral:** `mvn verify` termina com `BUILD SUCCESS` (0 falhas, 0 erros) e todos os casos manuais marcados como Passou.

**Ambiente:** Java 21, Maven 3.9, H2 em memória (automatizados); API em `localhost:8080` com PostgreSQL e front-end em `localhost:5173` (manuais). Dados de teste sempre fictícios; nenhum documento real é usado.

## 1. Casos automatizados (JUnit)
Total: 146 casos.

### AgendamentoApiIT – Fluxo HTTP de disponibilidade, agendamento e chat (US08, US11 a US13)

| ID | Método | Resultado esperado (resumo do cenário) | Resultado obtido | Data | Evidência |
|---|---|---|---|---|---|
| CT-A01 | `horariosLivres_saoPublicosEVemDaFaixaDoPrestador` | horarios livres → sao publicos eVem da faixa do prestador |  |  |  |
| CT-A02 | `horariosDePrestadorInexistente_HTTP 404` | horarios de prestador inexistente → HTTP 404 |  |  |  |
| CT-A03 | `contratanteSolicita_ficaPendente` | contratante solicita → fica pendente |  |  |  |
| CT-A04 | `horarioForaDaDisponibilidade_HTTP 400` | horario fora da disponibilidade → HTTP 400 |  |  |  |
| CT-A05 | `prestadorNaoSolicitaAgendamento_HTTP 403` | prestador nao solicita agendamento → HTTP 403 |  |  |  |
| CT-A06 | `semToken_HTTP 401` | sem token → HTTP 401 |  |  |  |
| CT-A07 | `contratanteNaoConfirma_HTTP 403` | contratante nao confirma → HTTP 403 |  |  |  |
| CT-A08 | `prestadorConfirma_eOHorarioSaiDaLista` | prestador confirma → e oHorario sai da lista |  |  |  |
| CT-A09 | `duasSolicitacoesNoMesmoHorario_soUmaPodeSerConfirmada` | duas solicitacoes no mesmo horario → so uma pode ser confirmada |  |  |  |
| CT-A10 | `confirmarDuasVezes_HTTP 409` | confirmar duas vezes → HTTP 409 |  |  |  |
| CT-A11 | `cadaUmVeSoOsSeusAgendamentos` | cada um ve so os seus agendamentos |  |  |  |
| CT-A12 | `prestadorRecusa_eDepoisNaoConfirma` | prestador recusa → e depois nao confirma |  |  |  |
| CT-A13 | `prestadorConcluiSoDepoisDeConfirmar` | prestador conclui so depois de confirmar |  |  |  |
| CT-A14 | `cancelar_encerraAConversa` | cancelar → encerra aConversa |  |  |  |
| CT-A15 | `chat_contratanteEPrestadorConversam` | chat → contratante ePrestador conversam |  |  |  |
| CT-A16 | `chat_terceiroNaoLeNemEscreve` | chat → terceiro nao le nem escreve |  |  |  |
| CT-A17 | `chat_mensagemVazia_HTTP 400` | chat → mensagem vazia HTTP 400 |  |  |  |
| CT-A18 | `disponibilidade_faixasSobrepostasSaoRecusadas` | disponibilidade → faixas sobrepostas sao recusadas |  |  |  |
| CT-A19 | `disponibilidade_formatoDeHoraInvalido_HTTP 400` | disponibilidade → formato de hora invalido HTTP 400 |  |  |  |
| CT-A20 | `disponibilidade_contratanteNaoAcessa` | disponibilidade → contratante nao acessa |  |  |  |

### BuscaApiIT – Busca pública e perfil público (US09, US10, US14)

| ID | Método | Resultado esperado (resumo do cenário) | Resultado obtido | Data | Evidência |
|---|---|---|---|---|---|
| CT-A21 | `buscaEPublica_listaPrestadorEmRascunho_semSeloDeVerificado` | busca ePublica → lista prestador em rascunho sem selo de verificado |  |  |  |
| CT-A22 | `filtraPorCategoria` | filtra por categoria |  |  |  |
| CT-A23 | `filtraPorCidade_baseOuRegiaoAtendida` | filtra por cidade → base ou regiao atendida |  |  |  |
| CT-A24 | `detalhe_trazWhatsappComDdiEServicos` | detalhe → traz whatsapp com ddi eServicos |  |  |  |
| CT-A25 | `detalheInexistente_HTTP 404` | detalhe inexistente → HTTP 404 |  |  |  |

### ChamaAiApplicationTests – Contexto Spring carrega

| ID | Método | Resultado esperado (resumo do cenário) | Resultado obtido | Data | Evidência |
|---|---|---|---|---|---|
| CT-A26 | `contextoCarrega` | contexto carrega |  |  |  |

### FluxoApiIT – Fluxo HTTP de cadastro, login, perfil e serviços (US01 a US03, US07)

| ID | Método | Resultado esperado (resumo do cenário) | Resultado obtido | Data | Evidência |
|---|---|---|---|---|---|
| CT-A27 | `cadastroValido_HTTP 201_semExporSenha` | cadastro valido → HTTP 201 sem expor senha |  |  |  |
| CT-A28 | `cadastroComEmailRepetido_HTTP 409` | cadastro com email repetido → HTTP 409 |  |  |  |
| CT-A29 | `cadastroComSenhaCurta_HTTP 400` | cadastro com senha curta → HTTP 400 |  |  |  |
| CT-A30 | `cadastroComoAdmin_HTTP 400` | cadastro como admin → HTTP 400 |  |  |  |
| CT-A31 | `loginComSenhaErrada_HTTP 401` | login com senha errada → HTTP 401 |  |  |  |
| CT-A32 | `meSemToken_HTTP 401` | me sem token → HTTP 401 |  |  |  |
| CT-A33 | `meComTokenValido_retornaOUsuario` | me com token valido → retorna oUsuario |  |  |  |
| CT-A34 | `meComTokenInvalido_HTTP 401` | me com token invalido → HTTP 401 |  |  |  |
| CT-A35 | `contratanteNaoAcessaAreaDoPrestador_HTTP 403` | contratante nao acessa area do prestador → HTTP 403 |  |  |  |
| CT-A36 | `areaDoPrestadorSemToken_HTTP 401` | area do prestador sem token → HTTP 401 |  |  |  |
| CT-A37 | `listasPublicasNaoExigemLogin` | listas publicas nao exigem login |  |  |  |
| CT-A38 | `prestadorCriaPerfil_ficaEmRascunho` | prestador cria perfil → fica em rascunho |  |  |  |
| CT-A39 | `servicoSemPerfilCriado_HTTP 400` | servico sem perfil criado → HTTP 400 |  |  |  |
| CT-A40 | `prestadorGerenciaServicos` | prestador gerencia servicos |  |  |  |
| CT-A41 | `buscaDeCidadePorParteDoNome_filtraSemDiferenciarMaiusculas` | busca de cidade por parte do nome → filtra sem diferenciar maiusculas |  |  |  |
| CT-A42 | `cadastroComCidadePorNomeEUf_semAcentoEEmMinusculas_HTTP 201` | cadastro com cidade por nome eUf → sem acento eEm minusculas HTTP 201 |  |  |  |
| CT-A43 | `cadastroComCidadeInexistente_HTTP 400` | cadastro com cidade inexistente → HTTP 400 |  |  |  |
| CT-A44 | `cadastroSemNenhumaCidade_HTTP 400` | cadastro sem nenhuma cidade → HTTP 400 |  |  |  |
| CT-A45 | `perfilComCidadePorNomeEUf_HTTP 200` | perfil com cidade por nome eUf → HTTP 200 |  |  |  |

### VerificacaoDocumentoApiIT – Fluxo HTTP de documento e aprovação pelo admin (US04 a US06)

| ID | Método | Resultado esperado (resumo do cenário) | Resultado obtido | Data | Evidência |
|---|---|---|---|---|---|
| CT-A46 | `cicloCompleto_perfilNovoSoApareceNaBuscaDepoisDaAprovacao` | ciclo completo → perfil novo so aparece na busca depois da aprovacao |  |  |  |
| CT-A47 | `perfilAprovadoSemServico_naoApareceNaBusca` | perfil aprovado sem servico → nao aparece na busca |  |  |  |
| CT-A48 | `rejeicaoExigeMotivo_eOPrestadorPodeReenviar` | rejeicao exige motivo → e oPrestador pode reenviar |  |  |  |
| CT-A49 | `documentoJaAnalisado_naoPodeSerAnalisadoDeNovo` | documento ja analisado → nao pode ser analisado de novo |  |  |  |
| CT-A50 | `envioExigeConsentimento_eFormatoValido` | envio exige consentimento → e formato valido |  |  |  |
| CT-A51 | `semDocumentoEnviado_statusRetorna404` | sem documento enviado → status HTTP 404 |  |  |  |
| CT-A52 | `permissoes_contratanteEPrestadorNaoAcessamAreaAdmin` | permissoes → contratante ePrestador nao acessam area admin |  |  |  |
| CT-A53 | `disponibilidadePublica_mostraAsFaixasDoPrestador` | disponibilidade publica → mostra as faixas do prestador |  |  |  |

### AdminInicializadorTest – Criação da conta de administrador

| ID | Método | Resultado esperado (resumo do cenário) | Resultado obtido | Data | Evidência |
|---|---|---|---|---|---|
| CT-A54 | `semEmailConfigurado_naoCriaNada` | sem email configurado → nao cria nada |  |  |  |
| CT-A55 | `senhaCurta_naoCriaNada` | senha curta → nao cria nada |  |  |  |
| CT-A56 | `adminJaExiste_naoDuplica` | admin ja existe → nao duplica |  |  |  |
| CT-A57 | `semCidadeCadastrada_naoCria` | sem cidade cadastrada → nao cria |  |  |  |
| CT-A58 | `criaAdminComSenhaEmHash` | cria admin com senha em hash |  |  |  |

### AdminServiceTest – Verificação pelo administrador (US05)

| ID | Método | Resultado esperado (resumo do cenário) | Resultado obtido | Data | Evidência |
|---|---|---|---|---|---|
| CT-A59 | `listarSemFiltro_usaEmAnalise` | listar sem filtro → usa em analise |  |  |  |
| CT-A60 | `aprovar_publicaOPerfilERegistraQuemAnalisou` | aprovar → publica oPerfil eRegistra quem analisou |  |  |  |
| CT-A61 | `aprovar_naoReativaPerfilSuspenso` | aprovar → nao reativa perfil suspenso |  |  |  |
| CT-A62 | `aprovarDocumentoJaAnalisado_HTTP 409` | aprovar documento ja analisado → HTTP 409 |  |  |  |
| CT-A63 | `rejeitarSemMotivo_HTTP 400` | rejeitar sem motivo → HTTP 400 |  |  |  |
| CT-A64 | `rejeitarComMotivo_mantemPerfilEmRascunho` | rejeitar com motivo → mantem perfil em rascunho |  |  |  |
| CT-A65 | `aprovar_limpaMotivoAnterior` | aprovar → limpa motivo anterior |  |  |  |
| CT-A66 | `documentoInexistente_HTTP 404` | documento inexistente → HTTP 404 |  |  |  |

### AgendamentoServiceTest – Solicitar, responder e acompanhar agendamentos (US11, US12, US13, US15)

| ID | Método | Resultado esperado (resumo do cenário) | Resultado obtido | Data | Evidência |
|---|---|---|---|---|---|
| CT-A67 | `criar_valido_ficaPendenteComHoraFimDeUmaHora` | criar → valido fica pendente com hora fim de uma hora |  |  |  |
| CT-A68 | `criar_prestadorInexistente_HTTP 404` | criar → prestador inexistente HTTP 404 |  |  |  |
| CT-A69 | `criar_prestadorSuspenso_HTTP 404` | criar → prestador suspenso HTTP 404 |  |  |  |
| CT-A70 | `criar_comOProprioPrestador_HTTP 400` | criar → com oProprio prestador HTTP 400 |  |  |  |
| CT-A71 | `criar_servicoDeOutroPrestador_HTTP 400` | criar → servico de outro prestador HTTP 400 |  |  |  |
| CT-A72 | `criar_horarioForaDosLivres_HTTP 400` | criar → horario fora dos livres HTTP 400 |  |  |  |
| CT-A73 | `confirmar_pendenteSemConflito_viraConfirmado` | confirmar → pendente sem conflito vira confirmado |  |  |  |
| CT-A74 | `confirmar_comOutroConfirmadoNoHorario_HTTP 409` | confirmar → com outro confirmado no horario HTTP 409 |  |  |  |
| CT-A75 | `confirmar_quemNaoEstaPendente_HTTP 409` | confirmar → quem nao esta pendente HTTP 409 |  |  |  |
| CT-A76 | `confirmar_horarioQueJaPassou_HTTP 400` | confirmar → horario que ja passou HTTP 400 |  |  |  |
| CT-A77 | `confirmar_peloContratante_HTTP 403` | confirmar → pelo contratante HTTP 403 |  |  |  |
| CT-A78 | `confirmar_porQuemNaoParticipa_HTTP 404` | confirmar → por quem nao participa HTTP 404 |  |  |  |
| CT-A79 | `recusar_pendente_viraRecusado` | recusar → pendente vira recusado |  |  |  |
| CT-A80 | `cancelar_peloContratanteAntesDoHorario_viraCancelado` | cancelar → pelo contratante antes do horario vira cancelado |  |  |  |
| CT-A81 | `cancelar_depoisDoHorario_HTTP 400` | cancelar → depois do horario HTTP 400 |  |  |  |
| CT-A82 | `cancelar_servicoConcluido_HTTP 409` | cancelar → servico concluido HTTP 409 |  |  |  |
| CT-A83 | `concluir_confirmado_viraConcluido` | concluir → confirmado vira concluido |  |  |  |
| CT-A84 | `concluir_pendente_HTTP 409` | concluir → pendente HTTP 409 |  |  |  |
| CT-A85 | `listar_marcaOPapelDeQuemConsulta` | listar → marca oPapel de quem consulta |  |  |  |

### DisponibilidadeServiceTest – Disponibilidade e horários livres (US08)

| ID | Método | Resultado esperado (resumo do cenário) | Resultado obtido | Data | Evidência |
|---|---|---|---|---|---|
| CT-A86 | `faixaDaManha_geraQuatroHorariosDeUmaHora` | faixa da manha → gera quatro horarios de uma hora |  |  |  |
| CT-A87 | `horarioConfirmadoSaiDaLista` | horario confirmado sai da lista |  |  |  |
| CT-A88 | `hoje_ignoraHorariosQueJaPassaram` | hoje → ignora horarios que ja passaram |  |  |  |
| CT-A89 | `dataPassada_retornaVazio` | data passada → retorna vazio |  |  |  |
| CT-A90 | `diaSemFaixa_retornaVazio` | dia sem faixa → retorna vazio |  |  |  |
| CT-A91 | `faixaDeNoventaMinutos_usaSoHorariosCompletos` | faixa de noventa minutos → usa so horarios completos |  |  |  |
| CT-A92 | `salvar_semPerfil_HTTP 400` | salvar → sem perfil HTTP 400 |  |  |  |
| CT-A93 | `salvar_horaFinalMenorQueInicial_HTTP 400` | salvar → hora final menor que inicial HTTP 400 |  |  |  |
| CT-A94 | `salvar_faixasSobrepostasNoMesmoDia_HTTP 400` | salvar → faixas sobrepostas no mesmo dia HTTP 400 |  |  |  |
| CT-A95 | `salvar_valido_substituiAsFaixasAntigas` | salvar → valido substitui as faixas antigas |  |  |  |

### MensagemServiceTest – Chat do agendamento

| ID | Método | Resultado esperado (resumo do cenário) | Resultado obtido | Data | Evidência |
|---|---|---|---|---|---|
| CT-A96 | `enviar_numAgendamentoPendente_gravaOTextoSemEspacos` | enviar → num agendamento pendente grava oTexto sem espacos |  |  |  |
| CT-A97 | `enviar_aposCancelamento_HTTP 409` | enviar → apos cancelamento HTTP 409 |  |  |  |
| CT-A98 | `enviar_textoSoComEspacos_HTTP 400` | enviar → texto so com espacos HTTP 400 |  |  |  |
| CT-A99 | `enviar_porQuemNaoParticipa_HTTP 404` | enviar → por quem nao participa HTTP 404 |  |  |  |
| CT-A100 | `listar_marcaComoMinhasAsMensagensDeQuemConsulta` | listar → marca como minhas as mensagens de quem consulta |  |  |  |
| CT-A101 | `listar_porQuemNaoParticipa_HTTP 404` | listar → por quem nao participa HTTP 404 |  |  |  |

### AuthServiceTest – Cadastro e login (RN01, RN12)

| ID | Método | Resultado esperado (resumo do cenário) | Resultado obtido | Data | Evidência |
|---|---|---|---|---|---|
| CT-A102 | `cadastroValido_normalizaEmailTelefoneEGuardaHash` | cadastro valido → normaliza email telefone eGuarda hash |  |  |  |
| CT-A103 | `emailJaCadastrado_HTTP 409` | email ja cadastrado → HTTP 409 |  |  |  |
| CT-A104 | `cadastroPublicoNaoCriaAdmin` | cadastro publico nao cria admin |  |  |  |
| CT-A105 | `telefoneCurtoDemais_HTTP 400` | telefone curto demais → HTTP 400 |  |  |  |
| CT-A106 | `cidadeInexistente_HTTP 400` | cidade inexistente → HTTP 400 |  |  |  |
| CT-A107 | `loginCorreto_devolveToken` | login correto → devolve token |  |  |  |
| CT-A108 | `loginComSenhaErrada_HTTP 401` | login com senha errada → HTTP 401 |  |  |  |
| CT-A109 | `loginComEmailInexistente_HTTP 401` | login com email inexistente → HTTP 401 |  |  |  |
| CT-A110 | `loginDeContaDesativada_HTTP 401` | login de conta desativada → HTTP 401 |  |  |  |

### JwtServiceTest – Geração e validação do token JWT

| ID | Método | Resultado esperado (resumo do cenário) | Resultado obtido | Data | Evidência |
|---|---|---|---|---|---|
| CT-A111 | `tokenValido_devolveOIdDoUsuario` | token valido → devolve oId do usuario |  |  |  |
| CT-A112 | `tokenAdulterado_naoEhAceito` | token adulterado → nao eh aceito |  |  |  |
| CT-A113 | `tokenExpirado_naoEhAceito` | token expirado → nao eh aceito |  |  |  |
| CT-A114 | `tokenAssinadoComOutroSegredo_naoEhAceito` | token assinado com outro segredo → nao eh aceito |  |  |  |
| CT-A115 | `textoQualquer_naoEhAceito` | texto qualquer → nao eh aceito |  |  |  |

### CidadeServiceTest – Resolução de cidade por nome, UF ou id

| ID | Método | Resultado esperado (resumo do cenário) | Resultado obtido | Data | Evidência |
|---|---|---|---|---|---|
| CT-A116 | `nomeSemAcentoEmMinusculas_encontraACidade` | nome sem acento em minusculas → encontra aCidade |  |  |  |
| CT-A117 | `nomeComEspacosESemUfMaiuscula_encontraACidade` | nome com espacos eSem uf maiuscula → encontra aCidade |  |  |  |
| CT-A118 | `nomeTemPrioridadeSobreOId` | nome tem prioridade sobre oId |  |  |  |
| CT-A119 | `nomeInexistente_HTTP 400` | nome inexistente → HTTP 400 |  |  |  |
| CT-A120 | `mesmoNomeEmOutroEstado_naoEhConfundido` | mesmo nome em outro estado → nao eh confundido |  |  |  |
| CT-A121 | `somenteId_usaOId` | somente id → usa oId |  |  |  |
| CT-A122 | `idInexistente_HTTP 400` | id inexistente → HTTP 400 |  |  |  |
| CT-A123 | `semNenhumaInformacao_HTTP 400` | sem nenhuma informacao → HTTP 400 |  |  |  |
| CT-A124 | `nomeSemUf_HTTP 400` | nome sem uf → HTTP 400 |  |  |  |

### ArmazenamentoServiceTest – Guarda segura do arquivo

| ID | Método | Resultado esperado (resumo do cenário) | Resultado obtido | Data | Evidência |
|---|---|---|---|---|---|
| CT-A125 | `arquivoSalvo_podeSerLido` | arquivo salvo → pode ser lido |  |  |  |
| CT-A126 | `nomeComCaminhoRelativo_naoSaiDaPasta` | nome com caminho relativo → nao sai da pasta |  |  |  |
| CT-A127 | `arquivoInexistente_HTTP 404` | arquivo inexistente → HTTP 404 |  |  |  |

### DocumentoServiceTest – Envio de documento (US04, US06, RN16)

| ID | Método | Resultado esperado (resumo do cenário) | Resultado obtido | Data | Evidência |
|---|---|---|---|---|---|
| CT-A128 | `semConsentimento_HTTP 400` | sem consentimento → HTTP 400 |  |  |  |
| CT-A129 | `semPerfilCriado_HTTP 400` | sem perfil criado → HTTP 400 |  |  |  |
| CT-A130 | `arquivoVazio_HTTP 400` | arquivo vazio → HTTP 400 |  |  |  |
| CT-A131 | `formatoNaoSuportado_HTTP 400` | formato nao suportado → HTTP 400 |  |  |  |
| CT-A132 | `arquivoMaiorQue5Mb_HTTP 413` | arquivo maior que5 mb → HTTP 413 |  |  |  |
| CT-A133 | `pngValido_ficaEmAnaliseComConsentimentoRegistrado` | png valido → fica em analise com consentimento registrado |  |  |  |
| CT-A134 | `jpgEPdfSaoAceitos` | jpg ePdf sao aceitos |  |  |  |
| CT-A135 | `documentoJaEmAnalise_HTTP 409` | documento ja em analise → HTTP 409 |  |  |  |
| CT-A136 | `documentoJaAprovado_HTTP 409` | documento ja aprovado → HTTP 409 |  |  |  |
| CT-A137 | `reenvioDepoisDeRejeitado_ehPermitido` | reenvio depois de rejeitado → eh permitido |  |  |  |
| CT-A138 | `statusSemDocumento_HTTP 404` | status sem documento → HTTP 404 |  |  |  |
| CT-A139 | `statusRejeitado_trazOMotivo` | status rejeitado → traz oMotivo |  |  |  |

### ServicoServiceTest – Serviços e valores (US07)

| ID | Método | Resultado esperado (resumo do cenário) | Resultado obtido | Data | Evidência |
|---|---|---|---|---|---|
| CT-A140 | `servicoPorHoraComValor_ehCriado` | servico por hora com valor → eh criado |  |  |  |
| CT-A141 | `servicoPorHoraSemValor_HTTP 400` | servico por hora sem valor → HTTP 400 |  |  |  |
| CT-A142 | `servicoComValorZero_HTTP 400` | servico com valor zero → HTTP 400 |  |  |  |
| CT-A143 | `servicoACombinar_ignoraOValorInformado` | servico aCombinar → ignora oValor informado |  |  |  |
| CT-A144 | `semPerfilCriado_HTTP 400` | sem perfil criado → HTTP 400 |  |  |  |
| CT-A145 | `removerServico_apenasDesativa` | remover servico → apenas desativa |  |  |  |
| CT-A146 | `servicoDeOutroPrestador_HTTP 404` | servico de outro prestador → HTTP 404 |  |  |  |

## 2. Casos manuais (front-end integrado à API)

| ID | Caso | Passos | Resultado esperado | Critério de aprovação | Resultado | Data | Evidência |
|---|---|---|---|---|---|---|---|
| CT-M01 | Cadastro de contratante | Abrir #/cadastro, escolher Contratante, preencher dados válidos e enviar | Conta criada, login automático e redirecionamento ao início | Comportamento idêntico ao esperado |  |  |  |
| CT-M02 | Cadastro de prestador | Cadastrar com tipo Prestador | Conta criada e painel aberto na etapa do documento (US01) | Comportamento idêntico ao esperado |  |  |  |
| CT-M03 | E-mail repetido | Cadastrar de novo com o mesmo e-mail | Mensagem de erro "E-mail já cadastrado" | Comportamento idêntico ao esperado |  |  |  |
| CT-M04 | Senha curta | Cadastrar com senha de 3 caracteres | Erro indicando mínimo de 8 caracteres | Comportamento idêntico ao esperado |  |  |  |
| CT-M05 | Login inválido | Entrar com senha errada | Mensagem genérica, sem dizer qual campo errou (US02) | Comportamento idêntico ao esperado |  |  |  |
| CT-M06 | Logout | Clicar em Sair | Sessão encerrada e rotas protegidas voltam ao login | Comportamento idêntico ao esperado |  |  |  |
| CT-M07 | Criar perfil | No painel, salvar categoria, cidade e descrição | Perfil salvo com status Rascunho; checklist marca "Criar o perfil" | Comportamento idêntico ao esperado |  |  |  |
| CT-M08 | Serviços | Adicionar, editar e remover um serviço (hora, fixo e a combinar) | Lista atualizada; "a combinar" não pede valor; valor zero é recusado | Comportamento idêntico ao esperado |  |  |  |
| CT-M09 | Disponibilidade | Marcar dias e horários e salvar | Mensagem de sucesso; faixas aparecem no perfil público (US08, US10) | Comportamento idêntico ao esperado |  |  |  |
| CT-M10 | Enviar documento sem consentimento | Escolher arquivo e não marcar a autorização | Envio bloqueado com aviso | Comportamento idêntico ao esperado |  |  |  |
| CT-M11 | Enviar documento inválido | Enviar .txt e depois arquivo maior que 5 MB (fictícios) | Mensagem de formato inválido e de limite de 5 MB | Comportamento idêntico ao esperado |  |  |  |
| CT-M12 | Enviar documento válido | Enviar JPG, PNG ou PDF fictício com consentimento | Status "Em análise" e checklist atualizado (US04) | Comportamento idêntico ao esperado |  |  |  |
| CT-M13 | Perfil não aparece antes da aprovação | Em janela anônima, abrir #/buscar | Prestador novo não aparece (US03, US09) | Comportamento idêntico ao esperado |  |  |  |
| CT-M14 | Admin lista pendentes | Entrar como administrador | Abre #/admin com nome e data do envio (US05) | Comportamento idêntico ao esperado |  |  |  |
| CT-M15 | Admin vê o arquivo | Clicar em Ver documento | Arquivo abre em nova aba; sem login a URL da API retorna 401 | Comportamento idêntico ao esperado |  |  |  |
| CT-M16 | Admin rejeita sem motivo | Rejeitar deixando o motivo vazio | Rejeição bloqueada | Comportamento idêntico ao esperado |  |  |  |
| CT-M17 | Admin rejeita com motivo | Rejeitar informando o motivo | Prestador vê "Rejeitado" com o motivo e pode reenviar (US06) | Comportamento idêntico ao esperado |  |  |  |
| CT-M18 | Admin aprova | Aprovar o documento reenviado | Perfil vira Publicado e aparece na busca com selo "verificado" | Comportamento idêntico ao esperado |  |  |  |
| CT-M19 | Busca combinada | Filtrar por categoria e cidade | Resultados corretos; sem resultados exibe "Nenhum prestador encontrado" (US09) | Comportamento idêntico ao esperado |  |  |  |
| CT-M20 | Perfil público | Abrir um prestador | Mostra serviços, valores, disponibilidade e selo; documento nunca aparece (US10) | Comportamento idêntico ao esperado |  |  |  |
| CT-M21 | WhatsApp cita o serviço | Trocar o serviço no seletor e clicar em Chamar no WhatsApp | wa.me com o número do prestador e mensagem citando o serviço (US14) | Comportamento idêntico ao esperado |  |  |  |
| CT-M22 | Solicitar agendamento | Contratante escolhe serviço, data futura, horário livre e observação | Agendamento Pendente listado em #/agendamentos (US11) | Comportamento idêntico ao esperado |  |  |  |
| CT-M23 | Horário confirmado some | Prestador confirma e outro contratante abre a mesma data | Horário não aparece mais na lista | Comportamento idêntico ao esperado |  |  |  |
| CT-M24 | Prestador responde | Confirmar uma solicitação e recusar outra | Status Confirmado e Recusado visíveis para ambos (US12) | Comportamento idêntico ao esperado |  |  |  |
| CT-M25 | Acompanhar | Cada usuário abre #/agendamentos | Vê somente os seus, com status e dados da outra parte (US13) | Comportamento idêntico ao esperado |  |  |  |
| CT-M26 | Cancelar e concluir | Cancelar um pendente; concluir um confirmado | Status Cancelado e Concluído; chat encerrado no cancelado (US15) | Comportamento idêntico ao esperado |  |  |  |
| CT-M27 | Chat | Trocar mensagens nos dois lados | Mensagens aparecem em até alguns segundos; terceiros não acessam | Comportamento idêntico ao esperado |  |  |  |
| CT-M28 | Responsividade | Repetir login, busca e painel em largura de 360 px | Sem rolagem horizontal; botões utilizáveis | Comportamento idêntico ao esperado |  |  |  |
| CT-M29 | CORS | Abrir o front por http://127.0.0.1:5173 | Chamadas à API funcionam | Comportamento idêntico ao esperado |  |  |  |
| CT-M30 | Permissões | Contratante abre #/painel e #/admin; prestador abre #/admin | Acesso negado ou redirecionado | Comportamento idêntico ao esperado |  |  |  |

## 3. Registro de execução

| Execução | Data | Responsável | Comando / local | Resultado | Link ou arquivo da evidência |
|---|---|---|---|---|---|
| `mvn verify` local |  |  | `backend/` |  |  |
| GitHub Actions |  |  | aba Actions, workflow CI |  |  |
