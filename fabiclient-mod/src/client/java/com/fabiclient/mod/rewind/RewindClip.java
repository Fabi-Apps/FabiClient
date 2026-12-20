package com.fabiclient.mod.rewind;

import java.util.ArrayList;
import java.util.List;

public final class RewindClip {
    public String id;
    public String name;
    public String worldScope;
    public String dimension;
    public long createdAt;
    public long durationMs;
    public List<Frame> frames = new ArrayList<>();

    public static final class Frame {
        public long tMs;
        public double x, y, z;
        public float yaw, pitch;
        public float health;
        public boolean sprinting;
        public boolean sneaking;
        public List<EntitySample> nearby = new ArrayList<>();
    }

    public static final class EntitySample {
        public String name;
        public String type;
        public double x, y, z;
        public float yaw, pitch;
    }
}
