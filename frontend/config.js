// Configuração do front-end Chama Aí.
// Altere API_URL para o endereço da API Spring Boot (em produção, a URL pública).
window.CHAMA_AI_CONFIG = {
  API_URL: "http://localhost:8080",
  // Dados de DEMONSTRAÇÃO (fictícios, com aviso) quando GET /api/prestadores responde 404.
  // O backend já tem esse endpoint; deixe false para listar prestadores reais.
  MODO_DEMO: false,
};
