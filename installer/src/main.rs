// Entry point of the small installer: finds the latest launcher version, downloads the installer,
// checks the signature and runs it (Windows) or puts the app in place (macOS/Linux).
// URLs are in manifest.rs, downloading is in install.rs. This file only has the order of the steps.
#![cfg_attr(windows, windows_subsystem = "windows")]

mod install;
mod manifest;
#[cfg(unix)]
mod place;
#[cfg(unix)]
mod ui {
    pub use crate::console::*;
}
#[cfg(unix)]
mod console;
#[cfg(windows)]
mod ui;

const HELP: &str = "Verifica tu conexión a internet y tu antivirus, luego ejecuta el instalador de nuevo. \
Si no funciona, descarga el instalador completo desde la página de lanzamientos.";

#[cfg(windows)]
const STUCK_COPY: &str = "El instalador de FabiClient ya se está ejecutando, pero no responde.\n\n\
Cierra FabiClientSetup.exe en el Administrador de tareas (Ctrl+Shift+Esc) o reinicia la computadora \
y vuelve a ejecutar el instalador.";

#[cfg(windows)]
fn main() {
    // panic = "abort" and no console: without the hook a panic ended the process with nothing on screen
    // (report of 14.11.2026, «the installer does absolutely nothing»). The hook still runs before the abort.
    std::panic::set_hook(Box::new(|info| {
        ui::fail(&format!("El instalador de FabiClient se detuvo debido a un error.\n\n{}\n\n{}", info, HELP));
    }));
    let lock = single_instance();
    if matches!(lock, Instance::AlreadyRunning) {
        // The lock is held but no window answers: a copy that hung or is still starting. Saying so beats
        // a click that does nothing at all.
        if !ui::raise_existing() {
            ui::fail(STUCK_COPY);
        }
        return;
    }
    install::sweep_stale();

    let outcome = ui::run(|report| {
        let workspace = install::Workspace::create()?;
        let client = install::client()?;

        report.status("Buscando la última versión…");
        let build = install::fetch_build(&client)?;

        let payload = workspace.file(install::PAYLOAD_NAME);
        report.status(format!("Descargando FabiClient {}…", build.version));
        install::download_verified(&client, &build, &payload, |done, total| report.progress(done, total), || report.status("Verificando firma…"))?;

        report.status("Instalando…");
        install::run_installer(&payload, workspace.path())
    });

    match outcome {
        Some(Ok(())) => {}
        Some(Err(reason)) => {
            ui::fail(&format!("No se pudo instalar FabiClient.\n\n{}\n\n{}", reason, HELP));
            std::process::exit(1);
        }
        // The window was closed before the work finished. Quietly, but not a success.
        None => std::process::exit(1),
    }
}

/// The same flow as on Windows, with the console for a window: on macOS and
/// Linux the stub is started from a terminal by the bootstrap script, and a
/// GUI toolkit would drag GTK or Cocoa into a file that must stay small.
#[cfg(unix)]
fn main() {
    let lock = install::single_instance();
    if matches!(lock, install::Instance::AlreadyRunning) {
        eprintln!("La instalación de FabiClient ya está en curso en otra ventana.");
        std::process::exit(1);
    }
    install::sweep_stale();

    let outcome = ui::run(|report| {
        let workspace = install::Workspace::create()?;
        let client = install::client()?;

        report.status("Buscando la última versión…");
        let build = install::fetch_build(&client)?;

        let payload = workspace.file(install::PAYLOAD_NAME);
        report.status(format!("Descargando FabiClient {}…", build.version));
        install::download_verified(&client, &build, &payload, |done, total| report.progress(done, total), || report.status("Verificando firma…"))?;

        report.status("Instalando…");
        let app = place::place(&payload, workspace.path())?;

        report.status(format!("Listo: {}", app.display()));
        // The launcher is already installed by now, so a desktop that refuses to
        // start it is a note, not a failed install.
        if let Err(reason) = place::launch(&app) {
            report.status(format!("No se pudo iniciar ({}) — abre FabiClient manualmente.", reason));
        }
        Ok(())
    });

    if let Some(Err(reason)) = outcome {
        ui::fail(&format!("No se pudo instalar FabiClient.\n\n{}\n\n{}", reason, HELP));
        std::process::exit(1);
    }
}

#[cfg(windows)]
enum Instance {
    Held(#[allow(dead_code)] InstanceLock),
    AlreadyRunning,
    Unknown,
}

#[cfg(windows)]
struct InstanceLock(windows_sys::Win32::Foundation::HANDLE);

#[cfg(windows)]
impl Drop for InstanceLock {
    fn drop(&mut self) {
        // Windows system call: close the mutex handle on exit.
        unsafe { windows_sys::Win32::Foundation::CloseHandle(self.0) };
    }
}

/// Two copies would race over the same temporary files and hand two installers
/// to NSIS at once. A mutex that could not be created at all is not a second
/// copy: refusing to start there would look like the installer doing nothing.
#[cfg(windows)]
fn single_instance() -> Instance {
    use windows_sys::Win32::Foundation::{CloseHandle, GetLastError, ERROR_ALREADY_EXISTS};
    use windows_sys::Win32::System::Threading::CreateMutexW;

    let name = ui::wide("Local\\FabiClientSetup");
    // Windows system call: a named mutex, so two copies of the installer cannot run at once.
    let handle = unsafe { CreateMutexW(std::ptr::null(), 1, name.as_ptr()) };
    if handle.is_null() {
        return Instance::Unknown;
    }
    if unsafe { GetLastError() } == ERROR_ALREADY_EXISTS {
        unsafe { CloseHandle(handle) };
        return Instance::AlreadyRunning;
    }
    Instance::Held(InstanceLock(handle))
}
