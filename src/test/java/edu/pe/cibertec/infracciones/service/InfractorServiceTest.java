package edu.pe.cibertec.infracciones.service;

import edu.pe.cibertec.infracciones.model.EstadoMulta;
import edu.pe.cibertec.infracciones.model.Infractor;
import edu.pe.cibertec.infracciones.model.Multa;
import edu.pe.cibertec.infracciones.repository.InfractorRepository;
import edu.pe.cibertec.infracciones.repository.MultaRepository;
import edu.pe.cibertec.infracciones.repository.VehiculoRepository;
import edu.pe.cibertec.infracciones.service.impl.InfractorServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InfractorServiceTest {

    @Mock
    private InfractorRepository infractorRepository;

    @Mock
    private VehiculoRepository vehiculoRepository;

    @Mock
    private MultaRepository multaRepository;

    @InjectMocks
    private InfractorServiceImpl infractorService;

    // Pregunta 1: Dado un infractor con id=1L que tiene 2 multas VENCIDAS y 3 PAGADAS
    // Cuando se ejecuta verificarBloqueo(1L)
    // Entonces el infractor NO se bloquea y no se lanza ninguna excepción
    @Test
    void verificarBloqueo_con2MultasVencidas_noBloquea() {
        // Arrange
        Infractor infractor = new Infractor();
        infractor.setId(1L);
        infractor.setBloqueado(false);

        Multa multaVencida1 = new Multa();
        multaVencida1.setEstado(EstadoMulta.VENCIDA);
        Multa multaVencida2 = new Multa();
        multaVencida2.setEstado(EstadoMulta.VENCIDA);

        List<Multa> multasVencidas = List.of(multaVencida1, multaVencida2);

        when(infractorRepository.findById(1L)).thenReturn(Optional.of(infractor));
        when(multaRepository.findByInfractor_IdAndEstado(1L, EstadoMulta.VENCIDA)).thenReturn(multasVencidas);

        // Act & Assert
        assertDoesNotThrow(() -> infractorService.verificarBloqueo(1L));
        assertFalse(infractor.isBloqueado());
        verify(infractorRepository, never()).save(any(Infractor.class));
    }
}
