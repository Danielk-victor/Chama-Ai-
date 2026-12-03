// Dados FICTÍCIOS usados só enquanto o backend não tem GET /api/prestadores (config MODO_DEMO).
export const DEMO = [
  { id: 1, nome: "João Silva", categoriaNome: "Eletricista", cidadeNome: "São Vicente do Seridó", uf: "PB", verificado: true,
    descricao: "Instalações e reparos elétricos residenciais e rurais. Atendo também sítios e fazendas da região.", regiaoAtendida: "Cidade e sítios próximos",
    servicos: [{ id: 1, nome: "Instalação de tomadas", tipoCobranca: "HORA", valor: 80 }, { id: 2, nome: "Troca de fiação", tipoCobranca: "FIXO", valor: 350 }, { id: 3, nome: "Visita técnica", tipoCobranca: "A_COMBINAR", valor: null }] },
  { id: 2, nome: "Maria Souza", categoriaNome: "Faxineiro(a)", cidadeNome: "Cubati", uf: "PB", verificado: true,
    descricao: "Limpeza residencial e pós-obra, com capricho e pontualidade.", regiaoAtendida: "Cubati e Pedra Lavrada",
    servicos: [{ id: 4, nome: "Faxina completa", tipoCobranca: "DIARIA", valor: 120 }] },
  { id: 3, nome: "Carlos Pereira", categoriaNome: "Eletricista", cidadeNome: "Cubati", uf: "PB", verificado: true,
    descricao: "Quadros de distribuição, chuveiros e iluminação.", regiaoAtendida: "Cubati e região",
    servicos: [{ id: 5, nome: "Troca de disjuntor", tipoCobranca: "HORA", valor: 100 }] },
  { id: 4, nome: "Antônio Lima", categoriaNome: "Pedreiro", cidadeNome: "Juazeirinho", uf: "PB", verificado: true,
    descricao: "Reformas, muros e alvenaria em geral.", regiaoAtendida: "Juazeirinho",
    servicos: [{ id: 6, nome: "Levantamento de parede", tipoCobranca: "A_COMBINAR", valor: null }] },
];
