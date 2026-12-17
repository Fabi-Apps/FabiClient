/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.blocks;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.millida.core.hud.visual.blocks.BlockAnimSettings;
import net.millida.core.hud.visual.blocks.BlockBox;
import net.millida.core.hud.visual.blocks.BlockEase;
import net.millida.core.hud.visual.blocks.BlockHinge;
import net.millida.core.hud.visual.blocks.BlockKind;
import net.millida.core.hud.visual.blocks.BlockMotion;
import net.millida.core.hud.visual.blocks.BlockSplit;
import net.millida.core.hud.visual.blocks.BlockSquash;
import net.millida.core.hud.visual.blocks.BlockSway;
import net.millida.core.hud.visual.blocks.HiddenBlocks;
import net.millida.core.hud.visual.budget.EffectBudget;

public final class BlockAnimations {
    public static final String SLOT = "block_animations";
    public static final long BUDGET_NANOS = 400000L;
    static final int[] MOTIONS = new int[]{0, 8, 16, 32};
    static final int[] SWAYS = new int[]{0, 6, 12, 24};
    static final int SWAY_MARGIN = 4;
    private static final BlockAnimations CLIENT = new BlockAnimations(EffectBudget.client());
    private final EffectBudget budget;
    private final EffectBudget.Slot slot;
    private final HiddenBlocks hidden = new HiddenBlocks();
    private final Map<Long, BlockMotion> motions = new LinkedHashMap<Long, BlockMotion>();
    private final Map<Long, BlockSway> sways = new LinkedHashMap<Long, BlockSway>();
    private final List<BlockSway> offered = new ArrayList<BlockSway>();
    private volatile boolean meshHook;
    private long lastSwayStep = Long.MIN_VALUE;

    BlockAnimations(EffectBudget budget) {
        this.budget = budget;
        this.slot = budget.slot(SLOT, 400000L);
    }

    public static BlockAnimations client() {
        return CLIENT;
    }

    public static long key(int x, int y, int z) {
        return (long)(x & 0x3FFFFFF) << 38 | (long)(z & 0x3FFFFFF) << 12 | (long)y & 0xFFFL;
    }

    public static float shulker(float progress) {
        BlockAnimSettings settings = BlockAnimSettings.current();
        if (settings == null || !settings.shulkers()) {
            return progress;
        }
        return BlockEase.swing(progress);
    }

    public boolean hidden(int x, int y, int z) {
        if (!this.meshHook) {
            this.meshHook = true;
        }
        return this.hidden.hidden(BlockAnimations.key(x, y, z));
    }

    public boolean meshHookSeen() {
        return this.meshHook;
    }

    public EffectBudget.Slot slot() {
        return this.slot;
    }

    int quality(long now) {
        return this.budget.quality(this.slot, now);
    }

    public boolean idle() {
        return this.motions.isEmpty() && this.sways.isEmpty();
    }

    public BlockMotion start(BlockAnimSettings settings, BlockKind kind, int x, int y, int z, BlockBox from, BlockBox to, BlockSplit split, Object fromState, Object toState, double playerX, double playerY, double playerZ, long now, Sections sections) {
        BlockMotion motion;
        long key = BlockAnimations.key(x, y, z);
        BlockMotion earlier = this.motions.get(key);
        BlockMotion blockMotion = motion = settings == null || !settings.wants(kind) || kind.hides() && !this.meshHook || !BlockAnimations.near(settings.radius(), x, y, z, playerX, playerY, playerZ) ? null : BlockAnimations.build(settings, kind, x, y, z, from, to, split, earlier, now);
        if (motion == null) {
            if (earlier != null) {
                this.finish(earlier, now, sections);
                this.drop(earlier);
                this.motions.remove(key);
            }
            return null;
        }
        if (earlier == null && this.motions.size() >= MOTIONS[this.quality(now)]) {
            return null;
        }
        if (earlier != null) {
            this.finish(earlier, now, sections);
            this.drop(earlier);
            this.motions.remove(key);
        }
        motion.states(fromState, toState);
        if (kind.hides()) {
            this.hidden.hide(key);
        }
        this.motions.put(key, motion);
        return motion;
    }

    private static BlockMotion build(BlockAnimSettings settings, BlockKind kind, int x, int y, int z, BlockBox from, BlockBox to, BlockSplit split, BlockMotion earlier, long now) {
        BlockHinge hinge = null;
        BlockSquash squash = null;
        if (kind == BlockKind.DOOR || kind == BlockKind.TRAPDOOR ? (hinge = BlockHinge.solve(from, to)) == null : (kind == BlockKind.BUTTON ? (squash = BlockSquash.solve(from, to)) == null : kind.split() && split == null)) {
            return null;
        }
        long millis = kind.millis(settings.speed());
        long start = now;
        BlockMotion probe = new BlockMotion(x, y, z, kind, now, millis, hinge, squash, split);
        if (probe.continues(earlier)) {
            float left = 1.0f - earlier.progress(now);
            start = now - (long)(left * (float)millis);
        }
        return new BlockMotion(x, y, z, kind, start, millis, hinge, squash, split);
    }

    static boolean near(int radius, int x, int y, int z, double playerX, double playerY, double playerZ) {
        double dx = (double)x + 0.5 - playerX;
        double dy = (double)y + 0.5 - playerY;
        double dz = (double)z + 0.5 - playerZ;
        return dx * dx + dy * dy + dz * dz <= (double)radius * (double)radius;
    }

    public void update(long now, Sections sections) {
        Iterator<BlockMotion> each = this.motions.values().iterator();
        while (each.hasNext()) {
            BlockMotion motion = each.next();
            if (!motion.released() && motion.finished(now)) {
                this.finish(motion, now, sections);
            }
            if (motion.released() && this.hidden.meshed(motion.key())) {
                motion.meshed(now);
            }
            if (!motion.settled(now)) continue;
            this.drop(motion);
            each.remove();
        }
    }

    private void finish(BlockMotion motion, long now, Sections sections) {
        if (motion.released()) {
            return;
        }
        motion.release(now);
        if (motion.kind().hides()) {
            this.hidden.watch(motion.key());
            if (this.hidden.show(motion.key()) && sections != null) {
                sections.dirty(motion.x(), motion.y(), motion.z());
            }
        }
    }

    private void drop(BlockMotion motion) {
        this.hidden.unwatch(motion.key());
    }

    public List<BlockMotion> motions() {
        return new ArrayList<BlockMotion>(this.motions.values());
    }

    public BlockMotion motion(int x, int y, int z) {
        return this.motions.get(BlockAnimations.key(x, y, z));
    }

    public void offer(BlockSway candidate) {
        this.offered.add(candidate);
    }

    public void settleSways(BlockAnimSettings settings, final double playerX, final double playerY, final double playerZ, long now, Sections sections) {
        int cap = settings == null || !settings.lanterns() || !this.meshHook ? 0 : SWAYS[this.quality(now)];
        int keep = settings == null ? 0 : settings.radius() + 4;
        Collections.sort(this.offered, new Comparator<BlockSway>(){

            @Override
            public int compare(BlockSway a, BlockSway b) {
                return Double.compare(BlockAnimations.distance(a, playerX, playerY, playerZ), BlockAnimations.distance(b, playerX, playerY, playerZ));
            }
        });
        LinkedHashMap<Long, BlockSway> chosen = new LinkedHashMap<Long, BlockSway>();
        for (BlockSway candidate : this.offered) {
            int reach;
            if (chosen.size() >= cap) break;
            BlockSway existing = this.sways.get(candidate.key());
            boolean known = existing != null && existing.top() == candidate.top() && existing.hangs() == candidate.hangs();
            int n = reach = known ? keep : settings.radius();
            if (!(BlockAnimations.distance(candidate, playerX, playerY, playerZ) <= (double)reach * (double)reach)) continue;
            chosen.put(candidate.key(), known ? existing : candidate);
        }
        this.offered.clear();
        for (BlockSway old : this.sways.values()) {
            if (chosen.get(old.key()) == old) continue;
            this.showSway(old, sections);
        }
        for (BlockSway fresh : chosen.values()) {
            if (this.sways.get(fresh.key()) == fresh) continue;
            this.hideSway(fresh, sections);
        }
        this.sways.clear();
        this.sways.putAll(chosen);
    }

    public void stepSways(BlockAnimSettings settings, long now, boolean raining, double playerX, double playerY, double playerZ, double moveX, double moveZ, double playerHeight) {
        float dt = this.lastSwayStep == Long.MIN_VALUE ? 0.0f : (float)(now - this.lastSwayStep) / 1000.0f;
        this.lastSwayStep = now;
        if (settings == null) {
            return;
        }
        float seconds = (float)(now % 3600000L) / 1000.0f;
        for (BlockSway sway : this.sways.values()) {
            sway.step(dt, seconds, settings.sway(), raining, playerX, playerY, playerZ, moveX, moveZ, playerHeight);
        }
    }

    public List<BlockSway> sways() {
        return new ArrayList<BlockSway>(this.sways.values());
    }

    public BlockSway sway(int x, int y, int z) {
        for (BlockSway sway : this.sways.values()) {
            if (sway.x() != x || sway.z() != z || y < sway.bottom() || y > sway.top()) continue;
            return sway;
        }
        return null;
    }

    private void hideSway(BlockSway sway, Sections sections) {
        for (int y = sway.bottom(); y <= sway.top(); ++y) {
            this.hidden.hide(BlockAnimations.key(sway.x(), y, sway.z()));
            if (sections == null) continue;
            sections.dirty(sway.x(), y, sway.z());
        }
    }

    private void showSway(BlockSway sway, Sections sections) {
        for (int y = sway.bottom(); y <= sway.top(); ++y) {
            if (!this.hidden.show(BlockAnimations.key(sway.x(), y, sway.z())) || sections == null) continue;
            sections.dirty(sway.x(), y, sway.z());
        }
    }

    private static double distance(BlockSway sway, double playerX, double playerY, double playerZ) {
        double dx = (double)sway.x() + 0.5 - playerX;
        double dy = (double)(sway.bottom() + sway.top()) * 0.5 + 0.5 - playerY;
        double dz = (double)sway.z() + 0.5 - playerZ;
        return dx * dx + dy * dy + dz * dz;
    }

    public void clear(Sections sections) {
        long now = 0x3FFFFFFFFFFFFFFFL;
        for (BlockMotion motion : this.motions.values()) {
            this.finish(motion, now, sections);
        }
        for (BlockSway sway : this.sways.values()) {
            this.showSway(sway, sections);
        }
        this.motions.clear();
        this.sways.clear();
        this.offered.clear();
        this.hidden.clear();
        this.lastSwayStep = Long.MIN_VALUE;
    }

    public void forget() {
        this.motions.clear();
        this.sways.clear();
        this.offered.clear();
        this.hidden.clear();
        this.lastSwayStep = Long.MIN_VALUE;
    }

    public static boolean inView(double dx, double dy, double dz, double lookX, double lookY, double lookZ, double cosHalfAngle) {
        double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (distance < 2.0) {
            return true;
        }
        double along = (dx * lookX + dy * lookY + dz * lookZ) / distance;
        double slack = Math.min(1.0, 1.0 / distance);
        return along >= cosHalfAngle - slack;
    }

    public static double cosHalfView(double verticalFovDegrees, double aspect) {
        double halfVertical = Math.toRadians(Math.max(1.0, verticalFovDegrees)) * 0.5;
        double halfDiagonal = Math.atan(Math.tan(halfVertical) * Math.sqrt(1.0 + Math.max(0.1, aspect) * aspect));
        return Math.cos(Math.min(1.5707963267948966, halfDiagonal));
    }

    int hiddenCount() {
        return this.hidden.size();
    }

    public static interface Sections {
        public void dirty(int var1, int var2, int var3);
    }
}

