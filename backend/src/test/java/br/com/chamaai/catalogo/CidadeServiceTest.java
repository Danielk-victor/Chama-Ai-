package br.com.chamaai.catalogo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.chamaai.compartilhado.RegraDeNegocioException;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

@ExtendWith(MockitoExtension.class)
class CidadeServiceTest {

    @Mock CidadeRepository repositorio;

    CidadeService service;
    Cidade saoVicente;

    @BeforeEach
    void preparar() {
        service = new CidadeService(repositorio);
        saoVicente = new Cidade();
        saoVicente.setId(2515401L);
        saoVicente.setNome("São Vicente do Seridó");
        saoVicente.setUf("PB");
    }

    @Test
    void nomeSemAcentoEmMinusculas_encontraACidade() {
        when(repositorio.findByUf("PB")).thenReturn(List.of(saoVicente));
        assertSame(saoVicente, service.resolver(null, "sao vicente do serido", "pb"));
    }

    @Test
    void nomeComEspacosESemUfMaiuscula_encontraACidade() {
        when(repositorio.findByUf("PB")).thenReturn(List.of(saoVicente));
        assertSame(saoVicente, service.resolver(null, "  São Vicente do Seridó ", " pb "));
    }

    @Test
    void nomeTemPrioridadeSobreOId() {
        when(repositorio.findByUf("PB")).thenReturn(List.of(saoVicente));
        assertSame(saoVicente, service.resolver(999L, "São Vicente do Seridó", "PB"));
    }

    @Test
    void nomeInexistente_retorna400() {
        when(repositorio.findByUf("PB")).thenReturn(List.of(saoVicente));
        RegraDeNegocioException ex = assertThrows(RegraDeNegocioException.class,
                () -> service.resolver(null, "Cidade Que Nao Existe", "PB"));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
    }

    @Test
    void mesmoNomeEmOutroEstado_naoEhConfundido() {
        when(repositorio.findByUf("RN")).thenReturn(List.of());
        RegraDeNegocioException ex = assertThrows(RegraDeNegocioException.class,
                () -> service.resolver(null, "São Vicente do Seridó", "RN"));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
    }

    @Test
    void somenteId_usaOId() {
        when(repositorio.findById(2515401L)).thenReturn(Optional.of(saoVicente));
        assertSame(saoVicente, service.resolver(2515401L, null, null));
        verify(repositorio).findById(2515401L);
    }

    @Test
    void idInexistente_retorna400() {
        when(repositorio.findById(1L)).thenReturn(Optional.empty());
        RegraDeNegocioException ex = assertThrows(RegraDeNegocioException.class,
                () -> service.resolver(1L, null, null));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
    }

    @Test
    void semNenhumaInformacao_retorna400() {
        RegraDeNegocioException ex = assertThrows(RegraDeNegocioException.class,
                () -> service.resolver(null, null, null));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
    }

    @Test
    void nomeSemUf_retorna400() {
        RegraDeNegocioException ex = assertThrows(RegraDeNegocioException.class,
                () -> service.resolver(null, "São Vicente do Seridó", null));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
    }
}
