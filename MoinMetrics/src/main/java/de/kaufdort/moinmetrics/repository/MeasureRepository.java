package de.kaufdort.moinmetrics.repository;

import de.kaufdort.moinmetrics.model.MeasureEntity;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Ermöglicht den Datenbankzugriff auf Maßnahmen über ihre {@link Long}-Kennung.
 */
public interface MeasureRepository extends JpaRepository<MeasureEntity, Long> {
}
