package de.kaufdort.moinmetrics.service;


import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.SessionScope;

/**
 * Misst pro HTTP-Sitzung die verstrichene Zeit seit dem letzten Start.
 */
@SessionScope
@Service
public class TimerService {
    private long startTime;

    /**
     * Startet eine neue Messung und ersetzt den vorherigen Startzeitpunkt.
     */
    public synchronized void startTimer() {
        startTime = System.nanoTime();
    }

    /**
     * Liest die seit dem letzten Start verstrichene Zeit. Die Messung läuft weiter.
     *
     * @return verstrichene ganze Millisekunden oder {@code 0}, wenn noch keine Messung gestartet wurde
     */
    public synchronized long getElapsedTime() {
        if (startTime == 0) {
            return 0;
        }
        return (System.nanoTime() - startTime) / 1_000_000;
    }


}
