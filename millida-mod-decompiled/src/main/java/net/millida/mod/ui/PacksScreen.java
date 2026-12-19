/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11905
 *  net.minecraft.class_11908
 *  net.minecraft.class_11909
 *  net.minecraft.class_155
 *  net.minecraft.class_2561
 *  net.minecraft.class_310
 *  net.minecraft.class_3262
 *  net.minecraft.class_3264
 *  net.minecraft.class_332
 *  net.minecraft.class_437
 *  net.minecraft.class_5369
 *  net.minecraft.class_5369$class_5371
 *  net.minecraft.class_5375
 */
package net.millida.mod.ui;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.CopyOption;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.FileVisitOption;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.view.PackBrowser;
import net.millida.core.hud.view.PackScreenView;
import net.millida.core.i18n.Lang;
import net.millida.core.packs.PackCatalog;
import net.millida.core.packs.PackLibrary;
import net.millida.mod.ui.GuiBlit;
import net.millida.mod.ui.ScreenPaint;
import net.minecraft.class_11905;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_155;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_3262;
import net.minecraft.class_3264;
import net.minecraft.class_332;
import net.minecraft.class_437;
import net.minecraft.class_5369;
import net.minecraft.class_5375;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class PacksScreen
extends class_437 {
    private static final int KEY_ESCAPE = 256;
    private static final int KEY_BACKSPACE = 259;
    private static final int KEY_ENTER = 257;
    private static final int KEY_PAD_ENTER = 335;
    private static final int KEY_RIGHT = 262;
    private static final int KEY_LEFT = 263;
    private static PackCatalog catalog;
    private final class_5375 vanilla;
    private final class_5369 model;
    private final ScreenPaint paint = new ScreenPaint();
    private final PackScreenView view;
    private boolean leaving;

    public PacksScreen(class_5375 vanilla, boolean openCatalog) {
        super((class_2561)class_2561.method_43470((String)"FabiClient"));
        this.vanilla = vanilla;
        this.model = PacksScreen.modelOf(vanilla);
        this.view = new PackScreenView(HudHooks.hud(), new Library(), PacksScreen.shared(), PackBrowser.gameVersion(), new PackScreenView.Host(){

            @Override
            public void close() {
                PacksScreen.this.finish();
            }

            @Override
            public void open(String url) {
                PacksScreen.this.paint.openLink(url);
            }
        });
        if (openCatalog) {
            this.view.showCatalog();
        }
    }

    public static boolean wraps(class_5375 screen) {
        return PacksScreen.modelOf(screen) != null;
    }

    private static class_5369 modelOf(class_5375 screen) {
        for (Class<?> type = screen.getClass(); type != null; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (!class_5369.class.isAssignableFrom(field.getType())) continue;
                try {
                    field.setAccessible(true);
                    return (class_5369)field.get(screen);
                }
                catch (ReflectiveOperationException | RuntimeException hidden) {
                    return null;
                }
            }
        }
        return null;
    }

    private static synchronized PackCatalog shared() {
        if (catalog == null) {
            catalog = PackCatalog.online("FabiClientMod");
        }
        return catalog;
    }

    private void finish() {
        if (this.leaving) {
            return;
        }
        this.leaving = true;
        this.vanilla.method_25419();
    }

    static Path fileOf(String id) {
        if (id == null || !id.startsWith("file/") || id.length() <= 5) {
            return null;
        }
        try {
            Path folder = class_310.method_1551().method_1479().toAbsolutePath().normalize();
            Path file = folder.resolve(id.substring(5)).normalize();
            return file.getParent() != null && file.getParent().equals(folder) && Files.exists(file, new LinkOption[0]) ? file : null;
        }
        catch (RuntimeException unknown) {
            return null;
        }
    }

    private static void trash(Path file) throws IOException {
        Path bin;
        String home = System.getProperty("user.home");
        if (System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("mac") && home != null && Files.isDirectory(bin = Paths.get(home, ".Trash"), new LinkOption[0])) {
            String name = file.getFileName().toString();
            try {
                Files.move(file, bin.resolve(name), new CopyOption[0]);
                return;
            }
            catch (FileAlreadyExistsException taken) {
                Files.move(file, bin.resolve(System.currentTimeMillis() + " " + name), new CopyOption[0]);
                return;
            }
            catch (IOException iOException) {
                // empty catch block
            }
        }
        if (Files.isDirectory(file, new LinkOption[0])) {
            try (Stream<Path> tree = Files.walk(file, new FileVisitOption[0]);){
                ArrayList all = new ArrayList();
                tree.forEach(all::add);
                all.sort(Comparator.reverseOrder());
                for (Path each : (Path)(all)) {
                    Files.delete(each);
                }
            }
        } else {
            Files.delete(file);
        }
    }

    public void method_25394(class_332 graphics, int mouseX, int mouseY, float partialTick) {
        this.view.render(this.paint.bind(graphics, this.field_22793), this.field_22789, this.field_22790, mouseX, mouseY, System.currentTimeMillis());
        this.paint.flush();
    }

    public void method_25420(class_332 graphics, int mouseX, int mouseY, float partialTick) {
    }

    public void method_25393() {
        this.vanilla.method_25393();
    }

    public void method_29638(List<Path> paths) {
        this.vanilla.method_29638(paths);
    }

    public boolean method_25402(class_11909 event, boolean doubleClick) {
        return this.view.click((int)event.comp_4798(), (int)event.comp_4799(), event.method_74245()) || super.method_25402(event, doubleClick);
    }

    public boolean method_25403(class_11909 event, double dragX, double dragY) {
        return this.view.drag((int)event.comp_4798(), (int)event.comp_4799()) || super.method_25403(event, dragX, dragY);
    }

    public boolean method_25406(class_11909 event) {
        this.view.release((int)event.comp_4798(), (int)event.comp_4799());
        return super.method_25406(event);
    }

    public boolean method_25401(double mouseX, double mouseY, double amountX, double amountY) {
        return this.view.scroll((int)mouseX, (int)mouseY, amountY) || super.method_25401(mouseX, mouseY, amountX, amountY);
    }

    public boolean method_25400(class_11905 event) {
        boolean typed = false;
        for (char character : Character.toChars(event.comp_4793())) {
            typed |= this.view.type(character);
        }
        return typed || super.method_25400(event);
    }

    public boolean method_25404(class_11908 event) {
        int arrow;
        int key = event.comp_4795();
        if (key == 259 && this.view.backspace()) {
            return true;
        }
        if (key == 256) {
            this.view.back();
            return true;
        }
        int n = arrow = key == 262 ? 1 : (key == 263 ? -1 : 0);
        if (this.view.key(key, key == 257 || key == 335, arrow)) {
            return true;
        }
        return super.method_25404(event);
    }

    public void method_25419() {
        this.finish();
    }

    public boolean method_25421() {
        return true;
    }

    private final class Library
    implements PackLibrary {
        private Library() {
        }

        @Override
        public List<PackLibrary.Item> available() {
            return this.items(PacksScreen.this.model == null ? null : PacksScreen.this.model.method_29639());
        }

        @Override
        public List<PackLibrary.Item> selected() {
            return this.items(PacksScreen.this.model == null ? null : PacksScreen.this.model.method_29643());
        }

        private List<PackLibrary.Item> items(Stream<class_5369.class_5371> entries) {
            ArrayList<PackLibrary.Item> out = new ArrayList<PackLibrary.Item>();
            if (entries != null) {
                entries.forEach(entry -> out.add(new Entry((class_5369.class_5371)entry)));
            }
            return out;
        }

        @Override
        public String rename(PackLibrary.Item item, String name) {
            boolean zip;
            Path file = PacksScreen.fileOf(item.id());
            if (file == null) {
                return Lang.tr("packs.mine.not_file");
            }
            Object clean = name.trim().replaceAll("[\\\\/:*?\"<>|]", "");
            String old = file.getFileName().toString();
            boolean bl = zip = Files.isRegularFile(file, new LinkOption[0]) && old.toLowerCase(Locale.ROOT).endsWith(".zip");
            if (zip && !((String)clean).toLowerCase(Locale.ROOT).endsWith(".zip")) {
                clean = (String)clean + ".zip";
            }
            if (((String)clean).isEmpty() || ((String)clean).startsWith(".") || ((String)clean).equalsIgnoreCase(".zip")) {
                return Lang.tr("packs.mine.bad_name");
            }
            if (((String)clean).equals(old)) {
                return null;
            }
            Path target = file.resolveSibling((String)clean);
            boolean caseOnly = ((String)clean).equalsIgnoreCase(old);
            if (!caseOnly && Files.exists(target, new LinkOption[0])) {
                return Lang.tr("packs.mine.name_taken");
            }
            int place = this.place(item.id());
            try {
                if (caseOnly) {
                    Path step = file.resolveSibling((String)clean + ".millida-rename");
                    this.freeing(item.id(), () -> Files.move(file, step, new CopyOption[0]));
                    Files.move(step, target, new CopyOption[0]);
                } else {
                    this.freeing(item.id(), () -> Files.move(file, target, new CopyOption[0]));
                }
            }
            catch (IOException | RuntimeException busy) {
                return Lang.tr("packs.mine.busy");
            }
            PacksScreen.this.model.method_29981();
            if (place >= 0) {
                this.reselect("file/" + (String)clean, place);
            }
            return null;
        }

        @Override
        public String delete(PackLibrary.Item item) {
            Path file = PacksScreen.fileOf(item.id());
            if (file == null) {
                return Lang.tr("packs.mine.not_file");
            }
            int place = this.place(item.id());
            if (item.selected()) {
                item.toggle();
            }
            try {
                this.freeing(item.id(), () -> PacksScreen.trash(file));
            }
            catch (IOException | RuntimeException busy) {
                if (place >= 0) {
                    this.reselect(item.id(), place);
                }
                return Lang.tr("packs.mine.busy");
            }
            PacksScreen.this.model.method_29981();
            return null;
        }

        private void freeing(String id, FileStep step) throws IOException {
            try {
                step.run();
            }
            catch (IOException refused) {
                if (!this.release(id)) {
                    throw refused;
                }
                step.run();
            }
        }

        private boolean release(String id) {
            ArrayList open = new ArrayList();
            class_310.method_1551().method_1478().method_29213().filter(pack -> id.equals(pack.method_14409())).forEach(open::add);
            for (Object pack2Iter : (open)) {
                class_3262 pack2 = (class_3262)pack2Iter;
                pack2.close();
            }
            return !open.isEmpty();
        }

        private int place(String id) {
            List<PackLibrary.Item> on = this.selected();
            for (int i = 0; i < on.size(); ++i) {
                if (!on.get(i).id().equals(id)) continue;
                return i;
            }
            return -1;
        }

        private void reselect(String id, int place) {
            for (PackLibrary.Item item : this.available()) {
                if (!item.id().equals(id)) continue;
                item.toggle();
                break;
            }
            for (int guard = 0; guard < 200; ++guard) {
                int at = this.place(id);
                if (at < 0 || at >= place) {
                    return;
                }
                PackLibrary.Item item = this.selected().get(at);
                if (!item.canMoveDown()) {
                    return;
                }
                item.moveDown();
            }
        }

        @Override
        public File folder() {
            return class_310.method_1551().method_1479().toFile();
        }

        @Override
        public int resourceFormat() {
            return class_155.method_16673().method_70592(class_3264.field_14188).comp_4416();
        }

        @Override
        public String replaced(PackLibrary.Item old, String fileName) {
            if (PacksScreen.this.model == null) {
                return Lang.tr("packs.mine.convert_failed");
            }
            int place = this.place(old.id());
            PacksScreen.this.model.method_29981();
            String id = "file/" + fileName;
            if (place >= 0) {
                for (PackLibrary.Item item : this.selected()) {
                    if (!item.id().equals(old.id())) continue;
                    item.toggle();
                    break;
                }
                this.reselect(id, place);
            }
            return null;
        }

        @Override
        public String added(String fileName) {
            PackLibrary.Item item2;
            if (PacksScreen.this.model == null) {
                return Lang.tr("packs.install_failed");
            }
            PacksScreen.this.model.method_29981();
            String id = "file/" + fileName;
            for (PackLibrary.Item itemEntry : this.available()) {
                if (!itemEntry.id().equals(id)) continue;
                itemEntry.toggle();
                break;
            }
            if (this.place(id) < 0) {
                return Lang.tr("packs.install_failed");
            }
            for (int guard = 0; guard < 200 && this.place(id) > 0 && (item2 = this.selected().get(this.place(id))).canMoveUp(); ++guard) {
                item2.moveUp();
            }
            PacksScreen.this.model.method_29642();
            return null;
        }

        @Override
        public void openFolder() {
            GuiBlit.open(class_310.method_1551().method_1479().toUri().toString());
        }

        @Override
        public void done() {
            PacksScreen.this.finish();
        }

        @Override
        public void classic() {
            PacksScreen.this.leaving = true;
            class_310.method_1551().method_1507((class_437)PacksScreen.this.vanilla);
        }
    }

    private static final class Entry
    implements PackLibrary.Item {
        private final class_5369.class_5371 entry;

        Entry(class_5369.class_5371 entry) {
            this.entry = entry;
        }

        @Override
        public String id() {
            return this.entry.method_48276();
        }

        @Override
        public String title() {
            return Entry.plain(this.entry.method_29650());
        }

        @Override
        public String description() {
            return Entry.plain(this.entry.method_29651());
        }

        @Override
        public Object icon() {
            return this.entry.method_30286();
        }

        @Override
        public boolean selected() {
            return this.entry.method_29660();
        }

        @Override
        public boolean compatible() {
            return this.entry.method_29648().method_14437();
        }

        @Override
        public boolean fixed() {
            return this.entry.method_29654() || this.entry.method_29660() && !this.entry.method_29662();
        }

        @Override
        public boolean canMoveUp() {
            return this.entry.method_29663();
        }

        @Override
        public boolean canMoveDown() {
            return this.entry.method_29664();
        }

        @Override
        public void toggle() {
            if (this.entry.method_29660()) {
                if (this.entry.method_29662()) {
                    this.entry.method_29657();
                }
            } else if (this.entry.method_29661()) {
                this.entry.method_29656();
            }
        }

        @Override
        public void moveUp() {
            this.entry.method_29658();
        }

        @Override
        public void moveDown() {
            this.entry.method_29659();
        }

        @Override
        public boolean file() {
            return this.entry.method_48276().startsWith("file/");
        }

        private static String plain(class_2561 text) {
            return text == null ? "" : text.getString().replaceAll("\u00a7.", "").trim();
        }
    }

    private static interface FileStep {
        public void run() throws IOException;
    }
}

