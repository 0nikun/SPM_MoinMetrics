package de.kaufdort.moinmetrics.controller;

import org.junit.jupiter.api.Test;
import de.kaufdort.moinmetrics.model.MeasureEntity;
import de.kaufdort.moinmetrics.service.MeasureService;
import org.springframework.ui.ExtendedModelMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MeasureControllerTest {

    private final MeasureService service = mock(MeasureService.class);
    private final MeasureController controller = new MeasureController(service);
    private final ExtendedModelMap model = new ExtendedModelMap();
    private final MeasureEntity massnahme = new MeasureEntity();

    @Test
    void zeigtMassnahmenansichtMitAllenMassnahmen() {
        when(service.getAllMeasures()).thenReturn(List.of(massnahme));
        assertEquals("/measures", controller.showMeasures(model));
        assertEquals(List.of(massnahme), model.get("measures"));
    }

    @Test
    void legtMassnahmeAnUndLeitetZumMassnahmenAbschnittWeiter() {
        assertEquals("redirect:/metrics#massnahmen", controller.createMeasure("Aktion", "Details", null, model));
        verify(service).saveMeasure("Aktion", "Details");
    }

    @Test
    void aktualisiertDieMassnahmeMitDerAngegebenenId() {
        controller.updateMeasure(3L, "Aktion", "Neu", null, model);
        verify(service).updateMeasure(3L, "Aktion", "Neu");
    }

    @Test
    void loeschtDieMassnahmeMitDerAngegebenenId() {
        controller.deleteMeasure(3L, null, model);
        verify(service).deleteMeasure(3L);
    }

    @Test
    void liefertBeiAjaxAnfrageDasFragmentMitAktuellenMassnahmen() {
        when(service.getAllMeasures()).thenReturn(List.of(massnahme));
        assertEquals("measures :: massnahmen", controller.createMeasure("Aktion", "Details", "XMLHttpRequest", model));
        assertEquals(List.of(massnahme), model.get("measures"));
    }

    @Test
    void gibtAngeforderteMassnahmeZurueck() {
        when(service.getMeasureById(3L)).thenReturn(massnahme);
        assertSame(massnahme, controller.getMeasure(3L));
    }

    @Test
    void gibtAlleMassnahmenZurueck() {
        when(service.getAllMeasures()).thenReturn(List.of(massnahme));
        assertEquals(List.of(massnahme), controller.getAllMeasures());
    }
}
