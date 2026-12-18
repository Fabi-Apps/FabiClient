/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  net.minecraft.class_1297
 *  net.minecraft.class_1299
 *  net.minecraft.class_1304
 *  net.minecraft.class_1304$class_1305
 *  net.minecraft.class_1309
 *  net.minecraft.class_1531
 *  net.minecraft.class_1657
 *  net.minecraft.class_1799
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_3298
 *  net.minecraft.class_7923
 *  net.minecraft.class_9282
 *  net.minecraft.class_9334
 *  software.bernie.geckolib.constant.dataticket.DataTicket
 *  software.bernie.geckolib.renderer.base.GeoRenderState
 */
package net.millida.mod.actions.attachable;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;
import net.millida.mod.actions.ActionsCommon;
import net.millida.mod.actions.attachable.AttachableBundle;
import net.millida.mod.actions.attachable.AttachableRenderer;
import net.millida.mod.actions.attachable.TrimTextures;
import net.millida.mod.actions.attachable.VanillaItemTextures;
import net.millida.mod.actions.bedrock.AnimationLookup;
import net.millida.mod.actions.bedrock.EntityRuntime;
import net.millida.mod.actions.bedrock.FrameResult;
import net.millida.mod.actions.bedrock.RenderLayer;
import net.millida.mod.actions.equipment.MobEquipment;
import net.millida.mod.actions.molang.AttachableContext;
import net.millida.mod.actions.molang.Molang;
import net.millida.mod.actions.molang.MolangActorRef;
import net.millida.mod.actions.molang.MolangContext;
import net.millida.mod.actions.molang.MolangExpr;
import net.millida.mod.actions.molang.MolangScope;
import net.millida.mod.actions.molang.MolangVars;
import net.millida.mod.actions.render.UiRender;
import net.millida.mod.actions.settings.Experience;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1304;
import net.minecraft.class_1309;
import net.minecraft.class_1531;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3298;
import net.minecraft.class_7923;
import net.minecraft.class_9282;
import net.minecraft.class_9334;
import software.bernie.geckolib.constant.dataticket.DataTicket;
import software.bernie.geckolib.renderer.base.GeoRenderState;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class Attachables {
    public static final class_2960 INDEX = ActionsCommon.id("attachable/_index.json");
    public static final boolean ENABLED = !"false".equalsIgnoreCase(System.getProperty("ans.attachables"));
    private static final Set<String> EXCLUDED = "false".equalsIgnoreCase(System.getProperty("ans.packElytra")) ? Set.of("minecraft:elytra") : Set.of();
    public static final Set<String> DEV_JAVA_ITEMS = ConcurrentHashMap.newKeySet();
    static final boolean DEBUG = Boolean.getBoolean("ans.debugAttachables") || Files.exists(Path.of("ans_debug_attachables.txt", new String[0]), new LinkOption[0]);
    private static final Set<String> DEBUG_SEEN = ConcurrentHashMap.newKeySet();
    public static final Map<class_1304, String> SLOT_NAMES = Map.of(class_1304.field_6173, "main_hand", class_1304.field_6171, "off_hand", class_1304.field_6169, "head", class_1304.field_6174, "chest", class_1304.field_6172, "legs", class_1304.field_6166, "feet");
    private static final class_1304[] HAND_SLOTS = new class_1304[]{class_1304.field_6173, class_1304.field_6171};
    private static final class_1304[] HAND_AND_HEAD_SLOTS = new class_1304[]{class_1304.field_6173, class_1304.field_6171, class_1304.field_6169};
    private static final class_1304[] ALL_SLOTS = new class_1304[]{class_1304.field_6173, class_1304.field_6171, class_1304.field_6169, class_1304.field_6174, class_1304.field_6172, class_1304.field_6166};
    private static Map<String, List<Candidate>> index = Map.of();
    private static final Map<class_2960, Optional<AttachableBundle>> BUNDLES = new HashMap<class_2960, Optional<AttachableBundle>>();
    private static int seenGeneration = -1;
    private static String seenExperience = "";
    private static final MolangContext SCRATCH = new MolangContext(new MolangScope());
    private static final int V_IS_ENCHANTED = MolangVars.id("is_enchanted");
    private static final int V_HAS_TRIM = MolangVars.id("has_trim");
    private static final int V_TRIM_PATH = MolangVars.id("trim_path");
    private static final int V_IS_PAPERDOLL = MolangVars.id("is_paperdoll");
    private static final Map<class_1297, State> STATES = new WeakHashMap<class_1297, State>();
    private static final Pattern JAVA_LEATHER = Pattern.compile("textures/entity/equipment/([a-z_]+)/leather\\.png");
    private static final Map<class_2960, Optional<class_2960>> LEATHER_OVERLAYS = new ConcurrentHashMap<class_2960, Optional<class_2960>>();
    private static int leatherGeneration = -1;

    private Attachables() {
    }

    private static synchronized void ensureLoaded() {
        int generation = AnimationLookup.generation();
        String experience = Experience.current();
        if (generation != seenGeneration || !experience.equals(seenExperience)) {
            seenGeneration = generation;
            seenExperience = experience;
            BUNDLES.clear();
            STATES.clear();
            HashMap<String, List<Candidate>> out = new HashMap<String, List<Candidate>>();
            class_2960 indexFile = Experience.resolve(INDEX);
            Optional res = class_310.method_1551().method_1478().method_14486(indexFile);
            if (res.isEmpty()) {
                ActionsCommon.LOGGER.warn("[ans] {} not found: run the converter (attachables.py); Java item/armour models are used", (Object)INDEX);
                index = out;
            } else {
                try (BufferedReader reader = ((class_3298)res.get()).method_43039();){
                    JsonObject items = JsonParser.parseReader((Reader)reader).getAsJsonObject().getAsJsonObject("items");
                    for (Map.Entry e : items.entrySet()) {
                        if (EXCLUDED.contains(e.getKey())) continue;
                        ArrayList<Candidate> list = new ArrayList<Candidate>();
                        for (JsonElement c : ((JsonElement)e.getValue()).getAsJsonArray()) {
                            JsonArray a = c.getAsJsonArray();
                            class_2960 id = class_2960.method_12829((String)a.get(0).getAsString());
                            if (id == null) continue;
                            list.add(new Candidate(id, a.size() > 1 && !a.get(1).isJsonNull() ? Molang.compile(a.get(1).getAsString()) : null));
                        }
                        out.put((String)e.getKey(), List.copyOf(list));
                    }
                    ActionsCommon.LOGGER.info("[ans] Attachables: {} Java items have a pack attachable", (Object)out.size());
                }
                catch (Exception var16) {
                    ActionsCommon.LOGGER.error("[ans] Could not read {}", (Object)INDEX, (Object)var16);
                }
                index = out;
            }
        }
    }

    private static synchronized AttachableBundle bundle(class_2960 id) {
        return BUNDLES.computeIfAbsent(id, Attachables::load).orElse(null);
    }

    private static Optional<AttachableBundle> load(class_2960 id) {
        class_2960 file = id.method_45134(p -> p + ".json");
        Optional res = class_310.method_1551().method_1478().method_14486(file);
        if (res.isEmpty()) {
            ActionsCommon.LOGGER.warn("[ans] attachable bundle {} not found", (Object)file);
            return Optional.empty();
        }
        try {
            Optional<AttachableBundle> var4;
            try (BufferedReader reader = ((class_3298)res.get()).method_43039();){
                var4 = Optional.of(AttachableBundle.parse(id, JsonParser.parseReader((Reader)reader).getAsJsonObject()));
            }
            return var4;
        }
        catch (Exception var8) {
            ActionsCommon.LOGGER.error("[ans] Could not read attachable bundle {}", (Object)file, (Object)var8);
            return Optional.empty();
        }
    }

    public static String ownerIdentifier(class_1297 owner, EntityRuntime runtime) {
        return runtime != null ? "minecraft:" + runtime.mobId() : class_7923.field_41177.method_10221((class_1299<?>)((Object)owner.method_5864())).toString();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static AttachableBundle select(class_1799 stack, String slot, class_1309 owner, String ownerId, float partialTick) {
        if (ENABLED && !stack.method_7960()) {
            Attachables.ensureLoaded();
            String itemId = class_7923.field_41178.method_10221((class_1792)((Object)stack.method_7909())).toString();
            List<Candidate> list = index.get(itemId);
            if (list != null && (DEV_JAVA_ITEMS.isEmpty() || !DEV_JAVA_ITEMS.contains(itemId))) {
                AttachableBundle b;
                Iterator<Candidate> var7 = list.iterator();
                while (true) {
                    if (!var7.hasNext()) {
                        return null;
                    }
                    Candidate c = var7.next();
                    if (c.condition != null) {
                        boolean ok;
                        MolangContext s = SCRATCH;
                        s.actor = owner;
                        s.entity = owner;
                        s.partialTick = partialTick;
                        s.attachable = new AttachableContext(slot, null, ownerId, false, false);
                        try {
                            ok = c.condition.test(s);
                        }
                        finally {
                            s.actor = null;
                            s.entity = null;
                            s.attachable = null;
                        }
                        if (!ok) continue;
                    }
                    if (!((b = Attachables.bundle(c.bundle)) == null || !b.drawable() || b.wornOnly() && Attachables.isHand(slot) || !b.itemAux.isEmpty() && !Attachables.isHand(slot))) break;
                }
                return b;
            }
            return null;
        }
        return null;
    }

    private static boolean isHand(String slot) {
        return "main_hand".equals(slot) || "off_hand".equals(slot);
    }

    static boolean wearsArmor(class_1309 owner) {
        return owner instanceof class_1657 || owner instanceof class_1531 || MobEquipment.get(owner.method_5864()).armor != null;
    }

    static synchronized State state(class_1297 entity) {
        return STATES.computeIfAbsent(entity, var0x -> new State());
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static EntityRuntime ownerRuntime(class_1297 entity) {
        Class<Attachables> clazz = Attachables.class;
        synchronized (Attachables.class) {
            State s = STATES.get(entity);
            // ** MonitorExit[var2_1] (shouldn't be in output)
            return s == null ? null : s.owner;
        }
    }

    public static class_1304[] slots(class_1309 owner) {
        if (Attachables.wearsArmor(owner)) {
            return ALL_SLOTS;
        }
        return MobEquipment.get(owner.method_5864()).headItems ? HAND_AND_HEAD_SLOTS : HAND_SLOTS;
    }

    public static void installHook() {
        VanillaItemTextures.register();
        EntityRuntime.addPreAnimationHook((entity, runtime, ctx) -> {
            if (ENABLED && entity instanceof class_1309) {
                class_1309 living = (class_1309)entity;
                State st = Attachables.state(entity);
                boolean fp = runtime.isFirstPerson();
                if (fp) {
                    st.fpOwner = runtime;
                } else {
                    st.owner = runtime;
                }
                String ownerId = Attachables.ownerIdentifier(entity, runtime);
                for (class_1304 slot : Attachables.slots(living)) {
                    Integer aux;
                    class_1799 stack = Attachables.holderStack(living, slot);
                    if (stack.method_7960()) continue;
                    String name = SLOT_NAMES.get(slot);
                    AttachableBundle b = Attachables.select(stack, name, living, ownerId, ctx.partialTick);
                    if (b != null && slot == class_1304.field_6173 && b.auxVariable != null && (aux = b.itemAux.get(class_7923.field_41178.method_10221((class_1792)((Object)stack.method_7909())).toString())) != null) {
                        runtime.variables().set(MolangVars.id(b.auxVariable), aux.intValue());
                    }
                    if (b == null || b.parentSetup == null) continue;
                    AttachableContext saved = ctx.attachable;
                    ctx.attachable = new AttachableContext(name, null, ownerId, fp, true);
                    try {
                        b.parentSetup.exec(ctx);
                    }
                    finally {
                        ctx.attachable = saved;
                    }
                }
            }
        });
    }

    static class_1799 holderStack(class_1309 owner, class_1304 slot) {
        return owner.method_6118(slot);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static Frame tick(class_1309 owner, class_1304 slot, class_1799 stack, float partialTick, GeoRenderState renderState, boolean firstPerson) {
        if (ENABLED && !stack.method_7960()) {
            boolean ui;
            State st = Attachables.state((class_1297)owner);
            EntityRuntime ownerRuntime = firstPerson && st.fpOwner != null ? st.fpOwner : st.owner;
            String name = SLOT_NAMES.get(slot);
            String ownerId = Attachables.ownerIdentifier((class_1297)owner, ownerRuntime);
            AttachableBundle b = Attachables.select(stack, name, owner, ownerId, partialTick);
            boolean bl = ui = !firstPerson && owner instanceof class_1657 && UiRender.active();
            String key = name + (firstPerson ? "#fp" : (ui ? "#ui" : ""));
            if (b == null) {
                st.slots.remove(key);
                return null;
            }
            SlotRun run = st.slots.get(key);
            if (run == null || run.bundle != b || run.runtime.generation() != AnimationLookup.generation()) {
                run = new SlotRun(b);
                run.runtime.ui(ui);
                st.slots.put(key, run);
            }
            MolangContext c = run.runtime.context();
            MolangActorRef ref = ownerRuntime == null ? null : new MolangActorRef(ownerRuntime.context(), (class_1297)owner, partialTick);
            c.attachable = new AttachableContext(name, ref, ownerId, firstPerson, false);
            MolangScope vars = run.runtime.variables();
            vars.set(V_IS_ENCHANTED, stack.method_7958() ? 1.0 : 0.0);
            class_2960 trim = slot.method_5925() == class_1304.class_1305.field_6178 ? TrimTextures.texture(stack, slot, b.bundle.textures.get("default")) : null;
            vars.set(V_HAS_TRIM, trim != null ? 1.0 : 0.0);
            if (trim != null) {
                vars.set(V_TRIM_PATH, trim.toString());
            }
            vars.set(V_IS_PAPERDOLL, ui ? 1.0 : 0.0);
            FrameResult frame = Attachables.leatherOverlay(Attachables.itemColors(run.runtime.tick((class_1297)owner, partialTick, renderState), stack));
            HashMap<class_2960, Map<String, String>> binds = new HashMap<class_2960, Map<String, String>>();
            for (RenderLayer layer : frame.layers()) {
                if (binds.containsKey(layer.model())) continue;
                Map<String, MolangExpr> exprs = b.bindings.get(layer.model());
                HashMap<String, String> out = new HashMap<String, String>();
                if (exprs != null) {
                    c.actor = owner;
                    c.entity = owner;
                    c.partialTick = partialTick;
                    MolangContext previous = c.enter();
                    try {
                        for (Map.Entry<String, MolangExpr> e : exprs.entrySet()) {
                            String s;
                            Object object = e.getValue().value(c);
                            if (!(object instanceof String) || (s = (String)object).isEmpty()) continue;
                            out.put(e.getKey(), s.toLowerCase(Locale.ROOT));
                        }
                    }
                    finally {
                        MolangContext.restore(previous);
                        c.actor = null;
                        c.entity = null;
                    }
                }
                binds.put(layer.model(), out);
            }
            if (DEBUG && DEBUG_SEEN.add(owner.method_5628() + ":" + key + ":" + b.identifier + ":" + System.currentTimeMillis() / 3000L)) {
                ActionsCommon.LOGGER.info("[ans-attach] {} #{} {} -> {} layers={} binds={} state={} pose={}", new Object[]{ownerId, owner.method_5628(), key, b.identifier, frame.layers().stream().map(l -> l.model().method_12832() + "|" + l.texture().method_12832()).toList(), binds, run.runtime.describe(false), frame.pose()});
            }
            return new Frame(name, slot, b, run.runtime, frame, binds);
        }
        return null;
    }

    public static void debugAnchors(class_1309 owner, Frame f, FrameResult holder) {
        if (DEBUG && DEBUG_SEEN.add("anchor:" + owner.method_5628() + ":" + f.slot() + ":" + f.bundle().identifier + ":" + System.currentTimeMillis() / 3000L)) {
            ActionsCommon.LOGGER.info("[ans-attach] anchors #{} {}:{}", new Object[]{owner.method_5628(), f.slot(), AttachableRenderer.describeAnchors(f, holder)});
        }
    }

    private static FrameResult itemColors(FrameResult frame, class_1799 stack) {
        boolean masked = false;
        for (RenderLayer l : frame.layers()) {
            masked |= l.changeColor() != 0;
        }
        if (!masked) {
            return frame;
        }
        int color = !stack.method_57826(class_9334.field_49644) && !class_7923.field_41178.method_10221((class_1792)((Object)stack.method_7909())).method_12832().startsWith("leather_") ? -1 : class_9282.method_57470((class_1799)stack, (int)-6265536) | 0xFF000000;
        ArrayList<RenderLayer> out = new ArrayList<RenderLayer>(frame.layers().size());
        for (RenderLayer l : frame.layers()) {
            out.add(l.changeColor() == 0 ? l : new RenderLayer(l.model(), l.texture(), l.materials(), l.visibility(), l.tint(), l.hurtOverlay(), l.ignoreLighting(), l.uvOffsetU(), l.uvOffsetV(), color, l.overlay(), l.uvScaleU(), l.uvScaleV()));
        }
        return new FrameResult(frame.pose(), List.copyOf(out), frame.scaleX(), frame.scaleY(), frame.scaleZ());
    }

    private static FrameResult leatherOverlay(FrameResult frame) {
        int generation = AnimationLookup.generation();
        if (generation != leatherGeneration) {
            leatherGeneration = generation;
            LEATHER_OVERLAYS.clear();
        }
        ArrayList<RenderLayer> out = null;
        for (int i = 0; i < frame.layers().size(); ++i) {
            class_2960 overlay;
            RenderLayer l = frame.layers().get(i);
            class_2960 class_29602 = overlay = "minecraft".equals(l.texture().method_12836()) && JAVA_LEATHER.matcher(l.texture().method_12832()).matches() ? (class_2960)LEATHER_OVERLAYS.computeIfAbsent(l.texture(), t -> {
                class_2960 o = t.method_45136(t.method_12832().replace("/leather.png", "/leather_overlay.png"));
                return class_310.method_1551().method_1478().method_14486(o).isPresent() ? Optional.of(o) : Optional.empty();
            }).orElse(null) : null;
            if (overlay == null) {
                if (out == null) continue;
                out.add(l);
                continue;
            }
            if (out == null) {
                out = new ArrayList<RenderLayer>(frame.layers().subList(0, i));
            }
            out.add(l);
            ArrayList<RenderLayer.MaterialRule> plain = new ArrayList<RenderLayer.MaterialRule>(l.materials().size());
            for (RenderLayer.MaterialRule m : l.materials()) {
                plain.add(new RenderLayer.MaterialRule(m.pattern(), m.kind(), false, m.uvAnim(), false));
            }
            out.add(new RenderLayer(l.model(), overlay, List.copyOf(plain), l.visibility(), l.tint(), l.hurtOverlay(), l.ignoreLighting(), l.uvOffsetU(), l.uvOffsetV(), 0, l.overlay(), l.uvScaleU(), l.uvScaleV()));
        }
        return out == null ? frame : new FrameResult(frame.pose(), List.copyOf(out), frame.scaleX(), frame.scaleY(), frame.scaleZ());
    }

    public static String slotBone(class_1299<?> ownerType, String slot) {
        MobEquipment cfg = ownerType == null ? MobEquipment.DEFAULT : MobEquipment.get(ownerType);
        return switch (slot) {
            case "main_hand" -> cfg.rightItemBone;
            case "off_hand" -> cfg.leftItemBone;
            case "head" -> cfg.headBone;
            case "chest", "torso" -> cfg.bodyBone;
            case "legs" -> cfg.bodyBone;
            case "feet" -> cfg.rightLegBone;
            default -> slot;
        };
    }

    private record Candidate(class_2960 bundle, MolangExpr condition) {
    }

    static final class State {
        EntityRuntime owner;
        EntityRuntime fpOwner;
        final Map<String, SlotRun> slots = new HashMap<String, SlotRun>();

        State() {
        }
    }

    static final class SlotRun {
        final AttachableBundle bundle;
        final EntityRuntime runtime;

        SlotRun(AttachableBundle bundle) {
            this.bundle = bundle;
            this.runtime = new EntityRuntime("attachable/" + bundle.identifier, bundle.bundle);
        }
    }

    public record Frame(String slot, class_1304 javaSlot, AttachableBundle bundle, EntityRuntime runtime, FrameResult frame, Map<class_2960, Map<String, String>> bindings) {
    }

    public record FrameList(List<Frame> frames) {
        public static final DataTicket<FrameList> TICKET = DataTicket.create((String)"ans_attachables", FrameList.class);
    }
}

