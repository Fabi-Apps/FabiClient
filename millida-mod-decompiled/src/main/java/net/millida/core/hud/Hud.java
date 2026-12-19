/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;
import net.millida.core.event.EventBus;
import net.millida.core.event.FrameEvent;
import net.millida.core.event.TickEvent;
import net.millida.core.hud.AnarchyProfile;
import net.millida.core.hud.ClickCounter;
import net.millida.core.hud.EntryList;
import net.millida.core.hud.FeatureControl;
import net.millida.core.hud.FrameCounter;
import net.millida.core.hud.GameOverlays;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudFeed;
import net.millida.core.hud.HudGlue;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudInertia;
import net.millida.core.hud.HudLayout;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.HudOption;
import net.millida.core.hud.HudRegistry;
import net.millida.core.hud.HudSettings;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.HudTracker;
import net.millida.core.hud.KeyBinding;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.ModuleStyle;
import net.millida.core.hud.OverlayCover;
import net.millida.core.hud.Placement;
import net.millida.core.hud.PreviewData;
import net.millida.core.hud.SdlKeys;
import net.millida.core.hud.ServerPolicy;
import net.millida.core.hud.ToggleKey;
import net.millida.core.hud.fight.HitFeed;
import net.millida.core.hud.fight.HurtArcs;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.PxArt;
import net.millida.core.hud.gfx.Type;
import net.millida.core.hud.media.RecIndicator;
import net.millida.core.hud.media.Rewind;
import net.millida.core.hud.modules.impl.player.Zoom;
import net.millida.core.hud.play.NewItemMarks;
import net.millida.core.hud.play.PickupFeed;
import net.millida.core.hud.play.SmartF1;
import net.millida.core.hud.theme.Theme;
import net.millida.core.hud.theme.Themes;
import net.millida.core.hud.visual.FreeLook;
import net.millida.core.hud.visual.cinema.Cinema;
import net.millida.core.platform.ModLogger;
import net.millida.core.quick.Quick;

public final class Hud {
    private final HudRegistry registry;
    private HudSettings settings;
    private final ServerPolicy policy = new ServerPolicy();
    private boolean profiled;
    private final FeatureControl featureControl;
    private final Set<String> capabilities = new HashSet<String>();
    private final FrameCounter frames = new FrameCounter();
    private volatile int gameFps;
    private final ClickCounter leftClicks = new ClickCounter();
    private final ClickCounter rightClicks = new ClickCounter();
    private final ToggleKey sprint = new ToggleKey();
    private final ToggleKey sneak = new ToggleKey();
    private final HudTracker tracker = new HudTracker();
    private final HitFeed hits = new HitFeed();
    private final HurtArcs hurts = new HurtArcs();
    private final HudFeed feed = new HudFeed();
    private final PickupFeed pickups = new PickupFeed();
    private final NewItemMarks marks = new NewItemMarks();
    private int passes;
    private final HudSnapshot game = new HudSnapshot();
    private final HudSnapshot sample = PreviewData.snapshot();
    private Runnable saver;
    private KeyInput keys;
    private String keySpace = "";
    private final Set<String> held = new HashSet<String>();
    private Callable<Boolean> plusSource;
    private Callable<Long> promoSource;
    private int pointerX;
    private int pointerY;
    private long pointerAt = -1L;
    private boolean pointerHeld;
    private String holding;
    private Decor decor;
    private final Map<String, HudLayout.Box> lastBoxes = new HashMap<String, HudLayout.Box>();
    private final Map<String, Shift> shifts = new HashMap<String, Shift>();
    private final HudInertia inertia = new HudInertia();
    private final Set<String> lifted = new HashSet<String>();
    private float liftX;
    private float liftY;
    private float liftScale = 1.0f;
    static final long POINTER_MILLIS = 250L;
    static final float SHIFT_MILLIS = 110.0f;
    private final EventBus events;
    private final Set<String> failedListeners = new HashSet<String>();
    static final int ALT_LEFT_GLFW = 342;
    static final int ALT_RIGHT_GLFW = 346;
    static final int ALT_LEFT_LWJGL = 56;
    static final int ALT_RIGHT_LWJGL = 184;
    private final Set<String> previewFailed = new HashSet<String>();

    public Hud(HudRegistry registry, HudSettings settings) {
        this.registry = registry;
        this.settings = settings;
        this.featureControl = new FeatureControl(this.policy, FeatureControl.moduleIds(registry));
        final Hud self = this;
        this.events = new EventBus(new EventBus.Gate(){

            @Override
            public boolean open(Object listener) {
                return !(listener instanceof HudModule) || self.active((HudModule)listener);
            }
        }, new EventBus.Failure(){

            @Override
            public void failed(Object listener, Object event, Throwable error) {
                self.reportFailure(listener, event, error);
            }
        });
        for (HudModule module : registry.modules()) {
            this.events.register(module);
        }
    }

    public EventBus events() {
        return this.events;
    }

    void reportFailure(Object listener, Object event, Throwable error) {
        ModLogger log;
        String key = listener.getClass().getName() + "/" + event.getClass().getSimpleName();
        if (this.failedListeners.add(key) && (log = HudHooks.logger()) != null) {
            log.warn("FabiClient: " + key + " failed: " + error);
        }
    }

    public HudRegistry registry() {
        return this.registry;
    }

    public HudSettings settings() {
        return this.settings;
    }

    public void settings(HudSettings value) {
        if (value != null) {
            this.settings = value;
        }
    }

    public ServerPolicy policy() {
        return this.policy;
    }

    public FeatureControl featureControl() {
        return this.featureControl;
    }

    public HudSnapshot game() {
        return this.game;
    }

    public Theme theme() {
        Type.family(Type.Family.of(this.settings.font()));
        PxArt.colourful(this.settings.colourIcons());
        Themes.tune(this.settings.accent(), this.settings.corners());
        Theme chosen = Themes.get(this.settings.theme());
        if (chosen.premium() && !this.plus()) {
            chosen = Themes.get(Themes.fallbackId());
        }
        Gfx.cutCorners = !this.settings.roundCorners() || !chosen.roundedCorners();
        return chosen;
    }

    public void saver(Runnable value) {
        this.saver = value;
    }

    public void save() {
        if (this.saver != null) {
            this.saver.run();
        }
    }

    public void keys(String space, KeyInput input) {
        this.keySpace = space == null ? "" : space;
        this.keys = "glfw".equals(this.keySpace) && input != null ? Hud.glfwNumbered(input) : input;
    }

    private static KeyInput glfwNumbered(final KeyInput game) {
        return new KeyInput(){

            @Override
            public boolean down(int code) {
                return game.down(SdlKeys.toGame(code));
            }

            @Override
            public String name(int code) {
                return game.name(code);
            }
        };
    }

    public String keySpace() {
        return this.keySpace;
    }

    public boolean altDown() {
        if (this.keys == null) {
            return false;
        }
        if ("glfw".equals(this.keySpace)) {
            return this.keys.down(342) || this.keys.down(346);
        }
        if ("lwjgl".equals(this.keySpace)) {
            return this.keys.down(56) || this.keys.down(184);
        }
        return false;
    }

    public boolean glfwDown(int code) {
        return this.keys != null && "glfw".equals(this.keySpace) && this.keys.down(code);
    }

    public String keyName(String binding) {
        String local = KeyBinding.in(binding, this.keySpace);
        if (this.keys == null || !KeyBinding.valid(local) || !this.keySpace.equals(KeyBinding.space(local))) {
            return null;
        }
        return this.keys.name(KeyBinding.code(local));
    }

    public void pollKeys(boolean blocked) {
        if (this.keys == null) {
            return;
        }
        boolean changed = false;
        for (HudModule module : this.registry.modules()) {
            boolean down;
            String binding;
            ModuleState state = this.settings.state(module.id());
            String string = binding = state == null || !module.bindable() ? "" : KeyBinding.in(state.toggleKey(), this.keySpace);
            if (binding.isEmpty() || !this.keySpace.equals(KeyBinding.space(binding))) {
                this.held.remove(module.id());
                continue;
            }
            boolean bl = down = !blocked && this.keys.down(KeyBinding.code(binding));
            if (state.holdKey()) {
                if (down) {
                    this.held.add(module.id());
                    continue;
                }
                this.held.remove(module.id());
                continue;
            }
            if (down && this.held.add(module.id()) && !this.blockedByServer(module)) {
                state.enabled(!state.enabled());
                this.feed.toggled(module, state.enabled());
                changed = true;
                continue;
            }
            if (down) continue;
            this.held.remove(module.id());
        }
        if (changed) {
            this.save();
        }
        this.pollOptionKeys(blocked);
        Rewind.pollKeys(this.keys, this.keySpace, blocked);
        Quick.pollKeys(this.keys, this.keySpace, blocked);
    }

    private void pollOptionKeys(boolean blocked) {
        for (HudModule module : this.registry.modules()) {
            ModuleState state = this.settings.state(module.id());
            boolean on = state != null && this.active(module);
            for (HudOption option : module.options()) {
                boolean down;
                if (option instanceof HudOption.Entries) {
                    this.pollEntryKeys(module, state, on, (HudOption.Entries)option, blocked);
                    continue;
                }
                if (!(option instanceof HudOption.Key)) continue;
                String token = module.id() + "#" + option.id;
                String binding = on ? state.text(option.id) : "";
                boolean bl = down = !binding.isEmpty() && this.keySpace.equals(KeyBinding.space(binding)) && this.keys.down(KeyBinding.code(binding));
                if (!down) {
                    this.held.remove(token);
                    module.keyUp(option.id);
                    continue;
                }
                if (!this.held.add(token) || blocked) continue;
                module.keyPressed(option.id);
            }
        }
    }

    private void pollEntryKeys(HudModule module, ModuleState state, boolean on, HudOption.Entries option, boolean blocked) {
        EntryList rows = on ? state.entries(option.id) : EntryList.empty(option.fields.size());
        for (int field = 0; field < option.fields.size(); ++field) {
            if (option.fields.get((int)field).kind != HudOption.Field.Kind.KEY) continue;
            for (int row = 0; row < rows.size(); ++row) {
                boolean down;
                String token = module.id() + "#" + option.id + "#" + row + "#" + field;
                String binding = rows.get(row, field);
                boolean bl = down = !blocked && !binding.isEmpty() && this.keySpace.equals(KeyBinding.space(binding)) && this.keys.down(KeyBinding.code(binding));
                if (!down) {
                    this.held.remove(token);
                    continue;
                }
                if (!this.held.add(token)) continue;
                module.entryKeyPressed(option.id, row);
            }
        }
    }

    public boolean keyHeld(int code) {
        KeyInput input = this.keys;
        return input != null && input.down(code);
    }

    public void provide(String capability) {
        if (capability != null) {
            this.capabilities.add(capability);
        }
    }

    public boolean provided(String capability) {
        return this.capabilities.contains(capability);
    }

    public boolean available(HudModule module) {
        return module.capability() == null || this.capabilities.contains(module.capability());
    }

    public boolean blockedByServer(HudModule module) {
        return this.policy.blocks(module.id()) || this.everyPart(module, false);
    }

    public boolean hidden(HudModule module) {
        return this.policy.hides(module.id()) || this.everyPart(module, true);
    }

    public boolean partActive(String moduleId, String part) {
        return this.active(moduleId) && !this.policy.blocks(part);
    }

    private boolean everyPart(HudModule module, boolean hiddenOnly) {
        List<String> parts = module.parts();
        if (parts.isEmpty()) {
            return false;
        }
        for (String part : parts) {
            if (!(hiddenOnly ? !this.policy.hides(part) : !this.policy.blocks(part))) continue;
            return false;
        }
        return true;
    }

    public boolean listed(HudModule module) {
        return this.available(module) && !this.hidden(module);
    }

    public boolean active(String id) {
        HudModule module = this.registry.get(id);
        return module != null && this.active(module);
    }

    public boolean active(HudModule module) {
        if (!this.settings.enabled()) {
            return false;
        }
        ModuleState state = this.settings.state(module.id());
        if (state == null) {
            return false;
        }
        boolean on = this.holding(state) ? this.held.contains(module.id()) : state.enabled();
        return on && this.available(module) && !this.policy.blocks(module.id()) && !this.locked(module);
    }

    private boolean holding(ModuleState state) {
        if (!state.holdKey()) {
            return false;
        }
        String binding = KeyBinding.in(state.toggleKey(), this.keySpace);
        return !binding.isEmpty() && this.keySpace.equals(KeyBinding.space(binding));
    }

    public ModuleState state(String id) {
        return this.settings.state(id);
    }

    public void plus(Callable<Boolean> source) {
        this.plusSource = source;
    }

    public void promo(Callable<Long> source) {
        this.promoSource = source;
    }

    public long promoLeft() {
        if (this.promoSource == null) {
            return -1L;
        }
        try {
            Long left = this.promoSource.call();
            return left == null ? -1L : left;
        }
        catch (Exception unavailable) {
            return -1L;
        }
    }

    public boolean promo() {
        return this.promoLeft() >= 0L;
    }

    public boolean plus() {
        if (this.plusSource == null) {
            return false;
        }
        try {
            Boolean active = this.plusSource.call();
            return active != null && active != false;
        }
        catch (Exception unavailable) {
            return false;
        }
    }

    public boolean premium(HudModule module) {
        return module.premium();
    }

    public boolean realPlus() {
        return this.plus() && !this.promo();
    }

    public boolean plus(HudModule module) {
        return module != null && module.cosmetic() ? this.realPlus() : this.plus();
    }

    public boolean opened(HudModule module) {
        return module.premium() && !module.cosmetic() && this.promo();
    }

    public boolean locked(HudModule module) {
        return this.premium(module) && !this.plus(module);
    }

    public void gameFps(int value) {
        this.gameFps = value;
    }

    public int fps() {
        int game = this.gameFps;
        if (game > 0) {
            return game;
        }
        return this.frames.perSecond();
    }

    public int leftCps(long now) {
        return this.leftClicks.perSecond(now);
    }

    public int rightCps(long now) {
        return this.rightClicks.perSecond(now);
    }

    public ToggleKey sprintToggle() {
        return this.sprint;
    }

    public ToggleKey sneakToggle() {
        return this.sneak;
    }

    public void frame(long nanos, long millis, boolean attackDown, boolean useDown) {
        this.frames.frame(nanos);
        this.leftClicks.sample(attackDown, millis);
        this.rightClicks.sample(useDown, millis);
        if (this.events.listened(FrameEvent.class)) {
            this.events.post(new FrameEvent(nanos, millis));
        }
    }

    public HudTracker tracker() {
        return this.tracker;
    }

    public HitFeed hits() {
        return this.hits;
    }

    public HurtArcs hurts() {
        return this.hurts;
    }

    public PickupFeed pickups() {
        return this.pickups;
    }

    public NewItemMarks marks() {
        return this.marks;
    }

    public int passes() {
        return this.passes;
    }

    public HudFeed feed() {
        return this.feed;
    }

    public void tick(long now) {
        if (this.game.inWorld) {
            this.profile(this.game.server);
        }
        this.tracker.tick(this.game, now);
        this.hurts.tick(this.game, now);
        this.feed.tick(this.game, now);
        this.pickups.tick(this.game, now);
        if (this.active("new_item_mark")) {
            this.marks.tick(this.game, NewItemMarks.clearsOnClose(this.state("new_item_mark")));
        } else {
            this.marks.reset();
        }
        if (this.events.listened(TickEvent.class)) {
            this.events.post(new TickEvent(this.game, now));
        }
    }

    public boolean[] toggles(int sprintPresses, int sneakPresses, boolean blocked) {
        boolean on = this.active("toggle_sprint");
        ModuleState state = this.settings.state("toggle_sprint");
        boolean holdSprint = this.sprint.tick(on && state.bool("sprint"), sprintPresses, blocked);
        boolean holdSneak = this.sneak.tick(on && state.bool("sneak"), sneakPresses, blocked);
        return new boolean[]{holdSprint, holdSneak};
    }

    public void profile(String address) {
        boolean covered = AnarchyProfile.covers(address);
        if (covered != this.profiled) {
            this.profiled = covered;
            this.policy.local(AnarchyProfile.modulesFor(address));
        }
    }

    public void leftServer() {
        this.featureControl.left();
        this.policy.reset();
        this.sprint.reset();
        this.sneak.reset();
    }

    public void decor(Decor value) {
        this.decor = value;
    }

    public void pointer(int x, int y, long now) {
        this.pointerX = x;
        this.pointerY = y;
        this.pointerAt = now;
    }

    public void releasePointer() {
        this.pointerAt = -1L;
        this.pointerHeld = false;
    }

    public void pointerHeld(boolean held) {
        this.pointerHeld = held;
    }

    public boolean pointerHeld(long now) {
        return this.pointerHeld && this.pointing(now);
    }

    boolean pointing(long now) {
        return this.pointerAt >= 0L && Math.abs(now - this.pointerAt) <= 250L;
    }

    public boolean arrangingInChat(long now) {
        return this.pointing(now);
    }

    public void holding(String moduleId) {
        this.holding = moduleId;
    }

    public boolean shown() {
        return this.settings.enabled() && !this.game.hideGui && this.game.inWorld && (!this.game.debugScreen || !this.settings.hideInDebug());
    }

    public boolean click(HudCanvas canvas, Placed placed, int x, int y, int button, long now) {
        float scale = placed.state.scale();
        HudContext context = new HudContext(canvas, this.theme(), this.game, placed.state, this, now, false, placed.pointerX, placed.pointerY);
        return placed.module.click(context, Math.round((float)(x - placed.box.x) / scale), Math.round((float)(y - placed.box.y) / scale), button);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void render(HudCanvas canvas, int screenWidth, int screenHeight, long now) {
        ++this.passes;
        if (!this.settings.enabled() || !this.game.inWorld) {
            return;
        }
        SmartF1.Pass pass = SmartF1.pass(this, this.game.hideGui);
        if (pass == SmartF1.Pass.NONE) {
            return;
        }
        boolean crosshairOnly = pass == SmartF1.Pass.CROSSHAIR;
        this.hits.observe(this.game, this.tracker.lastHitAt(), now);
        Theme theme = this.theme();
        for (HudModule module : this.registry.modules()) {
            if (crosshairOnly && !"crosshair".equals(module.id()) || module.positioned() || !this.active(module)) continue;
            module.draw(new HudContext(canvas, theme, this.game, this.settings.state(module.id()), this, now, false), screenWidth, screenHeight);
        }
        if (!crosshairOnly) {
            RecIndicator.draw(canvas, screenWidth, screenHeight, now);
        }
        if (crosshairOnly || this.game.debugScreen && this.settings.hideInDebug()) {
            return;
        }
        if (this.decor != null) {
            this.decor.under(canvas, screenWidth, screenHeight, now);
        }
        boolean swaying = this.settings.inertia() && !this.game.screenOpen;
        this.inertia.follow(swaying, this.game.yaw, this.game.pitch, (float)this.settings.inertiaStrength() / 100.0f, now);
        if (this.autohidden()) {
            return;
        }
        canvas.push();
        canvas.translate(this.inertia.x(), this.inertia.y());
        try {
            for (Placed placed : this.layout(canvas, screenWidth, screenHeight, now, false)) {
                this.draw(canvas, theme, placed, now, false);
            }
        }
        finally {
            canvas.pop();
        }
    }

    public int[] previewSize(HudCanvas canvas, HudModule module, long now) {
        if (!module.positioned() || this.previewFailed.contains(module.id())) {
            return null;
        }
        try {
            int[] size = module.measure(this.previewContext(canvas, module, now));
            return size == null || size[0] <= 0 || size[1] <= 0 ? null : size;
        }
        catch (RuntimeException broken) {
            this.previewFailed(module, broken);
            return null;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void drawPreview(HudCanvas canvas, HudModule module, int[] size, float x, float y, float scale, long now) {
        canvas.push();
        try {
            canvas.translate(x, y);
            canvas.scale(scale);
            module.draw(this.previewContext(canvas, module, now), size[0], size[1]);
        }
        catch (RuntimeException broken) {
            this.previewFailed(module, broken);
        }
        finally {
            canvas.pop();
        }
    }

    private void previewFailed(HudModule module, RuntimeException broken) {
        if (this.previewFailed.add(module.id()) && HudHooks.logger() != null) {
            HudHooks.logger().warn("FabiClient: preview of " + module.id() + " failed: " + broken);
        }
    }

    private HudContext previewContext(HudCanvas canvas, HudModule module, long now) {
        HudSnapshot data = this.game.inWorld ? this.game : this.sample;
        return new HudContext(canvas, this.theme(), data, this.settings.state(module.id()), this, now, true);
    }

    public HudLayout.Box box(String moduleId) {
        return this.lastBoxes.get(moduleId);
    }

    public boolean autohidden() {
        if (!this.active("autohide_hud")) {
            return this.cinemaHides();
        }
        ModuleState state = this.settings.state("autohide_hud");
        return state.bool("zoom") && net.millida.core.zoom.Zoom.client().active() || this.cinemaHides() || state.bool("freelook") && FreeLook.on() || state.bool("thirdPerson") && this.game.thirdPerson || state.bool("sneaking") && this.game.sneaking;
    }

    private boolean cinemaHides() {
        return this.active("zoom") && Zoom.hidesHud(this.settings.state("zoom"), net.millida.core.zoom.Zoom.client().progress()) || Cinema.hidesHud();
    }

    public List<Placed> layout(HudCanvas canvas, int screenWidth, int screenHeight, long now, boolean preview) {
        Theme theme = this.theme();
        HudSnapshot data = preview && !this.game.inWorld ? this.sample : this.game;
        boolean pointing = !preview && this.pointing(now);
        List<Placed> out = new ArrayList<Placed>();
        for (HudModule module : this.registry.modules()) {
            HudContext context;
            if (!module.positioned() || !this.active(module)) continue;
            ModuleState state = this.settings.state(module.id());
            int[] local = pointing ? this.local(module.id(), state.scale()) : null;
            HudContext hudContext = context = local == null ? new HudContext(canvas, theme, data, state, this, now, preview) : new HudContext(canvas, theme, data, state, this, now, preview, local[0], local[1]);
            if (!preview && !module.visible(context)) continue;
            int[] size = module.measure(context);
            int width = HudLayout.scaled(Math.max(1, size[0]), state.scale());
            int height = HudLayout.scaled(Math.max(1, size[1]), state.scale());
            Placement placement = state.placement();
            HudLayout.Box box = new HudLayout.Box(placement.x(width, screenWidth), placement.y(height, screenHeight), width, height);
            if (!preview) {
                box = this.clear(module, box, screenWidth, screenHeight, now);
                this.lastBoxes.put(module.id(), box);
            }
            Placed placed = new Placed(module, state, box, size[0], size[1], context.pointerX, context.pointerY);
            placed.measured = context;
            out.add(placed);
        }
        if (this.settings.glue()) {
            out = this.glued(out, screenWidth, screenHeight, preview);
        }
        return Collections.unmodifiableList(out);
    }

    public HudGlue.Links links() {
        return new HudGlue.Links(){

            @Override
            public HudGlue.Link link(String id) {
                ModuleState state = Hud.this.settings.state(id);
                return state == null ? null : state.glue();
            }

            @Override
            public void link(String id, HudGlue.Link value) {
                ModuleState state = Hud.this.settings.state(id);
                if (state != null) {
                    state.glue(value);
                }
            }

            @Override
            public Iterable<String> ids() {
                ArrayList<String> ids = new ArrayList<String>();
                for (HudModule module : Hud.this.registry.modules()) {
                    if (!module.positioned()) continue;
                    ids.add(module.id());
                }
                return ids;
            }
        };
    }

    private List<Placed> glued(List<Placed> placed, int screenWidth, int screenHeight, boolean preview) {
        HudGlue.Links links = this.links();
        LinkedHashMap<String, HudLayout.Box> own = new LinkedHashMap<String, HudLayout.Box>();
        HashMap<String, Placed> byId = new HashMap<String, Placed>();
        for (Placed each : placed) {
            own.put(each.module.id(), each.box);
            byId.put(each.module.id(), each);
        }
        Map<String, HudLayout.Box> boxes = HudGlue.arrange(links, own, screenWidth, screenHeight);
        ArrayList<Placed> out = new ArrayList<Placed>(placed.size());
        for (Placed each : placed) {
            String id = each.module.id();
            HudLayout.Box box = boxes.get(id);
            int square = HudGlue.square(id, boxes, links, screenWidth, screenHeight);
            Placed root = (Placed)byId.get(HudGlue.shownRoot(links, own, id));
            ModuleStyle plain = each.state.style();
            ModuleStyle style = ModuleStyle.joined(plain, root == null ? plain : root.state.style(), square);
            if (box == each.box && style == plain) {
                out.add(each);
                continue;
            }
            Placed moved = new Placed(each.module, each.state, box, each.width, each.height, each.pointerX, each.pointerY);
            moved.measured = each.measured;
            ModuleStyle moduleStyle = moved.style = style == plain ? null : style;
            if (!preview) {
                this.lastBoxes.put(id, box);
            }
            out.add(moved);
        }
        return out;
    }

    public void lift(Collection<String> moduleIds, float centreX, float centreY, float scale) {
        this.lifted.clear();
        if (moduleIds != null && scale != 1.0f) {
            this.lifted.addAll(moduleIds);
        }
        this.liftX = centreX;
        this.liftY = centreY;
        this.liftScale = scale;
    }

    private int[] local(String moduleId, float scale) {
        HudLayout.Box last = this.lastBoxes.get(moduleId);
        if (last == null || !last.contains(this.pointerX, this.pointerY)) {
            return null;
        }
        return new int[]{Math.round((float)(this.pointerX - last.x) / scale), Math.round((float)(this.pointerY - last.y) / scale)};
    }

    List<HudLayout.Box> obstacles(HudModule module, int screenWidth, int screenHeight) {
        ArrayList<HudLayout.Box> out = new ArrayList<HudLayout.Box>();
        if (this.active("boss_bar")) {
            HudLayout.Box own = this.lastBoxes.get("boss_bar");
            if (own != null && !"boss_bar".equals(module.id()) && OverlayCover.bossBars(this.game.bossBars, OverlayCover.now()) > 0) {
                out.add(own);
            }
        } else {
            int boss = GameOverlays.bossBottom(OverlayCover.bossBars(this.game.bossBars, OverlayCover.now()), screenHeight);
            if (boss > 0) {
                int width = 190;
                out.add(new HudLayout.Box((screenWidth - width) / 2, 0, width, boss));
            }
        }
        if (module.dodgesToasts() && this.game.toastBottom > 0) {
            out.add(new HudLayout.Box(screenWidth - 160, 0, 160, this.game.toastBottom));
        }
        return out;
    }

    private HudLayout.Box clear(HudModule module, HudLayout.Box box, int screenWidth, int screenHeight, long now) {
        HudLayout.Box target = module.id().equals(this.holding) ? box : HudLayout.avoid(box, this.obstacles(module, screenWidth, screenHeight), screenWidth, screenHeight);
        float dx = target.x - box.x;
        float dy = target.y - box.y;
        Shift shift = this.shifts.get(module.id());
        if (shift == null) {
            shift = new Shift();
            this.shifts.put(module.id(), shift);
            shift.dx = dx;
            shift.dy = dy;
        } else {
            long elapsed = now - shift.at;
            if (elapsed > 1000L || elapsed < 0L) {
                shift.dx = dx;
                shift.dy = dy;
            } else {
                shift.dx = Hud.ease(shift.dx, dx, elapsed);
                shift.dy = Hud.ease(shift.dy, dy, elapsed);
            }
        }
        shift.at = now;
        if (shift.dx == 0.0f && shift.dy == 0.0f) {
            return box;
        }
        return new HudLayout.Box(box.x + Math.round(shift.dx), box.y + Math.round(shift.dy), box.width, box.height);
    }

    private static float ease(float shown, float target, long elapsed) {
        if (elapsed <= 0L) {
            return shown;
        }
        float next = shown + (target - shown) * (1.0f - (float)Math.exp((float)(-elapsed) / 110.0f));
        return Math.abs(target - next) < 0.5f ? target : next;
    }

    public void draw(HudCanvas canvas, Theme theme, Placed placed, long now, boolean preview) {
        HudSnapshot data = preview && !this.game.inWorld ? this.sample : this.game;
        HudContext context = placed.measured;
        if (context == null || context.canvas != canvas || context.theme != theme || context.game != data || context.now != now || context.preview != preview) {
            context = new HudContext(canvas, theme, data, placed.state, this, now, preview, placed.pointerX, placed.pointerY);
        }
        if (placed.style != null) {
            context = new HudContext(context, placed.style);
        }
        canvas.push();
        if (this.liftScale != 1.0f && this.lifted.contains(placed.module.id())) {
            canvas.translate(this.liftX * (1.0f - this.liftScale), this.liftY * (1.0f - this.liftScale));
            canvas.scale(this.liftScale);
        }
        canvas.translate(placed.box.x, placed.box.y);
        canvas.scale(placed.state.scale());
        placed.module.draw(context, placed.width, placed.height);
        canvas.pop();
    }

    public static interface KeyInput {
        public boolean down(int var1);

        public String name(int var1);
    }

    public static interface Decor {
        public void under(HudCanvas var1, int var2, int var3, long var4);
    }

    public static final class Placed {
        public final HudModule module;
        public final ModuleState state;
        public final HudLayout.Box box;
        final int width;
        final int height;
        final int pointerX;
        final int pointerY;
        HudContext measured;
        ModuleStyle style;

        Placed(HudModule module, ModuleState state, HudLayout.Box box, int width, int height, int pointerX, int pointerY) {
            this.module = module;
            this.state = state;
            this.box = box;
            this.width = width;
            this.height = height;
            this.pointerX = pointerX;
            this.pointerY = pointerY;
        }

        public int baseWidth() {
            return this.width;
        }

        public int baseHeight() {
            return this.height;
        }
    }

    private static final class Shift {
        float dx;
        float dy;
        long at;

        private Shift() {
        }
    }
}

