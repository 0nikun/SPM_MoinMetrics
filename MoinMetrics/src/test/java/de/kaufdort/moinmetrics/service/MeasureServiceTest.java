package de.kaufdort.moinmetrics.service;

import org.junit.jupiter.api.Test;
import de.kaufdort.moinmetrics.model.MeasureEntity;
import de.kaufdort.moinmetrics.repository.MeasureRepository;
import org.mockito.ArgumentCaptor;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MeasureServiceTest {

    private final MeasureRepository repository = mock(MeasureRepository.class);
    private final MeasureService service = new MeasureService(repository);
    private final MeasureEntity massnahme = new MeasureEntity();

    @Test
    void speichertMassnahmeMitNameUndBeschreibung() {
        service.saveMeasure("Aktion", "Probierstand");
        var argument = ArgumentCaptor.forClass(MeasureEntity.class);
        verify(repository).save(argument.capture());
        assertEquals("Aktion", argument.getValue().getName());
        assertEquals("Probierstand", argument.getValue().getBeschreibung());
    }

    @Test
    void findetMassnahmeAnhandDerId() {
        when(repository.findById(7L)).thenReturn(Optional.of(massnahme));
        assertSame(massnahme, service.getMeasureById(7L));
    }

    @Test
    void gibtBeiUnbekannterIdNullZurueck() {
        when(repository.findById(9L)).thenReturn(Optional.empty());
        assertNull(service.getMeasureById(9L));
    }

    @Test
    void liefertAlleGespeichertenMassnahmen() {
        when(repository.findAll()).thenReturn(List.of(massnahme));
        assertEquals(List.of(massnahme), service.getAllMeasures());
    }

    @Test
    void aktualisiertNameUndBeschreibungEinerVorhandenenMassnahme() {
        when(repository.findById(7L)).thenReturn(Optional.of(massnahme));
        service.updateMeasure(7L, "Neu", "Geplant");
        verify(repository).save(massnahme);
        assertEquals("Neu", massnahme.getName());
        assertEquals("Geplant", massnahme.getBeschreibung());
    }

    @Test
    void legtBeimAktualisierenEinerUnbekanntenIdKeineMassnahmeAn() {
        when(repository.findById(9L)).thenReturn(Optional.empty());
        service.updateMeasure(9L, "Neu", "Geplant");
        verify(repository, never()).save(any());
    }

    @Test
    void loeschtMassnahmeAnhandDerId() {
        service.deleteMeasure(7L);
        verify(repository).deleteById(7L);
    }

    @Test
    void loeschtAlleMassnahmen() {
        service.deleteAllMeasures();
        verify(repository).deleteAll();
    }
}
