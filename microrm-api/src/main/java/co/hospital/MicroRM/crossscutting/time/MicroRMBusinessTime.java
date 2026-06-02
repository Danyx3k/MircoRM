package co.hospital.MicroRM.crossscutting.time;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneId;

/**
 * Zona civil del laboratorio (Colombia) para presentar instantes en API y reportes.
 * El almacenamiento sigue siendo UTC ({@link Instant}); aquí solo se proyecta a reloj local.
 */
public final class MicroRMBusinessTime {

	/** Debe coincidir con el valor por defecto de {@code app.microrm.business-timezone}. */
	public static final String ZONE_ID = "America/Bogota";

	public static final ZoneId ZONE = ZoneId.of(ZONE_ID);

	private MicroRMBusinessTime() {
	}

	public static OffsetDateTime toOffsetDateTime(Instant instant) {
		if (instant == null) {
			return null;
		}
		return instant.atZone(ZONE).toOffsetDateTime();
	}
}
