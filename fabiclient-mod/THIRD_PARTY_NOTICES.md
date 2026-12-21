# Avisos de terceros / Third-Party Notices

## Velo Client

La capa de menus de FabiClient es un **port directo** del stack de menus de
**Velo Client**, adaptado de los mapeos Yarn 1.21.11 a los mapeos oficiales de
Mojang para Minecraft 1.21.11.

- Proyecto: Velo Client (`https://github.com/velo345/velo-client`)
- Licencia: MIT
- Copyright (c) 2026 Velo Client Contributors

### Archivos portados (paquete `com.fabiclient.mod.ui.velo.*` y `modules.veloapi`)

| Capa | Archivos |
|------|----------|
| Dibujo | `VeloDraw`, `VeloShapeElement`, `VeloAnim`, `VeloStyle`, `VeloUi` |
| Widgets | `VeloButton`, `VeloToggle`, `VeloSlider`, `VeloLabel`, `VeloIconButton`, `VeloNavButton`, `VeloNavIcons`, `VeloScrollRegion`, `VeloSectionHeader`, `VeloValueRow`, `VeloContextMenu`, `DrawnCard`, `ModuleIcons`, `ModuleTags` |
| Menú principal | `TitleMenu`, `TitleScreenTheme`, `MenuKit`, `GlassMenuButton`, `HotspotButton`, `ScreenLook`, `LookPicture`, `LastServer`, `MenuInfo`, `QuickToggles`, `EssentialAnchors` |
| Menú de pausa | `PauseMenu` |
| Ventana R-Shift | `VeloDrawerScreen`, `VeloWindow`, `MenuShell`, `MenuPage`, `ModuleShortcut`, `ModuleDashboard`, `ModulePreview`, `ModuleConfigScreen`, `DenseGui` |
| Temas | `Theme`, `ThemeManager`, `ThemePresets`, `GlassPanel`, `CustomThemeStore`, `ThemeScreen`, `ThemeEditorScreen`, `MenuTheme`, `GlassPrefs`, `SharpFrame`, `GuiFrameCache` |
| APIs | `Module`, `ModuleCategory`, `ConfigField`, `Configurable`, `SafetyTag`, `ModuleRegistry`, `AbstractModule`, `ModuleLocks`, `HudModule`, `HudPosition` |
| Utilidades | `Keys`, `TypingClaim`, `ClientCompat`, `FileStamps`, `MenuFps`, `IBeamCursor`, `VeloFonts`, `PlayerHeads`, `RemoteTextureLoader`, `SettingsTabScreen`, `VeloColorPickerScreen`, `VeloConfirmScreen` |

### Mixins glue portados

`TitleScreenMixin`, `FabiEscapeMenuMixin` (EscapeMenu), `ScreenAccessMixin`,
`FabiTitleLogoMixin` (LogoDrawer/LogoRenderer), `FabiTitleSplashMixin`
(SplashTextRenderer), `FabiTitlePanoramaMixin` (panorama) y los accesores
`GuiGraphicsAccessor`, `ScissorStackAccessor`, `RenderPipelinesAccessor`.

### Assets

Las fuentes de menú (Sora, Inter, Geist, JetBrains Mono, Space Grotesk, IBM Plex,
Poppins, Audiowide, Archivo), los iconos del rail (`textures/icon/nav/*`), los
iconos de módulo (`textures/icon/module/*`), los logos y el shader
`core/frame_copy.fsh` son assets de Velo Client (MIT), renombrados al namespace
`fabiclient`. Las texturas del panorama se generan a partir del arte del launcher
de Velo (`assets/title-panorama.jpg`).

### Sustituciones (backend de Velo sin equivalente en FabiClient)

`SocialClient`, `StoreClient`, `StoreScreen`, `FriendsScreen`, `BugReportScreen`,
`ClipRecorder`, `ProfileScreen`, `WorldHostScreen`, `VeloProfileStore`,
`VeloProfileManager`, `EmoteCatalog`, `RemoteAssets` y demás clases de red/tienda
de Velo se reemplazan por *stubs* locales: los menús conservan la estética exacta
de Velo pero sin backend (FabiClient usa su propio sistema de cosméticos y config).

MIT License

Copyright (c) Velo Client contributors

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
