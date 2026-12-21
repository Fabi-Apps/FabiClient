#!/usr/bin/env python3
"""Port Velo Client (MIT, 1.21.11 Yarn) menu stack into FabiClient (Mojmap 1.21.11).
Mechanical pass + embedded hand-written stub files. Idempotent: regenerates ui/velo + modules/veloapi."""
import re, os

VELO = "/home/z/my-project/velo-src/src/client/java/net/veloclient/velo/client"
VELO_MAIN = "/home/z/my-project/velo-src/src/main/java/net/veloclient/velo/module"
FABI = "/home/z/my-project/fabi-src/fabiclient-mod/src/client/java/com/fabiclient/mod"

VERSION = (1, 21, 11)

def ver_tuple(s):
    parts = []
    for p in s.split("."):
        try: parts.append(int(p))
        except: parts.append(0)
    return tuple(parts)

def eval_cond(cond):
    cond = cond.strip()
    # compound: split on && / || (no parens used in this repo)
    if '||' in cond:
        return any(eval_cond(p) for p in cond.split('||'))
    if '&&' in cond:
        return all(eval_cond(p) for p in cond.split('&&'))
    m = re.match(r'(<|>|>=|<=|==)\s*([0-9.]+)$', cond)
    if not m: return False
    op, v = m.group(1), ver_tuple(m.group(2))
    return {'<': VERSION < v, '>': VERSION > v, '>=': VERSION >= v, '<=': VERSION <= v, '==': VERSION == v}[op]

def strip_stonecutter(src):
    out = []
    stack = []
    dir_re = re.compile(r'^\s*(?:\*/)?//\?\s*(.*?)\s*$')
    for line in src.split("\n"):
        m = dir_re.match(line)
        if m:
            t = m.group(1).strip()
            if t.startswith("if "):
                stack.append([eval_cond(t[3:].rstrip("{").strip()), None])
                stack[-1][1] = stack[-1][0]; continue
            if t.startswith("} else if"):
                cond = t[len("} else if"):].rstrip("{").strip()
                any_kept = stack[-1][1]
                kept = (not any_kept) and eval_cond(cond)
                stack.pop(); stack.append([kept, any_kept or kept]); continue
            if t.startswith("} else"):
                any_kept = stack[-1][1]
                kept = not any_kept
                stack.pop(); stack.append([kept, any_kept or kept]); continue
            if t.startswith("}"):
                if stack: stack.pop()
                continue
            continue
        if stack and not all(s[0] for s in stack):
            continue
        out.append(line)
    return "\n".join(out)

IMPORT_MAP = [
    ("net.minecraft.client.gui.screen.narration.NarrationMessageBuilder", "net.minecraft.client.gui.narration.NarrationElementOutput"),
    ("net.minecraft.client.gui.screen.narration.NarrationPart", "net.minecraft.client.gui.narration.NarratedElementType"),
    ("net.minecraft.client.gui.widget.ClickableWidget", "net.minecraft.client.gui.components.AbstractWidget"),
    ("net.minecraft.client.gui.widget.ButtonWidget", "net.minecraft.client.gui.components.Button"),
    ("net.minecraft.client.gui.widget.TextWidget", "net.minecraft.client.gui.components.StringWidget"),
    ("net.minecraft.client.gui.widget.TextFieldWidget", "net.minecraft.client.gui.components.EditBox"),
    ("net.minecraft.client.gui.widget.PlayerSkinWidget", "net.minecraft.client.gui.components.PlayerSkinWidget"),
    ("net.minecraft.client.gui.screen.narration.", "net.minecraft.client.gui.narration."),
    ("net.minecraft.client.gui.screen.TitleScreen", "net.minecraft.client.gui.screens.TitleScreen"),
    ("net.minecraft.client.gui.screen.GameMenuScreen", "net.minecraft.client.gui.screens.PauseScreen"),
    ("net.minecraft.client.gui.screen.Screen", "net.minecraft.client.gui.screens.Screen"),
    ("net.minecraft.client.gui.screen.SplashTextRenderer", "net.minecraft.client.gui.components.SplashRenderer"),
    ("net.minecraft.client.gui.LogoDrawer", "net.minecraft.client.gui.components.LogoRenderer"),
    ("net.minecraft.client.gui.DrawContext", "net.minecraft.client.gui.GuiGraphics"),
    ("net.minecraft.client.gui.ScreenRect", "net.minecraft.client.gui.navigation.ScreenRectangle"),
    ("net.minecraft.client.gui.Click", "net.minecraft.client.input.MouseButtonEvent"),
    ("net.minecraft.client.render.entity.state.PlayerEntityRenderState", "net.minecraft.client.renderer.entity.state.PlayerRenderState"),
    ("net.minecraft.client.render.entity.state.LivingEntityRenderState", "net.minecraft.client.renderer.entity.state.LivingEntityRenderState"),
    ("net.minecraft.client.render.entity.state.EntityRenderState", "net.minecraft.client.renderer.entity.state.EntityRenderState"),
    ("net.minecraft.client.render.entity.EntityRenderer", "net.minecraft.client.renderer.entity.EntityRenderer"),
    ("net.minecraft.client.render.entity.EntityRenderManager", "net.minecraft.client.renderer.entity.EntityRenderDispatcher"),
    ("net.minecraft.client.render.VertexConsumer", "com.mojang.blaze3d.vertex.VertexConsumer"),
    ("net.minecraft.client.gui.render.state.SimpleGuiElementRenderState", "net.minecraft.client.gui.render.state.GuiElementRenderState"),
    ("net.minecraft.client.font.TextRenderer", "net.minecraft.client.gui.Font"),
    ("net.minecraft.client.gl.RenderPipelines", "net.minecraft.client.renderer.RenderPipelines"),
    ("net.minecraft.client.texture.NativeImageBackedTexture", "net.minecraft.client.renderer.texture.DynamicTexture"),
    ("net.minecraft.client.texture.NativeImage", "com.mojang.blaze3d.platform.NativeImage"),
    ("net.minecraft.client.texture.TextureSetup", "net.minecraft.client.gui.render.TextureSetup"),
    ("net.minecraft.client.texture.TextureManager", "net.minecraft.client.renderer.texture.TextureManager"),
    ("net.minecraft.client.texture.AbstractTexture", "net.minecraft.client.renderer.texture.AbstractTexture"),
    ("net.veloclient.velo.profile.VeloProfileStore", "com.fabiclient.mod.ui.velo.util.VeloProfileStore"),
    ("net.veloclient.velo.profile.VeloProfileManager", "com.fabiclient.mod.ui.velo.util.VeloProfileManager"),
    ("net.minecraft.client.MinecraftClient", "net.minecraft.client.Minecraft"),
    ("net.minecraft.text.MutableText", "net.minecraft.network.chat.MutableComponent"),
    ("net.minecraft.text.Style", "net.minecraft.network.chat.Style"),
    ("net.minecraft.text.Text", "net.minecraft.network.chat.Component"),
    ("net.minecraft.text.TranslatableTextContent", "net.minecraft.network.chat.contents.TranslatableContents"),
    ("net.minecraft.text.StyleSpriteSource", "net.minecraft.network.chat.FontDescription"),
    ("net.minecraft.text.OrderedText", "net.minecraft.util.FormattedCharSequence"),
    ("net.minecraft.util.Identifier", "net.minecraft.resources.Identifier"),
    ("net.minecraft.item.ItemStack", "net.minecraft.world.item.ItemStack"),
    ("net.minecraft.item.Item", "net.minecraft.world.item.Item"),
    ("net.minecraft.entity.player.PlayerEntity", "net.minecraft.world.entity.player.Player"),
    ("net.minecraft.entity.player.SkinTextures", "net.minecraft.world.entity.player.PlayerSkin"),
    ("net.minecraft.entity.player.PlayerSkinType", "net.minecraft.world.entity.player.PlayerModelType"),
]

VELO_PKGS = [
    ("net.veloclient.velo.client.gui.widget", "com.fabiclient.mod.ui.velo.widget"),
    ("net.veloclient.velo.client.gui.title", "com.fabiclient.mod.ui.velo.title"),
    ("net.veloclient.velo.client.gui.window", "com.fabiclient.mod.ui.velo.window"),
    ("net.veloclient.velo.client.gui.glass", "com.fabiclient.mod.ui.velo.glass"),
    ("net.veloclient.velo.client.gui.drawer", "com.fabiclient.mod.ui.velo.drawer"),
    ("net.veloclient.velo.client.gui.store", "com.fabiclient.mod.ui.velo.store"),
    ("net.veloclient.velo.client.gui.VeloScreens", "com.fabiclient.mod.ui.velo.FabiScreens"),
    ("net.veloclient.velo.client.gui.VeloFonts", "com.fabiclient.mod.ui.velo.VeloFonts"),
    ("net.veloclient.velo.client.gui.PlayerHeads", "com.fabiclient.mod.ui.velo.PlayerHeads"),
    ("net.veloclient.velo.client.gui.VeloBadge", "com.fabiclient.mod.ui.velo.VeloBadge"),
    ("net.veloclient.velo.client.gui.RemoteTextureLoader", "com.fabiclient.mod.ui.velo.RemoteTextureLoader"),
    ("net.veloclient.velo.client.gui", "com.fabiclient.mod.ui.velo"),
    ("net.veloclient.velo.client.theme", "com.fabiclient.mod.ui.velo.theme"),
    ("net.veloclient.velo.client.hud", "com.fabiclient.mod.ui.velo.hud"),
    ("net.veloclient.velo.client.sound", "com.fabiclient.mod.ui.velo.util"),
    ("net.veloclient.velo.client.util", "com.fabiclient.mod.ui.velo.util"),
    ("net.veloclient.velo.module", "com.fabiclient.mod.modules.veloapi"),
    ("net.veloclient.velo.client.network.SocialClient", "com.fabiclient.mod.ui.velo.util.SocialClient"),
    ("net.veloclient.velo.client.network.StoreClient", "com.fabiclient.mod.ui.velo.util.StoreClient"),
    ("net.veloclient.velo.client.keybind.ChordKeybinds", "com.fabiclient.mod.ui.velo.util.ChordKeybinds"),
    ("net.veloclient.velo.client.keybind.VeloKeybinds", "com.fabiclient.mod.ui.velo.util.VeloKeybinds"),
    ("net.veloclient.velo.client.profile.VeloProfileStore", "com.fabiclient.mod.ui.velo.util.VeloProfileStore"),
    ("net.veloclient.velo.client.Preview", "com.fabiclient.mod.ui.velo.client.Preview"),
    ("net.veloclient.velo.client.social.FriendStatus", "com.fabiclient.mod.ui.velo.util.FriendStatus"),
    ("net.veloclient.velo.client.social.VoiceRing", "com.fabiclient.mod.ui.velo.util.VoiceRing"),
    ("net.veloclient.velo.client.social.NotificationOverlay", "com.fabiclient.mod.ui.velo.util.NotificationOverlay"),
    ("net.veloclient.velo.client.emotes.EmoteCatalog", "com.fabiclient.mod.ui.velo.util.EmoteCatalog"),
    ("net.veloclient.velo.client.emotes.EmoteFigure", "com.fabiclient.mod.ui.velo.widget.EmoteFigure"),
    ("net.veloclient.velo.client.cosmetics.RemoteAssets", "com.fabiclient.mod.ui.velo.util.RemoteAssets"),
    ("net.veloclient.velo.devbuild.accounts.AccountSwitcher", "com.fabiclient.mod.ui.velo.util.AccountSwitcher"),
    ("net.veloclient.velo.preview.guide.GuideTrigger", "com.fabiclient.mod.ui.velo.util.GuideTrigger"),
    ("net.veloclient.velo.config.ConfigManager", "com.fabiclient.mod.core.ConfigManager"),
    ("net.veloclient.velo.client.namestyle.NameStyles", "com.fabiclient.mod.ui.velo.util.NameStyles"),
    ("net.veloclient.velo.client.keybind.MenuKeySync", "com.fabiclient.mod.ui.velo.util.MenuKeySync"),
    ("net.veloclient.velo.client.network.VeloUserRegistry", "com.fabiclient.mod.ui.velo.util.VeloUserRegistry"),
    ("net.veloclient.velo.client.network.StoreClient", "com.fabiclient.mod.ui.velo.util.StoreClient"),
    ("net.veloclient.velo.client.cosmetics.GifDecoder", "com.fabiclient.mod.ui.velo.util.GifDecoder"),
    ("net.veloclient.velo.client.cosmetics.wings.WingsManager", "com.fabiclient.mod.ui.velo.util.WingsManager"),
    ("net.veloclient.velo.config.VeloPaths", "com.fabiclient.mod.core.FabiPaths"),
    ("net.veloclient.velo.config", "com.fabiclient.mod.core"),
]

TOKEN_MAP = [
    ("VeloScreens", "FabiScreens"),
    ("VeloPaths", "FabiPaths"),
    ("net.veloclient.velo.VeloClient.LOGGER", "com.fabiclient.mod.FabiClientMod.LOGGER"),
    ("appendNarrations", "updateWidgetNarration"),
    ("appendClickableNarrations", "updateWidgetNarration"),
    ("NarrationPart.TITLE", "NarratedElementType.TITLE"),
    ("NarrationPart.USAGE", "NarratedElementType.USAGE"),
    ("NarrationPart.HINT", "NarratedElementType.HINT"),
    ("Text.literal(", "Component.literal("),
    ("Text.translatable(", "Component.translatable("),
    ("Text.empty()", "Component.empty()"),
    ("Text.of(", "Component.literal("),
    ("drawCenteredTextWithShadow", "drawCenteredString"),
    ("drawTextWithShadow", "drawString"),
    ("drawText(", "drawString("),
    ("context.getMatrices()", "context.pose()"),
    ("gfx.getMatrices()", "gfx.pose()"),
    ("getScaledWidth()", "getGuiScaledWidth()"),
    ("getScaledHeight()", "getGuiScaledHeight()"),
    ("context.scissorStack.peekLast()", "com.fabiclient.mod.ui.velo.util.GuiAccess.peekScissor(context)"),
    ("context.scissorStack.peek()", "com.fabiclient.mod.ui.velo.util.GuiAccess.peekScissor(context)"),
    ("context.state.addSimpleElement(", "com.fabiclient.mod.ui.velo.util.GuiAccess.submit(context, "),
    ("context.guiRenderState.addGuiElement(", "com.fabiclient.mod.ui.velo.util.GuiAccess.submit(context, "),
    ("TextureSetup.empty()", "TextureSetup.noTexture()"),
    ("setupVertices", "buildVertices"),
    ("vertices.vertex(matrix, ", "vertices.addVertexWith2DPose(matrix, "),
    ("transformEachVertex", "transformMaxBounds"),
    ("ButtonWidget.builder(", "Button.builder("),
    ("builder.put(", "builder.add("),
    ("KeyInput", "KeyEvent"),
    ("CharInput", "CharacterEvent"),
    ("font.getWidth(", "font.width("),
    ("renderer.getWidth(", "renderer.width("),
    ("font.fontHeight", "font.lineHeight"),
    (".currentScreen", ".screen"),
    ("drawTexture(", "blit("),
    ("wrapLines(", "split("),
    ("this.client", "this.minecraft"),
    ("getRenderTickCounter().getDynamicDeltaTicks()", "getDeltaTracker().getRealtimeDeltaTicks()"),
    (".world()", ".level()"),
    ("context.world", "context.level"),
    ("client.world", "client.level"),
    ("mc.world", "mc.level"),
    ("this.world", "this.level"),
    ("getInstance().world", "getInstance().level"),
    ("this.applyBlur(context)", "this.renderBlurredBackground(context)"),
    ("clearChildren()", "clearWidgets()"),
    ("setDrawsBackground(", "setBordered("),
    ("addDrawableChild(", "addRenderableWidget("),
    (".options.write()", ".options.save()"),
    ("getColorArgb(", "getPixel("),
    ("setColorArgb(", "setPixel("),
    ("registerTexture(", "register("),
    ("destroyTexture(", "release("),
    (".getHandle()", ".handle()"),
    (".getFramebuffer()", ".getMainRenderTarget()"),
    (".getColorAttachment()", ".getColorTexture()"),
    ("getMenuBackgroundBlurrinessValue()", "getMenuBackgroundBlurriness()"),
    ("this.glTexture", "this.texture"),
    ("this.glTextureView", "this.textureView"),
    (".getSamplerCache().get(FilterMode.", ".getSamplerCache().getClampToEdge(FilterMode."),
    ("context.applyBlur()", "context.blurBeforeThisStratum()"),
    ("createNewRootLayer()", "nextStratum()"),
    ("RenderPipelines.POSITION_TEX_COLOR_SNIPPET", "com.fabiclient.mod.mixin.RenderPipelinesAccessor.guiTexturedSnippet()"),
    ("getScaledWindowWidth()", "getWindow().getGuiScaledWidth()"),
    ("getScaledWindowHeight()", "getWindow().getGuiScaledHeight()"),
    ("ServerData.ServerType.OTHER", "ServerData.Type.OTHER"),
    ("context.setCursor(", "context.requestCursor("),
    ("net.minecraft.client.gui.cursor.StandardCursors.IBEAM", "com.mojang.blaze3d.platform.cursor.CursorTypes.IBEAM"),
    ("net.veloclient.velo.client.ModMenuScreen.addonsAvailable()", "false"),
    ("com.fabiclient.mod.ui.velo.ModMenuScreen.addonsAvailable()", "false"),
    ("addSelectableChild(", "addWidget("),
    (".getText()", ".getValue()"),
    (".getInputStream()", ".open()"),
    ("context.getWindow().getGuiScaledWidth()", "Minecraft.getInstance().getWindow().getGuiScaledWidth()"),
    ("context.getWindow().getGuiScaledHeight()", "Minecraft.getInstance().getWindow().getGuiScaledHeight()"),
    ("net.veloclient.velo.client.modules.qol.SmallCapsModule.setHudRenderActive(true);", "/* fabiclient */;"),
    ("net.veloclient.velo.client.modules.qol.SmallCapsModule.setHudRenderActive(false);", "/* fabiclient */;"),
    ("net.veloclient.velo.client.modules.qol.CustomCrosshairModule.renderIfEquipped(context, sw, sh, false);", "/* fabiclient */;"),
    ("getCurrentFps()", "getFps()"),
    ("getNetworkHandler()", "getConnection()"),
    ("getPlayerListEntry(", "getPlayerInfo("),
    ("player.getUuid()", "player.getUUID()"),
    ("getSession().getUsername()", "getUser().getName()"),
    ("getSession().getUuidOrNull()", "getGameProfile() == null ? \"\" : String.valueOf(net.minecraft.client.Minecraft.getInstance().getGameProfile().id())"),
    ("net.minecraft.client.network.AllowedAddressResolver.DEFAULT.resolve(", "net.minecraft.client.multiplayer.resolver.ServerNameResolver.DEFAULT.resolveAddress("),
    ("net.minecraft.client.network.ServerAddress.parse(", "net.minecraft.client.multiplayer.resolver.ServerAddress.parseString("),
    ("socket.open()", "socket.getInputStream()"),
    ("getCurrentServerEntry()", "getCurrentServer()"),
    ("net.minecraft.client.resource.language.I18n", "net.minecraft.client.resources.language.I18n"),
    (".getFavicon()", ".getIconBytes()"),
    ("InputConstants.Type.KEYSYM.createFromCode(", "InputConstants.Type.KEYSYM.getOrCreate("),
    ("ClipRecorder.active()", "com.fabiclient.mod.ui.velo.util.ClipRecorder.active()"),
    ("ClipRecorder.bufferedSeconds()", "com.fabiclient.mod.ui.velo.util.ClipRecorder.bufferedSeconds()"),
    ("ClipRecorder.save(", "com.fabiclient.mod.ui.velo.util.ClipRecorder.save("),
    ("I18n.translate(", "I18n.get("),
    ("net.veloclient.velo.client.cosmetics.GifDecoder.decodeCanvases(", "com.fabiclient.mod.ui.velo.util.GifDecoder.decodeCanvases("),
    ("net.veloclient.velo.client.network.VeloUserRegistry.", "com.fabiclient.mod.ui.velo.util.VeloUserRegistry."),
    ("net.veloclient.velo.client.network.StoreClient.", "com.fabiclient.mod.ui.velo.util.StoreClient."),
    ("MenuInfo.worldName()", "MenuInfo.worldName()"),
    ("FontDescription.Font(", "FontDescription.Resource("),
    ("FontDescription.Font", "FontDescription.Resource"),
    ("net.minecraft.client.option.GameOptions", "net.minecraft.client.Options"),
    ("net.minecraft.client.util.InputUtil.Type.KEYSIM", "com.mojang.blaze3d.platform.InputConstants.Type.KEYSIM"),
    ("net.minecraft.client.util.InputUtil.Type.KEYSYM", "com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM"),
    ("net.veloclient.velo.client.modules.qol.AttackIndicatorModule.renderUnderCrosshair(context, sw, sh, 9);", "/* fabiclient */;"),
    ("StyleSpriteSource.Font(", "FontDescription.Resource("),
    ("StyleSpriteSource.Font", "FontDescription.Resource"),
    ("getPlayerList()", "getOnlinePlayers()"),
    ("createFromCode(", "getOrCreate("),
    ("key.getTranslationKey()", "key.getName()"),
    ("HudEditScreen", "HudEditorScreen"),
    ("getInetSocketAddress()", "asInetSocketAddress()"),
    ("net.minecraft.client.option.ServerList", "net.minecraft.client.multiplayer.ServerList"),
    ("loadFile()", "load()"),
    ("get(i).address", "get(i).ip"),
    ("return new Object[] {entry.name, entry.address, entry.getIconBytes()};", "return new Object[] {entry.name, entry.ip, entry.getIconBytes()};"),
    ("new Object[] {entry.name, entry.address, entry.getIconBytes()}", "new Object[] {entry.name, entry.ip, entry.getIconBytes()}"),
    ("I18n.translate(", "I18n.get("),
    ("FabiPaths.accountConfig(", "FabiPaths.config().resolve("),
    ("FabiPaths.ensureDirectories();", "/* fabiclient: dirs exist */;"),
    ("AtomicFiles.write(file, bytes);", "Files.write(file, bytes, java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.TRUNCATE_EXISTING);"),
    ("if (PER_ACCOUNT.contains(moduleId)) {\n\t\t\tSHARED_FILES.noteWritten(file, bytes);\n\t\t}", "/* fabiclient: no locker sync */"),
]

SHORT_NAMES = [
    ("MinecraftClient", "Minecraft"),
    ("TranslatableTextContent", "TranslatableContents"),
    ("NarrationMessageBuilder", "NarrationElementOutput"),
    ("NarrationPart", "NarratedElementType"),
    ("MutableText", "MutableComponent"),
    ("ClickableWidget", "AbstractWidget"),
    ("ButtonWidget", "Button"),
    ("TextWidget", "StringWidget"),
    ("TextFieldWidget", "EditBox"),
    ("GameMenuScreen", "PauseScreen"),
    ("SplashTextRenderer", "SplashRenderer"),
    ("SimpleGuiElementRenderState", "GuiElementRenderState"),
    ("NativeImageBackedTexture", "DynamicTexture"),
    ("PlayerEntity", "Player"),
    ("EntityRenderManager", "EntityRenderDispatcher"),
    ("StyleSpriteSource", "FontDescription"),
    ("TextRenderer", "Font"),
    ("DrawContext", "GuiGraphics"),
    ("SkinTextures", "PlayerSkin"),
    ("Click", "MouseButtonEvent"),
    ("MatrixStack", "Matrix3x2fStack"),
    ("Text", "Component"),
]

ATTR = ("/***************************************************************************\n"
        " * Ported from Velo Client (https://github.com/velo345/velo-client)\n"
        " * Copyright (c) 2026 Velo Client Contributors - MIT License.\n"
        " * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.\n"
        " **************************************************************************/\n")

def transform(content):
    content = strip_stonecutter(content)
    for old, new in VELO_PKGS:
        content = content.replace(old, new)
    for old, new in IMPORT_MAP:
        content = content.replace("import " + old + ";", "import " + new + ";")
        content = re.sub(r'\b' + re.escape(old) + r'\b', new, content)
    for old, new in TOKEN_MAP:
        content = content.replace(old, new)
    content = re.sub(r'\bIdentifier\.of\(([^,()]+)\)', r'Identifier.parse(\1)', content)
    content = content.replace("Identifier.of(", "Identifier.fromNamespaceAndPath(")
    content = content.replace('"velo-client"', '"fabiclient"')
    content = content.replace('"velo-addons"', '"fabiclient"')
    content = content.replace(".color(colors[v])", ".setColor(colors[v])")
    content = re.sub(r'\bScreenRect\b', 'ScreenRectangle', content)
    content = re.sub(r'\btextRenderer\b', 'font', content)
    # second-pass tokens (depend on textRenderer -> font rename)
    content = content.replace("font.getWidth(", "font.width(")
    content = content.replace("renderer.getWidth(", "renderer.width(")
    content = content.replace("font.fontHeight", "font.lineHeight")
    content = content.replace(".getWidth(label", ".width(label")
    content = content.replace("shouldPause", "isPauseScreen")
    content = content.replace("public void close()", "public void onClose()")
    content = content.replace(".options.write()", ".options.save()")
    content = content.replace(".setPlaceholder(", ".setHint(")
    content = content.replace(".setText(", ".setValue(")
    content = content.replace(".setChangedListener(", ".setResponder(")
    content = content.replace("com.fabiclient.mod.ui.velo.HudEditScreen", "com.fabiclient.mod.ui.HudEditorScreen")
    content = content.replace("com.fabiclient.mod.ui.velo.HudEditorScreen", "com.fabiclient.mod.ui.HudEditorScreen")
    # inject imports for stub classes referenced by bare name
    pkg = re.search(r'package ([\w.]+);', content).group(1)
    for cls, imp in [("HudEditorScreen", "com.fabiclient.mod.ui.HudEditorScreen"),
                     ("ClipRecorder", "com.fabiclient.mod.ui.velo.util.ClipRecorder"),
                     ("NameStyles", "com.fabiclient.mod.ui.velo.util.NameStyles"),
                     ("FileManagerOpener", "com.fabiclient.mod.ui.velo.FileManagerOpener"),
                     ("ConfigManager", "com.fabiclient.mod.core.ConfigManager"),
                     ("VeloProfileStore", "com.fabiclient.mod.ui.velo.util.VeloProfileStore"),
                     ("VeloProfileManager", "com.fabiclient.mod.ui.velo.util.VeloProfileManager"),
                     ("ChordKeybinds", "com.fabiclient.mod.ui.velo.util.ChordKeybinds"),
                     ("HudAutoLayout", "com.fabiclient.mod.ui.velo.hud.HudAutoLayout"),
                     ("MediaTextures", "com.fabiclient.mod.ui.velo.media.MediaTextures"),
                     ("ModuleProfiler", "com.fabiclient.mod.ui.velo.util.ModuleProfiler")]:
        if re.search(r'\b' + cls + r'\b', content) and imp.rsplit('.', 1)[1] == cls and pkg != imp.rsplit('.', 1)[0]:
            if ("import " + imp + ";") not in content:
                idx = content.find('\nimport ')
                if idx >= 0:
                    content = content[:idx] + '\nimport ' + imp + ';' + content[idx:]
                else:
                    content = content.replace('package ' + pkg + ';', 'package ' + pkg + ';\n\nimport ' + imp + ';')
    for old, new in SHORT_NAMES:
        content = re.sub(r'\b' + old + r'\b', new, content)
    content = re.sub(r'^import com\.fabiclient\.mod\.ui\.velo\.ModMenuScreen;\s*\n', '', content, flags=re.M)
    content = re.sub(r'^import net\.veloclient\..*;\s*\n', '', content, flags=re.M)
    content = content.replace("drawText(", "drawString(")  # second pass after Text->Component
    return content

# ---------------------------------------------------------------- hand-written stubs
STUBS = {}

STUBS["ui/velo/util/GuiAccess.java"] = '''package com.fabiclient.mod.ui.velo.util;

import com.fabiclient.mod.mixin.GuiGraphicsAccessor;
import com.fabiclient.mod.mixin.ScissorStackAccessor;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.state.GuiElementRenderState;
import net.minecraft.client.gui.render.state.GuiRenderState;

import java.util.Deque;

/** Bridges GuiGraphics' package-private render state + scissor stack to the ported Velo shape renderer. */
public final class GuiAccess {

    private GuiAccess() {
    }

    /** The current scissor rectangle, or null when nothing is scissored. */
    public static ScreenRectangle peekScissor(GuiGraphics gfx) {
        try {
            Object stack = ((GuiGraphicsAccessor) (Object) gfx).fabiclient$scissorStack();
            if (stack == null) {
                return null;
            }
            Deque<ScreenRectangle> deque = ((ScissorStackAccessor) stack).fabiclient$stack();
            return deque.peekLast();
        } catch (Throwable t) {
            return null;
        }
    }

    /** Submits a custom gui element to the frame's render state. */
    public static void submit(GuiGraphics gfx, GuiElementRenderState element) {
        GuiRenderState state = ((GuiGraphicsAccessor) (Object) gfx).fabiclient$guiRenderState();
        if (state != null) {
            state.submitGuiElement(element);
        }
    }
}
'''

STUBS["mixin/GuiGraphicsAccessor.java"] = '''package com.fabiclient.mod.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.render.state.GuiRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(GuiGraphics.class)
public interface GuiGraphicsAccessor {

    // Typed with the real inner type: Loom's mixin remapper cannot infer the field
    // descriptor for Object-returning accessors and leaves the name unmapped, which
    // crashes in production (intermediary) - see InvalidAccessorException.
    @Accessor("scissorStack")
    GuiGraphics.ScissorStack fabiclient$scissorStack();

    @Accessor("guiRenderState")
    GuiRenderState fabiclient$guiRenderState();
}
'''

STUBS["mixin/ScissorStackAccessor.java"] = '''package com.fabiclient.mod.mixin;

import net.minecraft.client.gui.navigation.ScreenRectangle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Deque;

@Mixin(targets = "net.minecraft.client.gui.GuiGraphics$ScissorStack")
public interface ScissorStackAccessor {

    @Accessor("stack")
    Deque<ScreenRectangle> fabiclient$stack();
}
'''

STUBS["ui/velo/util/VeloUiSounds.java"] = '''package com.fabiclient.mod.ui.velo.util;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.ui.UiAudio;

/**
 * FabiClient replacement for Velo's VeloUiSounds: every ported Velo widget routes its
 * click/toggle/slider feedback through here, which plays Fabi's own interface sounds.
 */
public final class VeloUiSounds {

    private VeloUiSounds() {
    }

    /** A plain click (buttons, links, rows). */
    public static void click(float pitch) {
        if (FabiClientMod.isSoundsEnabled()) {
            UiAudio.click();
        }
    }

    /** A switch flipped on or off. */
    public static void toggle(boolean on) {
        if (FabiClientMod.isSoundsEnabled()) {
            UiAudio.toggle(on);
        }
    }

    /** A slider moved one step (throttled, so dragging doesn't machine-gun). */
    private static long lastSlider;

    public static void slider() {
        long now = System.nanoTime();
        if (FabiClientMod.isSoundsEnabled() && now - lastSlider > 45_000_000L) {
            lastSlider = now;
            UiAudio.click();
        }
    }

    /** The window / drawer closing. */
    public static void tab() {
        if (FabiClientMod.isSoundsEnabled()) {
            UiAudio.close();
        }
    }

    /** The R-Shift menu or a Velo window opening. */
    public static void menuOpen() {
        if (FabiClientMod.isSoundsEnabled()) {
            UiAudio.open();
        }
    }

    /** The menu closing. */
    public static void menuClose() {
        if (FabiClientMod.isSoundsEnabled()) {
            UiAudio.close();
        }
    }

    /** Drawer expanding to full mode. */
    public static void expand() {
        if (FabiClientMod.isSoundsEnabled()) {
            UiAudio.open();
        }
    }

    /** Drawer collapsing back to the rail. */
    public static void collapse() {
        if (FabiClientMod.isSoundsEnabled()) {
            UiAudio.close();
        }
    }

    /** Page switch inside the window / drawer. */
    public static void page() {
        if (FabiClientMod.isSoundsEnabled()) {
            UiAudio.click();
        }
    }

    /** Back to the previous drawer page. */
    public static void back() {
        if (FabiClientMod.isSoundsEnabled()) {
            UiAudio.close();
        }
    }

    /** In-drawer guide steps. */
    public static void guideNext() {
        click(1.0f);
    }

    public static void guideBack() {
        click(0.9f);
    }

    public static void guideDone() {
        if (FabiClientMod.isSoundsEnabled()) {
            UiAudio.open();
        }
    }

    /** Played-time narration on the stats strip: true when a sound played recently (suppresses the extra click). */
    public static boolean playedWithin(int seconds) {
        return true;
    }

    /** The soft hover sound when a hotspot is hovered for the first time. */
    public static void hoverSoft() {
        if (FabiClientMod.isSoundsEnabled()) {
            UiAudio.click();
        }
    }

    /** Once-per-launch sound when the game finishes loading. */
    public static void gameLoaded() {
    }
}
'''

STUBS["ui/velo/util/SocialClient.java"] = '''package com.fabiclient.mod.ui.velo.util;

import com.google.gson.JsonObject;
import net.minecraft.client.Minecraft;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * FabiClient stub for Velo's SocialClient (account-linked friends & parties).
 * FabiClient has no social backend: friends lists are empty and every party action
 * reports "unavailable", so the ported menus render exactly like Velo's would for an
 * offline account - minus the backend.
 * Ported from Velo Client (MIT) - see THIRD_PARTY_NOTICES.md.
 */
public final class SocialClient {

    /** Friend record shape read by the ported menus (public fields, like Velo's). */
    public static final class Friend {
        public String uuid;
        public String username;
        public boolean online;
        public long lastOnline;
        public String status;
        public String world;
    }

    /** Snapshot shape read by TitleMenu's footer badge. */
    public static final class State {
        public List<Friend> friends = List.of();
        public List<Object> incoming = List.of();
    }

    private SocialClient() {
    }

    public static String myUuidPublic() {
        var profile = Minecraft.getInstance().getGameProfile();
        return profile == null ? null : String.valueOf(profile.id());
    }

    public static JsonObject party() {
        return null;
    }

    public static List<JsonObject> partyInvites() {
        return List.of();
    }

    public static List<Friend> friends() {
        return List.of();
    }

    public static State snapshot() {
        return null;
    }

    public static int totalUnread() {
        return 0;
    }

    public static boolean isPartyLeader() {
        return false;
    }

    public static java.util.concurrent.CompletableFuture<String> partyRespond(String partyId, boolean accept) {
        return java.util.concurrent.CompletableFuture.completedFuture("FabiClient no tiene social todavia");
    }

    public static CompletableFuture<String> partyCreate() {
        return CompletableFuture.completedFuture("FabiClient no tiene social todavia");
    }

    public static CompletableFuture<String> partyInvite(String uuid) {
        return CompletableFuture.completedFuture("FabiClient no tiene social todavia");
    }

    public static CompletableFuture<String> partyLeave() {
        return CompletableFuture.completedFuture("FabiClient no tiene social todavia");
    }
}
'''

STUBS["ui/velo/store/StoreScreen.java"] = '''package com.fabiclient.mod.ui.velo.store;

import com.fabiclient.mod.ui.velo.widget.VeloDraw;
import com.fabiclient.mod.ui.velo.widget.VeloStyle;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * FabiClient replacement for Velo's StoreScreen: the ported title/pause menus keep their
 * Store buttons, and this screen explains that the store is a Velo Online feature.
 */
public final class StoreScreen extends Screen {

    private final Screen parent;

    public StoreScreen(Screen parent) {
        super(Component.literal("Store"));
        this.parent = parent;
    }

    public static void showEmotes() {
        // Velo Online feature - not available in FabiClient.
    }

    @Override
    public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        int w = 320;
        int x = (this.width - w) / 2;
        int y = this.height / 2 - 44;
        VeloDraw.fillRounded(context, x, y, w, 88, VeloStyle.RADIUS_WINDOW, VeloStyle.window());
        VeloDraw.strokeRounded(context, x, y, w, 88, VeloStyle.RADIUS_WINDOW, 1, VeloStyle.border());
        context.drawCenteredString(this.font, "Store", x + w / 2, y + 14, VeloStyle.text());
        context.drawCenteredString(this.font, "La tienda de cosméticos es una función", x + w / 2, y + 36, VeloStyle.textMuted());
        context.drawCenteredString(this.font, "de Velo Online. FabiClient usa su propio", x + w / 2, y + 48, VeloStyle.textMuted());
        context.drawCenteredString(this.font, "catálogo de cosméticos.", x + w / 2, y + 60, VeloStyle.textMuted());
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
'''

STUBS["ui/velo/FriendsScreen.java"] = '''package com.fabiclient.mod.ui.velo;

import com.fabiclient.mod.ui.velo.widget.VeloDraw;
import com.fabiclient.mod.ui.velo.widget.VeloStyle;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** FabiClient replacement for Velo's FriendsScreen (no social backend yet). */
public final class FriendsScreen extends Screen {

    private final Screen parent;

    public FriendsScreen(Screen parent) {
        super(Component.literal("Friends"));
        this.parent = parent;
    }

    public static void openParty() {
        net.minecraft.client.Minecraft.getInstance().setScreen(new FriendsScreen(null));
    }

    public static void openChat(String uuid) {
        net.minecraft.client.Minecraft.getInstance().setScreen(new FriendsScreen(null));
    }

    @Override
    public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        int w = 320;
        int x = (this.width - w) / 2;
        int y = this.height / 2 - 44;
        VeloDraw.fillRounded(context, x, y, w, 88, VeloStyle.RADIUS_WINDOW, VeloStyle.window());
        VeloDraw.strokeRounded(context, x, y, w, 88, VeloStyle.RADIUS_WINDOW, 1, VeloStyle.border());
        context.drawCenteredString(this.font, "Friends", x + w / 2, y + 14, VeloStyle.text());
        context.drawCenteredString(this.font, "El sistema de amigos y party llega en una", x + w / 2, y + 36, VeloStyle.textMuted());
        context.drawCenteredString(this.font, "futura versión de FabiClient.", x + w / 2, y + 48, VeloStyle.textMuted());
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
'''

STUBS["ui/velo/BugReportScreen.java"] = '''package com.fabiclient.mod.ui.velo;

import com.fabiclient.mod.ui.velo.widget.VeloDraw;
import com.fabiclient.mod.ui.velo.widget.VeloStyle;
import com.fabiclient.mod.ui.velo.widget.VeloUi;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** FabiClient replacement for Velo's BugReportScreen: opens the GitHub issue tracker. */
public final class BugReportScreen extends Screen {

    private final Screen parent;

    public BugReportScreen(Screen parent) {
        super(Component.literal("Report a bug"));
        this.parent = parent;
    }

    @Override
    public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        int w = 340;
        int x = (this.width - w) / 2;
        int y = this.height / 2 - 40;
        VeloDraw.fillRounded(context, x, y, w, 80, VeloStyle.RADIUS_WINDOW, VeloStyle.window());
        VeloDraw.strokeRounded(context, x, y, w, 80, VeloStyle.RADIUS_WINDOW, 1, VeloStyle.border());
        context.drawCenteredString(this.font, "Report a bug", x + w / 2, y + 12, VeloStyle.text());
        context.drawCenteredString(this.font, "Reporta problemas en:", x + w / 2, y + 32, VeloStyle.textMuted());
        context.drawCenteredString(this.font, "github.com/Fabi-Apps/FabiClient/issues", x + w / 2, y + 44, VeloStyle.textMuted());
        int bw = 160;
        int bx = x + (w - bw) / 2;
        int by = y + 58;
        VeloUi.pill(context, bx, by, bw, 16, "Abrir en el navegador", 1, mouseX, mouseY,
                () -> VeloUi.openUrl("https://github.com/Fabi-Apps/FabiClient/issues"));
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
'''

STUBS["ui/velo/util/ClipRecorder.java"] = '''package com.fabiclient.mod.ui.velo.util;

import com.fabiclient.mod.FabiClientMod;

/** FabiClient shim over its own RewindManager where Velo's ClipRecorder sits in the pause menu. */
public final class ClipRecorder {

    private ClipRecorder() {
    }

    /** Whether a rewind clip is being recorded (the pause menu adds a hint row for it). */
    public static boolean active() {
        try {
            return FabiClientMod.rewind() != null && FabiClientMod.rewind().isRecording();
        } catch (Throwable t) {
            return false;
        }
    }

    /** Seconds of clip material currently buffered. */
    public static double bufferedSeconds() {
        return 0;
    }

    /** Saves the last {@code seconds} of gameplay; FabiClient's rewind keeps ring buffers in memory only. */
    public static void save(String label, String icon, int seconds, java.util.function.Consumer<String> onSaved) {
        onSaved.accept(null);
    }
}
'''

STUBS["ui/velo/widget/MenuAvatar.java"] = '''package com.fabiclient.mod.ui.velo.widget;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerSkin;

/**
 * Your player as a bare render state, for 3D previews where there's no world yet.
 * FabiClient build: uses the local player's own skin (no Locker / try-on backend).
 * Ported from Velo Client (MIT) - see THIRD_PARTY_NOTICES.md.
 */
public final class MenuAvatar extends AbstractWidget {

    /** The render state id of the menu avatar (never a real entity id). */
    public static final int ID = -1_337_042;

    /** The avatar's height in blocks (a standing player). */
    public static final float HEIGHT = 1.8f;

    public MenuAvatar(int x, int y, int width, int height) {
        super(x, y, width, height, net.minecraft.network.chat.Component.empty());
    }

    public MenuAvatar noStage() {
        return this;
    }

    /** {@code yaw} fixed offset, {@code speed} degrees per second. */
    public MenuAvatar spin(float yaw, float speed) {
        return this;
    }

    public MenuAvatar hurtPulse() {
        return this;
    }

    @Override
    protected void renderWidget(GuiGraphics context, int mouseX, int mouseY, float delta) {
        // Placeholder: the module preview backdrop stays visible behind this box.
    }

    @Override
    protected void updateWidgetNarration(net.minecraft.client.gui.narration.NarrationElementOutput output) {
    }

    public static boolean is(int stateId) {
        return stateId == ID;
    }

    private static float ageTicks() {
        return (System.currentTimeMillis() % 3_600_000L) / 50f;
    }

    public static AvatarRenderState build() {
        var state = new AvatarRenderState();
        state.id = ID;
        state.skin = skin();
        state.showCape = true;
        state.eyeHeight = 1.62f;
        state.boundingBoxWidth = 0.6f;
        state.boundingBoxHeight = 1.8f;
        state.ageInTicks = ageTicks();
        state.lightCoords = 0xF000F0;
        return state;
    }

    public static void drawPreviewDoll(GuiGraphics context, int x, int y, int w, int h, boolean hurt) {
        // Placeholder doll: FabiClient cosmetics render in-game; the drawer preview stays a calm box.
    }

    private static PlayerSkin skin() {
        try {
            var mc = Minecraft.getInstance();
            var profile = mc.getGameProfile();
            if (profile != null) {
                return mc.getSkinManager().createLookup(profile, true).get();
            }
        } catch (Throwable ignored) {
        }
        Identifier tex = Identifier.withDefaultNamespace("textures/entity/player/wide/default.png");
        ClientAsset.Texture asset = new ClientAsset.ResourceTexture(tex, tex);
        return PlayerSkin.insecure(asset, asset, asset, net.minecraft.world.entity.player.PlayerModelType.WIDE);
    }
}
'''

STUBS["ui/velo/util/ClientCompat.java"] = '''package com.fabiclient.mod.ui.velo.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.world.level.storage.LevelResource;

/**
 * The handful of client accessors the ported menu code needs. FabiClient builds for
 * 1.21.11 only, so there is no version branching here.
 * Ported from Velo Client (MIT) - see THIRD_PARTY_NOTICES.md.
 */
public final class ClientCompat {

    private ClientCompat() {
    }

    public static Screen currentScreen() {
        return Minecraft.getInstance().screen;
    }

    public static Screen screen() {
        return Minecraft.getInstance().screen;
    }

    /** A resource reload is running (the loading overlay is up). */
    public static boolean reloadingResources() {
        return Minecraft.getInstance().getOverlay() != null;
    }

    /** The integer GUI scale (screen pixels per GUI unit). */
    public static int guiScale() {
        return Math.round(Minecraft.getInstance().getWindow().getGuiScale());
    }

    /** The window's framebuffer size in real pixels (what the GUI scale divides). */
    public static int framebufferWidth() {
        return Minecraft.getInstance().getWindow().getWidth();
    }

    public static int framebufferHeight() {
        return Minecraft.getInstance().getWindow().getHeight();
    }

    public static boolean isSingleplayer() {
        return Minecraft.getInstance().isSingleplayer();
    }

    /** The open singleplayer world's save name, or null when not in singleplayer. */
    public static String singleplayerWorldName() {
        try {
            var server = Minecraft.getInstance().getSingleplayerServer();
            return server == null ? null : server.getWorldData().getLevelName();
        } catch (RuntimeException e) {
            return null;
        }
    }

    /** The open singleplayer world's save folder, or null. */
    public static String singleplayerFolderName() {
        try {
            var server = Minecraft.getInstance().getSingleplayerServer();
            var root = server == null ? null : server.getWorldPath(LevelResource.ROOT);
            if (root == null) {
                return null;
            }
            var folder = root.toAbsolutePath().normalize().getFileName();
            return folder == null ? null : folder.toString();
        } catch (RuntimeException e) {
            return null;
        }
    }

    /** Address as typed in the server list ("play.example.net"), or null when not on a remote server. */
    public static String currentServerAddress() {
        ServerData entry = Minecraft.getInstance().getCurrentServer();
        return entry == null ? null : entry.ip;
    }

    public static String currentServerName() {
        ServerData entry = Minecraft.getInstance().getCurrentServer();
        return entry == null ? null : entry.name;
    }

    public static boolean isRealm() {
        ServerData entry = Minecraft.getInstance().getCurrentServer();
        return entry != null && entry.isRealm();
    }

    /** The Minecraft version the game runs. */
    public static String minecraftVersion() {
        return net.fabricmc.loader.api.FabricLoader.getInstance().getModContainer("minecraft")
                .map(c -> c.getMetadata().getVersion().getFriendlyString()).orElse("");
    }

    /** Leaves the current world/server and connects to {@code address}. */
    public static void joinServer(String address, String label) {
        Minecraft client = Minecraft.getInstance();
        if (client.level != null) {
            client.disconnectFromWorld(net.minecraft.network.chat.Component.literal("Joining a friend"));
        }
        var info = new ServerData(label, address, ServerData.Type.OTHER);
        net.minecraft.client.gui.screens.ConnectScreen.startConnecting(
                new net.minecraft.client.gui.screens.TitleScreen(), client,
                ServerAddress.parseString(address), info, false, null);
    }

    /** "minecraft:overworld" etc, or null outside a world. */
    public static String dimensionId() {
        Minecraft client = Minecraft.getInstance();
        return client.level == null ? null : String.valueOf(client.level.dimension().identifier());
    }

    /**
     * Where a world position sits relative to the live render camera: {@code {viewX, viewY, viewZ, tanHalfFov}}.
     * {@link #project} turns it into screen coordinates.
     */
    public static float[] cameraView(double x, double y, double z) {
        Minecraft client = Minecraft.getInstance();
        var camera = client.gameRenderer.getMainCamera();
        var position = camera.position();
        org.joml.Quaternionf rotation = new org.joml.Quaternionf(camera.rotation());
        float fov = client.options.fov().get().floatValue();
        org.joml.Vector3f view = new org.joml.Vector3f(
                (float) (x - position.x), (float) (y - position.y), (float) (z - position.z));
        rotation.conjugate().transform(view);
        float tanHalf = (float) Math.tan(Math.toRadians(Math.max(1f, fov)) / 2.0);
        return new float[] {view.x, view.y, view.z, tanHalf};
    }

    /** Screen position of a {@link #cameraView} result, or null when it's behind the camera. */
    public static float[] project(float[] view, int screenWidth, int screenHeight) {
        if (view[2] >= -0.05f) {
            return null;
        }
        float aspect = screenWidth / (float) Math.max(1, screenHeight);
        float ndcX = view[0] / (-view[2] * view[3] * aspect);
        float ndcY = view[1] / (-view[2] * view[3]);
        return new float[] {(ndcX + 1f) / 2f * screenWidth, (1f - ndcY) / 2f * screenHeight};
    }
}
'''

STUBS["mixin/RenderPipelinesAccessor.java"] = '''package com.fabiclient.mod.mixin;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.renderer.RenderPipelines;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Exposes RenderPipelines' private GUI_TEXTURED_SNIPPET (public in Yarn). */
@Mixin(RenderPipelines.class)
public interface RenderPipelinesAccessor {

    @Accessor("GUI_TEXTURED_SNIPPET")
    static RenderPipeline.Snippet guiTexturedSnippet() {
        throw new AssertionError();
    }
}
'''

STUBS["ui/velo/media/MediaTextures.java"] = '''package com.fabiclient.mod.ui.velo.media;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

import java.util.concurrent.atomic.AtomicInteger;

/** FabiClient shim for Velo's MediaTextures: registers an in-memory texture and returns its id. */
public final class MediaTextures {

    private static final AtomicInteger SEQ = new AtomicInteger();

    public record Handle(Identifier id) {
        public Identifier id() {
            return id;
        }
    }

    private MediaTextures() {
    }

    public static Handle register(NativeImage image, String label) {
        int n = SEQ.incrementAndGet();
        Identifier id = Identifier.fromNamespaceAndPath("fabiclient", "media/" + label.replaceAll("[^a-z0-9]", "_") + "_" + n);
        Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(() -> "fabiclient-" + label, image));
        return new Handle(id);
    }
}
'''

STUBS["ui/velo/util/UiPrefs.java"] = '''package com.fabiclient.mod.ui.velo.util;

import com.fabiclient.mod.FabiClientMod;

import java.util.prefs.Preferences;

/** FabiClient shim for Velo's UiPrefs (interface sounds + title music switches). */
public final class UiPrefs {

    private static final Preferences PREFS = Preferences.userNodeForPackage(UiPrefs.class);

    private UiPrefs() {
    }

    public static boolean sounds() {
        return FabiClientMod.isSoundsEnabled();
    }

    public static void setSounds(boolean on) {
        PREFS.putBoolean("sounds", on);
    }

    public static boolean titleMusic() {
        return PREFS.getBoolean("titleMusic", false);
    }

    public static void setTitleMusic(boolean on) {
        PREFS.putBoolean("titleMusic", on);
    }
}
'''

STUBS["ui/velo/util/VeloKeybinds.java"] = '''package com.fabiclient.mod.ui.velo.util;

import com.fabiclient.mod.FabiClientMod;

/** FabiClient shim for Velo's VeloKeybinds (menu key state used by the drawer). */
public final class VeloKeybinds {

    private static boolean waiting;
    private static boolean toggled;

    private VeloKeybinds() {
    }

    /** The GLFW key code that opens the FabiClient menu (Velo uses R-Shift). */
    public static int menuKeyCode() {
        try {
            return FabiClientMod.config().menuKey();
        } catch (Throwable t) {
            return org.lwjgl.glfw.GLFW.GLFW_KEY_RIGHT_SHIFT;
        }
    }

    /** True while the menu key is still physically held (avoids an open/close flapping loop). */
    public static boolean waitingForRelease() {
        return waiting;
    }

    public static void markToggled() {
        toggled = true;
        waiting = true;
    }

    /** Called by the mod tick when the menu key is no longer held. */
    public static void clearRelease() {
        waiting = false;
    }

    public static boolean consumeToggled() {
        boolean t = toggled;
        toggled = false;
        return t;
    }

    /** Handle shape SettingsTabScreen reads for the menu key row. */
    public static final MenuKeyHandle OPEN_MOD_MENU = new MenuKeyHandle();

    public static final class MenuKeyHandle {
        public net.minecraft.network.chat.Component getBoundKeyLocalizedText() {
            int key = menuKeyCode();
            String name = org.lwjgl.glfw.GLFW.glfwGetKeyName(key, 0);
            return net.minecraft.network.chat.Component.literal(name != null && !name.isEmpty() ? name.toUpperCase() : "Key" + key);
        }
    }
}
'''

STUBS["ui/velo/util/VeloUserRegistry.java"] = '''package com.fabiclient.mod.ui.velo.util;

import java.util.Set;

/** FabiClient shim for Velo's VeloUserRegistry (online Velo players; no backend). */
public final class VeloUserRegistry {

    private VeloUserRegistry() {
    }

    public static Set<String> onlineUsernames() {
        return Set.of();
    }
}
'''


STUBS["ui/velo/util/WingsManager.java"] = '''package com.fabiclient.mod.ui.velo.util;

import java.util.Optional;

/** FabiClient shim for Velo's WingsManager (cosmetic wings; FabiClient uses its own cosmetics). */
public final class WingsManager {

    private WingsManager() {
    }

    /** The featured store collection shape the title screen reads. */
    public static final class WingsCollection {
        public String name() {
            return "Wings, cloaks and auras";
        }
    }

    /** The featured store collection name; FabiClient has no store. */
    public static Optional<WingsCollection> featured() {
        return Optional.empty();
    }
}
'''

STUBS["ui/velo/util/VoiceRing.java"] = '''package com.fabiclient.mod.ui.velo.util;

import net.minecraft.client.gui.GuiGraphics;

/** FabiClient shim for Velo's VoiceRing (voice-chat ring avatar; no voice backend). */
public final class VoiceRing {

    private VoiceRing() {
    }

    public static void draw(GuiGraphics context, String uuid, float x, float y, float size) {
    }
}
'''

STUBS["ui/velo/util/ModuleProfiler.java"] = '''package com.fabiclient.mod.ui.velo.util;

/** FabiClient no-op shim for Velo's render profiler switch. */
public final class ModuleProfiler {

    private ModuleProfiler() {
    }

    public static boolean enabled = false;
}
'''

STUBS["ui/velo/hud/HudAutoLayout.java"] = '''package com.fabiclient.mod.ui.velo.hud;

/**
 * FabiClient build of Velo's HudAutoLayout: auto-stacking layout for HUD elements.
 * FabiClient HUD modules position themselves, so this is a no-op shim that keeps the
 * drawer's calls compiling.
 * Ported from Velo Client (MIT) - see THIRD_PARTY_NOTICES.md.
 */
public final class HudAutoLayout {

    private HudAutoLayout() {
    }

    public static void update(int screenWidth, int screenHeight) {
    }
}
'''

STUBS["ui/velo/client/Preview.java"] = '''package com.fabiclient.mod.ui.velo.client;

/** FabiClient shim for Velo's dev-build Preview flag. */
public final class Preview {

    private Preview() {
    }

    public static final boolean ON = false;
}
'''

STUBS["ui/velo/util/ChordKeybinds.java"] = '''package com.fabiclient.mod.ui.velo.util;

import java.util.List;

/** FabiClient shim for Velo's chord keybind recorder (display side only). */
public final class ChordKeybinds {

    private ChordKeybinds() {
    }

    public static String displayText(List<Integer> keys) {
        if (keys == null || keys.isEmpty()) {
            return "Unbound";
        }
        StringBuilder sb = new StringBuilder();
        for (int k : keys) {
            if (sb.length() > 0) {
                sb.append('+');
            }
            sb.append(org.lwjgl.glfw.GLFW.glfwGetKeyName(k, 0) != null
                    ? org.lwjgl.glfw.GLFW.glfwGetKeyName(k, 0).toUpperCase()
                    : "Key" + k);
        }
        return sb.toString();
    }
}
'''

STUBS["ui/velo/hud/HudSample.java"] = '''package com.fabiclient.mod.ui.velo.hud;

/** FabiClient no-op shim for Velo's HUD sampling (preview-time example content). */
public final class HudSample {

    private HudSample() {
    }

    public static void begin() {
    }

    public static void beginOffScreen() {
    }

    public static void endOffScreen() {
    }

    public static void end() {
    }
}
'''

STUBS["ui/velo/hud/HudManager.java"] = '''package com.fabiclient.mod.ui.velo.hud;

import net.minecraft.client.gui.GuiGraphics;

/** FabiClient shim for Velo's HUD manager (drawer preview path only). */
public final class HudManager {

    private HudManager() {
    }

    /** Renders one HUD element at its configured position. FabiClient HUD modules are drawn by their own system. */
    public static void renderScaled(GuiGraphics context, HudModule hud, int screenWidth, int screenHeight, float tickDelta) {
        try {
            HudPosition pos = hud.position();
            int scaledWidth = Math.round(hud.width() * pos.scale());
            int scaledHeight = Math.round(hud.height() * pos.scale());
            int x = pos.resolveX(screenWidth, scaledWidth);
            int y = pos.resolveY(screenHeight, scaledHeight);
            hud.render(context, x, y, tickDelta);
        } catch (RuntimeException ignored) {
        }
    }
}
'''

STUBS["ui/velo/hud/HudLook.java"] = '''package com.fabiclient.mod.ui.velo.hud;

import net.minecraft.network.chat.Component;

/** FabiClient shim for Velo's HudLook (only the dropdown preview path is used). */
public final class HudLook {

    private HudLook() {
    }

    public static Component preview(String font, String fallback) {
        return Component.literal(fallback == null ? font : fallback);
    }
}
'''

STUBS["ui/velo/util/VeloProfileStore.java"] = '''package com.fabiclient.mod.ui.velo.util;

/** FabiClient shim for Velo's profile store (single implicit profile). */
public final class VeloProfileStore {

    private VeloProfileStore() {
    }

    public static void saveActive() {
        com.fabiclient.mod.FabiClientMod.saveConfig();
    }

    public static void applyToLive(String profile) {
    }
}
'''

STUBS["ui/velo/util/VeloProfileManager.java"] = '''package com.fabiclient.mod.ui.velo.util;

import java.util.List;
import java.util.Optional;

/** FabiClient shim for Velo's profile manager (single implicit profile). */
public final class VeloProfileManager {

    private VeloProfileManager() {
    }

    public static String activeName() {
        return "default";
    }

    public static List<String> listProfileNames() {
        return List.of("default");
    }

    public static Optional<String> loadByName(String name) {
        return "default".equals(name) ? Optional.of("default") : Optional.empty();
    }

    public static void setActiveName(String name) {
    }
}
'''

STUBS["ui/velo/util/FriendStatus.java"] = '''package com.fabiclient.mod.ui.velo.util;

import com.fabiclient.mod.ui.velo.util.SocialClient.Friend;

/** FabiClient shim for Velo's FriendStatus (friend rows in the pause menu people card). */
public final class FriendStatus {

    private FriendStatus() {
    }

    public static String describe(Friend friend) {
        if (friend.world != null && !friend.world.isEmpty()) {
            return friend.world;
        }
        return friend.online ? "Online" : "Offline";
    }

    public static int dotColor(Friend friend) {
        return friend.online ? 0xFF4CD07D : 0xFF9A9AA6;
    }
}
'''


STUBS["ui/velo/util/NotificationOverlay.java"] = '''package com.fabiclient.mod.ui.velo.util;

/** FabiClient shim for Velo's social NotificationOverlay (no social backend). */
public final class NotificationOverlay {

    private NotificationOverlay() {
    }

    public static boolean hasNotifications() {
        return false;
    }

    public static void push(String title, String body) {
    }

    /** Toast shape the title screen's logo easter egg constructs. */
    public static final class Toast {
        public Toast(Object icon, Object accent, String title, String body, long durationMillis,
                     Object action, Object onExpire, Object tag) {
        }
    }

    public static void show(Toast toast) {
    }
}
'''


STUBS["ui/velo/util/EmoteCatalog.java"] = '''package com.fabiclient.mod.ui.velo.util;

import java.util.List;

/** FabiClient shim for Velo's EmoteCatalog store listing (no store backend). */
public final class EmoteCatalog {

    /** Store emote shape read by the ported title screen store card. */
    public record EmoteInfo(String id, int accent, String name) {
    }

    private EmoteCatalog() {
    }

    public static List<EmoteInfo> forSale() {
        return List.of();
    }
}
'''


STUBS["ui/velo/widget/EmoteFigure.java"] = '''package com.fabiclient.mod.ui.velo.widget;

import net.minecraft.client.gui.GuiGraphics;

/** FabiClient shim for Velo's EmoteFigure (store-card dancing figure). */
public final class EmoteFigure {

    private EmoteFigure() {
    }

    public static void draw(GuiGraphics context, Object figureId, String emoteId, float x, float y, float scale, int accent) {
        // Velo Online store visual - not rendered in FabiClient.
    }
}
'''


STUBS["ui/velo/util/RemoteAssets.java"] = '''package com.fabiclient.mod.ui.velo.util;

import net.minecraft.resources.Identifier;

/** FabiClient shim for Velo's RemoteAssets (cosmetic texture downloads). */
public final class RemoteAssets {

    private RemoteAssets() {
    }

    /**
     * Returns the texture id when the texture is available (FabiClient ships the title
     * art as static resources; vanilla's texture manager loads them lazily on blit),
     * or null until present.
     */
    public static Identifier texture(Identifier id, boolean blocking) {
        try {
            if (net.minecraft.client.Minecraft.getInstance().getResourceManager()
                    .getResource(id).isPresent()) {
                return id;
            }
        } catch (Exception ignored) {
        }
        return null;
    }
}
'''


STUBS["ui/velo/util/AccountSwitcher.java"] = '''package com.fabiclient.mod.ui.velo.util;

/** FabiClient shim for Velo's devbuild AccountSwitcher (single account). */
public final class AccountSwitcher {

    private AccountSwitcher() {
    }

    /** Velo toggles its account menu; FabiClient has one account, so nothing to open. */
    public static boolean toggle() {
        return false;
    }
}
'''


STUBS["ui/velo/util/GifDecoder.java"] = '''package com.fabiclient.mod.ui.velo.util;

import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.function.BiConsumer;

/** FabiClient shim for Velo's GifDecoder (animated title backgrounds are a Velo+ feature). */
public final class GifDecoder {

    private GifDecoder() {
    }

    /** Decodes GIF frames; FabiClient keeps the background static, so nothing is decoded. */
    public static void decodeCanvases(InputStream in, BiConsumer<BufferedImage, Integer> frameConsumer) {
    }
}
'''


STUBS["ui/velo/util/GuideTrigger.java"] = '''package com.fabiclient.mod.ui.velo.util;

/** FabiClient shim for Velo's setup-guide trigger (no guide in FabiClient). */
public final class GuideTrigger {

    private GuideTrigger() {
    }

    public static void open() {
    }
}
'''


STUBS["ui/velo/WorldHostScreen.java"] = '''package com.fabiclient.mod.ui.velo;

import com.fabiclient.mod.ui.velo.widget.VeloDraw;
import com.fabiclient.mod.ui.velo.widget.VeloStyle;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** FabiClient replacement for Velo's WorldHostScreen / Discover (no world hosting backend). */
public final class WorldHostScreen extends Screen {

    private final Screen parent;

    public WorldHostScreen(Screen parent) {
        super(Component.literal("Discover"));
        this.parent = parent;
    }

    public static Screen discover(Screen parent) {
        return new WorldHostScreen(parent);
    }

    @Override
    public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        int w = 320;
        int x = (this.width - w) / 2;
        int y = this.height / 2 - 40;
        VeloDraw.fillRounded(context, x, y, w, 80, VeloStyle.RADIUS_WINDOW, VeloStyle.window());
        VeloDraw.strokeRounded(context, x, y, w, 80, VeloStyle.RADIUS_WINDOW, 1, VeloStyle.border());
        context.drawCenteredString(this.font, "Discover", x + w / 2, y + 14, VeloStyle.text());
        context.drawCenteredString(this.font, "El descubrimiento de servidores y world hosting", x + w / 2, y + 36, VeloStyle.textMuted());
        context.drawCenteredString(this.font, "llegan en una futura version de FabiClient.", x + w / 2, y + 48, VeloStyle.textMuted());
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
'''


STUBS["ui/velo/ProfileScreen.java"] = '''package com.fabiclient.mod.ui.velo;

import com.fabiclient.mod.ui.velo.widget.VeloDraw;
import com.fabiclient.mod.ui.velo.widget.VeloStyle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** FabiClient replacement for Velo's ProfileScreen (profiles live in Fabi's config). */
public final class ProfileScreen extends Screen {

    private final Screen parent;

    public ProfileScreen(Screen parent) {
        super(Component.literal("Profile"));
        this.parent = parent;
    }

    @Override
    public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        int w = 320;
        int x = (this.width - w) / 2;
        int y = this.height / 2 - 40;
        VeloDraw.fillRounded(context, x, y, w, 80, VeloStyle.RADIUS_WINDOW, VeloStyle.window());
        VeloDraw.strokeRounded(context, x, y, w, 80, VeloStyle.RADIUS_WINDOW, 1, VeloStyle.border());
        context.drawCenteredString(this.font, "Profile", x + w / 2, y + 14, VeloStyle.text());
        var profile = Minecraft.getInstance().getGameProfile();
        String name = profile != null && profile.name() != null ? profile.name() : "Player";
        context.drawCenteredString(this.font, name, x + w / 2, y + 38, VeloStyle.textMuted());
        context.drawCenteredString(this.font, "Los perfiles de configuracion usan FabiConfig.", x + w / 2, y + 50, VeloStyle.textMuted());
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
'''


STUBS["ui/velo/util/NameStyles.java"] = '''package com.fabiclient.mod.ui.velo.util;

/** FabiClient shim for Velo's NameStyles (custom name fonts; FabiClient has none). */
public final class NameStyles {

    private NameStyles() {
    }

    /** The font id (namespace:path) a name marker maps to, or null. */
    public static String markerFont(String path) {
        return null;
    }

    public static boolean isNameTagMarker(String path) {
        return false;
    }
}
'''


STUBS["ui/velo/util/StoreClient.java"] = '''package com.fabiclient.mod.ui.velo.util;

/** FabiClient shim for Velo's StoreClient (Velo Online store; no backend). */
public final class StoreClient {

    private StoreClient() {
    }

    /** Velo+ membership check: FabiClient has no membership, all look features stay enabled. */
    public static boolean plus() {
        return false;
    }
}
'''


STUBS["ui/velo/util/MenuKeySync.java"] = '''package com.fabiclient.mod.ui.velo.util;

/** FabiClient shim for Velo's MenuKeySync (launcher-side menu key display). */
public final class MenuKeySync {

    private MenuKeySync() {
    }

    public static void set(String keyName) {
    }
}
'''


STUBS["ui/velo/FileManagerOpener.java"] = '''package com.fabiclient.mod.ui.velo;

import java.io.File;
import java.util.function.Consumer;

/** FabiClient shim for Velo's FileManagerOpener (opens a folder in the OS file manager). */
public final class FileManagerOpener {

    private FileManagerOpener() {
    }

    public static void open(File folder, Consumer<String> status) {
        try {
            String os = System.getProperty("os.name", "").toLowerCase(java.util.Locale.ROOT);
            String[] command = os.contains("win") ? new String[] {"explorer", folder.getAbsolutePath()}
                    : os.contains("mac") ? new String[] {"open", folder.getAbsolutePath()}
                    : new String[] {"xdg-open", folder.getAbsolutePath()};
            new ProcessBuilder(command).start();
            status.accept("Carpeta abierta");
        } catch (Exception e) {
            status.accept("No se pudo abrir la carpeta");
        }
    }
}
'''


STUBS["ui/velo/compat/FabiModulesBridge.java"] = '''package com.fabiclient.mod.ui.velo.compat;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.modules.FabiModule;
import com.fabiclient.mod.modules.ModuleGroup;
import com.fabiclient.mod.modules.ModuleOption;
import com.fabiclient.mod.modules.veloapi.ConfigField;
import com.fabiclient.mod.modules.veloapi.Configurable;
import com.fabiclient.mod.modules.veloapi.Module;
import com.fabiclient.mod.modules.veloapi.ModuleCategory;
import com.fabiclient.mod.modules.veloapi.ModuleRegistry;
import com.fabiclient.mod.modules.veloapi.SafetyTag;

import java.util.ArrayList;
import java.util.List;

/**
 * Bridges FabiClient's own module system ({@link FabiModule}) onto the ported Velo
 * module API ({@link Module}) so the ported Velo drawer, module pages and quick
 * toggles list FabiClient's real modules.
 *
 * <p>Ported from Velo Client (MIT) - see THIRD_PARTY_NOTICES.md.
 */
public final class FabiModulesBridge {

    private FabiModulesBridge() {
    }

    /** Registers every FabiClient module into the ported Velo registry (call once at client init). */
    public static void init() {
        for (FabiModule mod : FabiClientMod.modules().all()) {
            ModuleRegistry.register(new Adapter(mod));
        }
    }

    private static ModuleCategory categoryOf(ModuleGroup group) {
        return switch (group) {
            case VISUALS -> ModuleCategory.RENDERING;
            case HUD -> ModuleCategory.HUD;
            case COMBAT -> ModuleCategory.PVP;
            case PLAYER -> ModuleCategory.QOL;
            case WORLD -> ModuleCategory.SERVER_TOOLS;
            case UTILITY -> ModuleCategory.QOL;
        };
    }

    private static SafetyTag safetyOf(FabiModule mod) {
        return mod.group() == ModuleGroup.COMBAT ? SafetyTag.CHECK_SERVER_RULES : SafetyTag.ALWAYS_SAFE;
    }

    /** Wraps one FabiModule as a Velo Module + Configurable. */
    public static final class Adapter implements Module, Configurable {

        private final FabiModule mod;

        Adapter(FabiModule mod) {
            this.mod = mod;
        }

        public FabiModule fabi() {
            return mod;
        }

        @Override
        public String id() {
            return mod.id();
        }

        @Override
        public String displayName() {
            return mod.displayName(FabiClientMod.lang());
        }

        @Override
        public String description() {
            return mod.description(FabiClientMod.lang());
        }

        @Override
        public ModuleCategory category() {
            return categoryOf(mod.group());
        }

        @Override
        public SafetyTag safetyTag() {
            return safetyOf(mod);
        }

        @Override
        public boolean defaultEnabled() {
            return mod.isHudElement();
        }

        @Override
        public boolean isEnabled() {
            return mod.isEnabled();
        }

        @Override
        public void setEnabled(boolean enabled) {
            mod.setEnabled(enabled);
            FabiClientMod.saveConfig();
        }

        @Override
        public List<ConfigField> configFields() {
            List<ConfigField> out = new ArrayList<>();
            for (ModuleOption opt : mod.options()) {
                out.add(fieldOf(opt));
            }
            return out;
        }

        private String labelOf(ModuleOption opt) {
            return FabiClientMod.lang().trOr(opt.labelKey(), opt.fallbackLabel());
        }

        private ConfigField fieldOf(ModuleOption opt) {
            if (opt instanceof ModuleOption.Toggle t) {
                return new ConfigField.ToggleField(labelOf(t), () -> mod.boolOpt(t.key(), t.defaultValue()),
                        v -> mod.state().setOpt(t.key(), v));
            }
            if (opt instanceof ModuleOption.Range r) {
                return new ConfigField.SliderField(labelOf(r), r.min(), r.max(), () -> mod.numOpt(r.key(), r.defaultValue()),
                        v -> mod.state().setOpt(r.key(), v), v -> r.suffix().isEmpty() ? String.valueOf(Math.round(v)) : Math.round(v) + r.suffix());
            }
            if (opt instanceof ModuleOption.Choice c) {
                return new ConfigField.ChoiceField(labelOf(c), c.choices(), () -> mod.strOpt(c.key(), c.defaultValue()),
                        v -> mod.state().setOpt(c.key(), v));
            }
            if (opt instanceof ModuleOption.Color col) {
                return new ConfigField.ColorField(labelOf(col), () -> mod.intOpt(col.key(), col.defaultValue()),
                        v -> mod.state().setOpt(col.key(), v), false);
            }
            if (opt instanceof ModuleOption.Keybind k) {
                int code = mod.intOpt(k.key(), k.defaultKey());
                String name = org.lwjgl.glfw.GLFW.glfwGetKeyName(code, 0);
                return new ConfigField.KeybindField(labelOf(k),
                        () -> name != null && !name.isEmpty() ? name.toUpperCase() : "Key" + code,
                        () -> mod.intOpt(k.key(), k.defaultKey()),
                        code2 -> mod.state().setOpt(k.key(), code2));
            }
            throw new IllegalStateException("Unknown option " + opt);
        }
    }
}
'''

STUBS["ui/velo/window/ModuleScenes.java"] = '''package com.fabiclient.mod.ui.velo.window;

import com.fabiclient.mod.modules.veloapi.Module;
import net.minecraft.client.gui.GuiGraphics;

/**
 * FabiClient build of Velo's ModuleScenes: the per-module live scene previews inside the
 * settings window. Velo draws bespoke animated scenes for its own modules; FabiClient's
 * module set differs, so scenes are opt-in and empty for now - the settings window keeps
 * Velo's exact layout and falls back to the world/none preview kinds.
 * Ported from Velo Client (MIT) - see THIRD_PARTY_NOTICES.md.
 */
public final class ModuleScenes {

    private ModuleScenes() {
    }

    /** Whether this module has a bespoke scene preview. */
    public static boolean has(Module module) {
        return false;
    }

    /** Whether the scene wants the 3D player figure drawn over it. */
    public static boolean wantsFigure(Module module) {
        return false;
    }

    /** Extra red pulse while the player is hurt, for health-style previews. */
    public static boolean hurtPulse(Module module) {
        return false;
    }

    public static void drawUnder(GuiGraphics context, Module module, int x, int y, int w, int h) {
    }

    public static void drawOver(GuiGraphics context, Module module, int x, int y, int w, int h) {
    }

    public static void push(GuiGraphics context) {
        context.pose().pushMatrix();
    }

    public static void pop(GuiGraphics context) {
        context.pose().popMatrix();
    }

    public static void move(GuiGraphics context, float x, float y) {
        context.pose().translate(x, y);
    }

    public static void scale(GuiGraphics context, float x, float y) {
        context.pose().scale(x, y);
    }
}
'''


STUBS["ui/velo/widget/EntityPreviewWidget.java"] = '''package com.fabiclient.mod.ui.velo.widget;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;

/**
 * FabiClient build of Velo's EntityPreviewWidget: the draggable 3D player figure used by
 * cosmetic module previews. FabiClient renders its own cosmetics system, so this build keeps
 * the widget API (constructor, noStage, spin, hurtPulse) but draws the calm Velo placeholder
 * instead of a live entity.
 * Ported from Velo Client (MIT) - see THIRD_PARTY_NOTICES.md.
 */
public final class EntityPreviewWidget extends AbstractWidget {

    public EntityPreviewWidget(int x, int y, int width, int height) {
        super(x, y, width, height, net.minecraft.network.chat.Component.empty());
    }

    public EntityPreviewWidget noStage() {
        return this;
    }

    /** {@code yaw} fixed offset, {@code speed} degrees per second. */
    public EntityPreviewWidget spin(float yaw, float speed) {
        return this;
    }

    public EntityPreviewWidget hurtPulse() {
        return this;
    }

    @Override
    protected void renderWidget(GuiGraphics context, int mouseX, int mouseY, float delta) {
        // Placeholder: the module preview backdrop stays visible behind this box.
    }

    @Override
    protected void updateWidgetNarration(net.minecraft.client.gui.narration.NarrationElementOutput output) {
    }

    public static void drawPreviewDoll(GuiGraphics context, int x, int y, int w, int h, boolean hurt) {
        // Placeholder doll: FabiClient cosmetics render in-game; the drawer preview stays a calm box.
    }
}
'''


def fabi_entries(content):
    """Replace Velo's rail entries with FabiClient's own pages."""
    marker = "public static List<Entry> entries() {"
    start = content.find(marker)
    if start < 0:
        return content
    depth = 0
    i = content.find("{", start)
    j = i
    while j < len(content):
        c = content[j]
        if c == "{":
            depth += 1
        elif c == "}":
            depth -= 1
            if depth == 0:
                break
        j += 1
    body = ("\tpublic static List<Entry> entries() {\n"
            "\t\tList<Entry> out = new ArrayList<>();\n"
            "\t\tout.add(new Entry(\"modules\", \"grid\", \"Modules\", false, p -> new com.fabiclient.mod.ui.velo.drawer.VeloDrawerScreen().full()));\n"
            "\t\tout.add(new Entry(\"hud\", \"hud\", \"Editor HUD\", false, p -> new com.fabiclient.mod.ui.HudEditorScreen(p)));\n"
            "\t\tout.add(new Entry(\"waypoints\", \"map\", \"Waypoints\", false, p -> new com.fabiclient.mod.waypoints.QuickWaypointScreen()));\n"
            "\t\tout.add(new Entry(\"accounts\", \"d_users\", \"Cuentas\", true, p -> new com.fabiclient.mod.ui.velo.AccountSwitcherScreen(p)));\n"
            "\t\tout.add(new Entry(\"settings\", \"settings\", \"Settings\", true, p -> new com.fabiclient.mod.ui.velo.SettingsTabScreen(p)));\n"
            "\t\treturn out;\n"
            "\t}\n")
    return content[:start] + body + content[j + 1:]

def trim_guiframecache(content):
    import re as _re
    content = _re.sub(r'net[.]veloclient[.]velo[.]client[.]modules[.]performance[.]PerformanceBoostModule[.]turbo', 'false', content)
    return content

def trim_screenlook_plus(content):
    import re as _re
    marker = 'public static boolean plus() {'
    start = content.find(marker)
    if start < 0:
        return content
    depth = 0
    i = content.find('{', start)
    j = i
    while j < len(content):
        c = content[j]
        if c == '{':
            depth += 1
        elif c == '}':
            depth -= 1
            if depth == 0:
                break
        j += 1
    body = 'public static boolean plus() {\n\t\treturn true;\n\t}'
    return content[:start] + body + content[j + 1:]

def special_fabiscreens(content):
    start = content.find('public final class FabiScreens')
    head = content[:start]
    body = '''public final class FabiScreens {

        private static final java.util.prefs.Preferences PREFS =
                java.util.prefs.Preferences.userNodeForPackage(FabiScreens.class);

        private FabiScreens() {
        }

        /** The Velo-style title screen - off: Minecraft's own. */
        public static boolean title() {
                return com.fabiclient.mod.FabiClientMod.menuStyleEnabled() && PREFS.getBoolean("title", true);
        }

        public static void setTitle(boolean on) {
                PREFS.putBoolean("title", on);
        }

        /** The Velo-style pause menu - off: Minecraft's own. */
        public static boolean pause() {
                return com.fabiclient.mod.FabiClientMod.menuStyleEnabled() && PREFS.getBoolean("pause", true);
        }

        public static void setPause(boolean on) {
                PREFS.putBoolean("pause", on);
        }

        public static boolean advancements() {
                return PREFS.getBoolean("advancements", true);
        }

        public static void setAdvancements(boolean on) {
                PREFS.putBoolean("advancements", on);
        }

        public static boolean controls() {
                return PREFS.getBoolean("controls", true);
        }

        public static void setControls(boolean on) {
                PREFS.putBoolean("controls", on);
        }

        public static boolean statistics() {
                return PREFS.getBoolean("statistics", true);
        }

        public static void setStatistics(boolean on) {
                PREFS.putBoolean("statistics", on);
        }

        public static boolean resourcePacks() {
                return PREFS.getBoolean("resourcePacks", true);
        }

        public static void setResourcePacks(boolean on) {
                PREFS.putBoolean("resourcePacks", on);
        }

        public static boolean servers() {
                return PREFS.getBoolean("servers", true);
        }

        public static void setServers(boolean on) {
                PREFS.putBoolean("servers", on);
        }

        public static boolean worlds() {
                return PREFS.getBoolean("worlds", true);
        }

        public static void setWorlds(boolean on) {
                PREFS.putBoolean("worlds", on);
        }

        public static boolean levels() {
                return PREFS.getBoolean("worlds", true);
        }

        public static void setLevels(boolean on) {
                PREFS.putBoolean("worlds", on);
        }

        public static boolean dialogs() {
                return PREFS.getBoolean("dialogs", true);
        }

        public static void setDialogs(boolean on) {
                PREFS.putBoolean("dialogs", on);
        }

        public static void setAll(boolean velo) {
                PREFS.putBoolean("advancements", velo);
                PREFS.putBoolean("controls", velo);
                PREFS.putBoolean("statistics", velo);
                PREFS.putBoolean("resourcePacks", velo);
                PREFS.putBoolean("title", velo);
                PREFS.putBoolean("pause", velo);
                PREFS.putBoolean("servers", velo);
                PREFS.putBoolean("worlds", velo);
                PREFS.putBoolean("dialogs", velo);
        }
}
'''
    return head + body

def trim_configmanager(content):
    return content.replace(
        "public static final SharedFileState SHARED_FILES = new SharedFileState(ConfigManager::isJson);",
        "/* fabiclient: no locker file sync */")

POST = {
    'ui/velo/FabiScreens.java': special_fabiscreens,
    'core/ConfigManager.java': trim_configmanager,
    'ui/velo/window/MenuShell.java': fabi_entries,
    'ui/velo/glass/GuiFrameCache.java': trim_guiframecache,
    'ui/velo/title/ScreenLook.java': trim_screenlook_plus,
}

FILES = []
def add(src, dest, base=VELO):
    FILES.append((os.path.join(base, src), os.path.join(FABI, dest)))

W = "ui/velo/widget/"
T = "ui/velo/title/"
N = "ui/velo/window/"
G = "ui/velo/glass/"
TH = "ui/velo/theme/"
U = "ui/velo/util/"
R = "ui/velo/"

for f in ["VeloDraw", "VeloShapeElement", "VeloAnim", "VeloStyle", "VeloUi", "VeloButton", "VeloToggle",
          "VeloSlider", "VeloLabel", "VeloIconButton", "VeloNavButton", "VeloNavIcons", "VeloScrollRegion",
          "VeloSectionHeader", "ModuleIcons", "ModuleTags", "DrawnCard", "VeloValueRow"]:
    add(f"gui/widget/{f}.java", W + f + ".java")
for f in ["TitleMenu", "PauseMenu", "MenuKit", "GlassMenuButton", "HotspotButton", "ScreenLook",
          "LookPicture", "LastServer", "MenuInfo", "QuickToggles", "TitleScreenTheme", "EssentialAnchors"]:
    add(f"gui/title/{f}.java", T + f + ".java")
for f in ["VeloWindow", "MenuShell", "MenuPage", "ModuleShortcut", "ModuleDashboard", "ModulePreview",
          "ModuleConfigScreen", "DenseGui"]:
    add(f"gui/window/{f}.java", N + f + ".java")
add("gui/glass/MenuTheme.java", G + "MenuTheme.java")
add("gui/glass/GlassPrefs.java", G + "GlassPrefs.java")
add("gui/glass/SharpFrame.java", G + "SharpFrame.java")
add("gui/glass/GuiFrameCache.java", G + "GuiFrameCache.java")
add("gui/drawer/VeloDrawerScreen.java", "ui/velo/drawer/VeloDrawerScreen.java")
add("gui/drawer/CrispIcons.java", "ui/velo/drawer/CrispIcons.java")
add("gui/drawer/DrawerPrefs.java", "ui/velo/drawer/DrawerPrefs.java")
add("gui/VeloScreens.java", R + "FabiScreens.java")
add("gui/VeloFonts.java", R + "VeloFonts.java")
# VeloBadge dropped: no Fabi use
add("gui/PlayerHeads.java", R + "PlayerHeads.java")
add("gui/RemoteTextureLoader.java", R + "RemoteTextureLoader.java")
add("gui/SettingsTabScreen.java", R + "SettingsTabScreen.java")
add("gui/VeloColorPickerScreen.java", R + "VeloColorPickerScreen.java")
add("gui/widget/VeloContextMenu.java", W + "VeloContextMenu.java")
add("util/Keys.java", U + "Keys.java")
add("util/IBeamCursor.java", U + "IBeamCursor.java")
add("util/TypingClaim.java", U + "TypingClaim.java")
add("gui/glass/ThemeScreen.java", G + "ThemeScreen.java")
add("gui/ThemeEditorScreen.java", R + "ThemeEditorScreen.java")
add("gui/VeloConfirmScreen.java", R + "VeloConfirmScreen.java")
add("ConfigManager.java", "core/ConfigManager.java", base="/home/z/my-project/velo-src/src/main/java/net/veloclient/velo/config")
add("hud/HudPosition.java", "ui/velo/hud/HudPosition.java")
add("util/MenuFps.java", U + "MenuFps.java")
add("util/FileStamps.java", U + "FileStamps.java")
add("hud/HudModule.java", U + "HudModule.java")
THEME_BASE = "/home/z/my-project/velo-src/src/client/java/net/veloclient/velo/client/theme"
add("Theme.java", TH + "Theme.java", base=THEME_BASE)
add("ThemeManager.java", TH + "ThemeManager.java", base=THEME_BASE)
add("ThemePresets.java", TH + "ThemePresets.java", base=THEME_BASE)
add("GlassPanel.java", TH + "GlassPanel.java", base=THEME_BASE)
add("CustomThemeStore.java", TH + "CustomThemeStore.java", base=THEME_BASE)
for f in ["Module", "ModuleCategory", "ConfigField", "Configurable", "SafetyTag", "ModuleRegistry", "AbstractModule", "ModuleLocks"]:
    add(f + ".java", "modules/veloapi/" + f + ".java", base=VELO_MAIN)

def main():
    for path, content in STUBS.items():
        dst = os.path.join(FABI, path)
        os.makedirs(os.path.dirname(dst), exist_ok=True)
        with open(dst, "w", encoding="utf-8") as fh:
            fh.write(ATTR + content)
        print("STUB", dst)
    for src, dst in FILES:
        if not os.path.exists(src):
            print("MISSING", src); continue
        os.makedirs(os.path.dirname(dst), exist_ok=True)
        with open(src, encoding="utf-8") as fh:
            content = fh.read()
        content = transform(content)
        for key, fn in POST.items():
            if dst.endswith(key):
                content = fn(content)
        with open(dst, "w", encoding="utf-8") as fh:
            fh.write(ATTR + content)
        print("OK", dst)

if __name__ == "__main__":
    main()
