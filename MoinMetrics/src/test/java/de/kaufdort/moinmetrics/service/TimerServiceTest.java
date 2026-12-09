package de.kaufdort.moinmetrics.service;

import org.junit.jupiter.api.Test;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class TimerServiceTest {

    private final TimerService timer = new TimerService();

    @Test
    void liefertVorDemStartNull() {
        assertEquals(0, timer.getElapsedTime());
    }

    @Test
    void misstVergangeneZeitInMillisekunden() throws Exception {
        long vorStart = System.nanoTime();
        timer.startTimer();
        Thread.sleep(25);
        long gemessen = timer.getElapsedTime();
        assertTrue(gemessen >= 20);
        assertTrue(gemessen <= TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - vorStart));
    }

    @Test
    void misstNachErneutemStartAbDemLetztenStart() throws Exception {
        timer.startTimer();
        Thread.sleep(50);
        long vorNeustart = System.nanoTime();
        timer.startTimer();
        long gemessen = timer.getElapsedTime();
        assertTrue(gemessen <= TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - vorNeustart));
    }
}
