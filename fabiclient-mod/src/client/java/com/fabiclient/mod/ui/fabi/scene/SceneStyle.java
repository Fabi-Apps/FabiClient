package com.fabiclient.mod.ui.fabi.scene;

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
