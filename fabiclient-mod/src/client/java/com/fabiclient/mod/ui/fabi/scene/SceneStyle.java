package com.fabiclient.mod.ui.fabi.scene;

import java.time.LocalDate;
import java.util.Locale;

public enum SceneStyle {
	CAVE("Cueva"),
	MOUNTAINS("Montañas"),
	OCEAN("Bajo el agua"),
	SAKURA("Sakura"),
	NETHER("Nether"),
	WINTER("Invierno"),
	NIGHT_FOREST("Bosque nocturno"),
	END("End"),
	NEW_YEAR("Año Nuevo"),
	HALLOWEEN("Halloween"),
	AUTUMN("Otoño"),
	SPRING("Primavera"),
	WORLD("Mi mundo"),
	WAVES("Olas", true),
	SNOWFALL("Nevadas", true),
	DUST("Polvo", true);

	private final String label;
	private final boolean flat;

	SceneStyle(String label) {
		this(label, false);
	}

	SceneStyle(String label, boolean flat) {
		this.label = label;
		this.flat = flat;
	}

	public boolean flat() {
		return this.flat;
	}

	public String label() {
		return this.label;
	}

	/** Escena automática según la fecha real del sistema (Navidad/Año Nuevo, estaciones y Halloween). */
	public static SceneStyle seasonal() {
		return seasonal(LocalDate.now());
	}

	public static SceneStyle seasonal(LocalDate date) {
		int m = date.getMonthValue();
		int d = date.getDayOfMonth();
		if ((m == 12 && d >= 15) || (m == 1 && d <= 15)) {
			return NEW_YEAR;
		}
		if ((m == 10 && d >= 15) || (m == 11 && d <= 2)) {
			return HALLOWEEN;
		}
		if (m == 12 || m == 1 || m == 2) {
			return WINTER;
		}
		if (m == 4) {
			return SAKURA;
		}
		if (m == 3 || m == 5) {
			return SPRING;
		}
		if (m == 9 || m == 10 || m == 11) {
			return AUTUMN;
		}
		if (m == 8) {
			return OCEAN;
		}
		return MOUNTAINS;
	}

	public static SceneStyle of(String stored) {
		if (stored != null) {
			String norm = stored.trim().toLowerCase(Locale.ROOT);
			for (SceneStyle each : values()) {
				if (each.name().toLowerCase(Locale.ROOT).equals(norm)) {
					return each;
				}
			}
		}
		return CAVE;
	}
}
