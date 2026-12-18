/// Keep the uninstaller's legacy switch as a no-op command path so uninstalling cannot start a second launcher window.
pub const REPORT_UNINSTALL_ARG: &str = "--report-uninstall";

pub fn uninstall_report_requested() -> bool {
    std::env::args().skip(1).any(|a| a == REPORT_UNINSTALL_ARG)
}

/// Launcher uninstall analytics have been removed.
pub fn report_uninstall() {}
