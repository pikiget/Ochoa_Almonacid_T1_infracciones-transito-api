package edu.pe.cibertec.infracciones.service;

import edu.pe.cibertec.infracciones.dto.PagoResponseDTO;
import edu.pe.cibertec.infracciones.model.EstadoMulta;
import edu.pe.cibertec.infracciones.model.Infractor;
import edu.pe.cibertec.infracciones.model.Multa;
import edu.pe.cibertec.infracciones.model.Pago;
import edu.pe.cibertec.infracciones.repository.MultaRepository;
import edu.pe.cibertec.infracciones.repository.PagoRepository;
import edu.pe.cibertec.infracciones.service.impl.PagoServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PagoServiceTest {

    @Mock
    private PagoRepository pagoRepository;

    @Mock
    private MultaRepository multaRepository;

    @InjectMocks
    private PagoServiceImpl pagoService;

    // Pregunta 3: Dado una multa con monto=500.00, fechaEmision=hoy, estado=PENDIENTE, sin vencer
    // Cuando se ejecuta procesarPago(multaId) el mismo día de emisión
    // Entonces se aplica descuento del 20%, el montoPagado es 400.00 y la multa cambia a PAGADA
    @Test
    void procesarPago_mismoDiaEmision_aplicaDescuento20() {
        // Arrange
        Infractor infractor = new Infractor();
        infractor.setId(1L);
        infractor.setNombre("Juan");
        infractor.setApellido("Perez");

        Multa multa = new Multa();
        multa.setId(1L);
        multa.setMonto(500.00);
        multa.setFechaEmision(LocalDate.now());
        multa.setFechaVencimiento(LocalDate.now().plusDays(30));
        multa.setEstado(EstadoMulta.PENDIENTE);
        multa.setInfractor(infractor);

        when(multaRepository.findById(1L)).thenReturn(Optional.of(multa));

        // Act
        PagoResponseDTO resultado = pagoService.procesarPago(1L);

        // Assert
        assertEquals(400.00, resultado.getMontoPagado());
        assertEquals(EstadoMulta.PAGADA, multa.getEstado());
        verify(pagoRepository, times(1)).save(any(Pago.class));
        verify(multaRepository, times(1)).save(multa);
    }

    // Pregunta 4: Dado una multa con monto=500.00, fechaEmision=hace 12 días,
    // fechaVencimiento=hace 2 días, estado=PENDIENTE
    // Cuando se ejecuta procesarPago(multaId)
    // Entonces el objeto Pago capturado tiene recargo=75.00, descuentoAplicado=0.00 y montoPagado=575.00
    @Test
    void procesarPago_multaVencida_aplicaRecargo15_conArgumentCaptor() {
        // Arrange
        Infractor infractor = new Infractor();
        infractor.setId(1L);
        infractor.setNombre("Juan");
        infractor.setApellido("Perez");

        Multa multa = new Multa();
        multa.setId(1L);
        multa.setMonto(500.00);
        multa.setFechaEmision(LocalDate.now().minusDays(12));
        multa.setFechaVencimiento(LocalDate.now().minusDays(2));
        multa.setEstado(EstadoMulta.PENDIENTE);
        multa.setInfractor(infractor);

        when(multaRepository.findById(1L)).thenReturn(Optional.of(multa));

        // Act
        pagoService.procesarPago(1L);

        // Assert - Usar ArgumentCaptor para capturar el Pago guardado
        ArgumentCaptor<Pago> pagoCaptor = ArgumentCaptor.forClass(Pago.class);
        verify(pagoRepository, times(1)).save(pagoCaptor.capture());

        Pago pagoCapturado = pagoCaptor.getValue();
        assertEquals(75.00, pagoCapturado.getRecargo());
        assertEquals(0.00, pagoCapturado.getDescuentoAplicado());
        assertEquals(575.00, pagoCapturado.getMontoPagado());
    }
}
