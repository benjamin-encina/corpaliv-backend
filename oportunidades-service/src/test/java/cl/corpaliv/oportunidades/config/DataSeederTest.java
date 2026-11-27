package cl.corpaliv.oportunidades.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cl.corpaliv.oportunidades.model.Oportunidad;
import cl.corpaliv.oportunidades.repository.OportunidadRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DataSeederTest {

    @Mock
    private OportunidadRepository repositorio;

    @Test
    @SuppressWarnings("unchecked")
    void cargaLasDosOportunidadesSiLaTablaEstaVacia() throws Exception {
        when(repositorio.count()).thenReturn(0L);

        new DataSeeder().cargarOportunidades(repositorio).run();

        ArgumentCaptor<List<Oportunidad>> captor = ArgumentCaptor.forClass(List.class);
        verify(repositorio).saveAll(captor.capture());
        List<Oportunidad> sembradas = captor.getValue();
        assertEquals(2, sembradas.size());
        assertEquals("Taller de Preparación Laboral Alba Lab", sembradas.get(0).getTitulo());
        assertEquals(5_000_000, sembradas.get(0).getMetaFinanciamiento());
        assertNull(sembradas.get(1).getContactoEmail());
    }

    @Test
    void noSiembraSiYaHayDatos() throws Exception {
        when(repositorio.count()).thenReturn(3L);

        new DataSeeder().cargarOportunidades(repositorio).run();

        verify(repositorio, never()).saveAll(any());
    }
}
