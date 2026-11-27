package br.com.chamaai.prestador;

/** Estado do perfil do prestador (ver diagrama de estados). */
public enum StatusPerfil {
    /** Perfil criado, mas ainda não visível nas buscas. */
    RASCUNHO,
    /** Completo e com documento aprovado: aparece nas buscas (RN03, RN14). Liberado na Etapa 5. */
    PUBLICADO,
    /** Desativado pelo administrador (RN11). */
    SUSPENSO
}
