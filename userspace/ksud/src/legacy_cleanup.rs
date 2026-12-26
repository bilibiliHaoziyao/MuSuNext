//! One-time cleanup of pre-0.1.0 built-in MuMount / MuZygisk files on disk.

use log::{info, warn};
use std::path::Path;

/// Remove leftovers of the pre-0.1.0 built-in MuMount / MuZygisk components.
///
/// Only touches legacy built-in artifacts: `/data/adb/metamodule` symlinks that
/// point into `/data/adb/musu/`, and the built-in payload/state files themselves.
/// DirtyFrag data (`musu/dirtyfrag/`) and user-installed metamodules live elsewhere
/// and are never touched.
pub fn cleanup_legacy_builtin() {
    cleanup_legacy_builtin_at(Path::new("/data/adb"));
}

fn cleanup_legacy_builtin_at(adb_dir: &Path) {
    let musu_dir = adb_dir.join("musu");
    if !musu_dir.join("state.json").exists()
        && !musu_dir.join("meta-hybrid").exists()
        && !musu_dir.join("zygisk").exists()
    {
        return;
    }

    let link = adb_dir.join("metamodule");
    if let Ok(target) = std::fs::read_link(&link) {
        let resolved = if target.is_absolute() {
            target
        } else {
            adb_dir.join(&target)
        };
        if resolved.starts_with(musu_dir.join("meta-hybrid")) || resolved.starts_with(musu_dir.join("zygisk")) {
            match std::fs::remove_file(&link) {
                Ok(()) => info!("removed legacy builtin metamodule symlink {link:?}"),
                Err(e) => warn!("failed to remove legacy metamodule symlink: {e}"),
            }
        }
    }

    for name in [
        "meta-hybrid", "zygisk", "run",
        ".staging-meta-hybrid", ".staging-zygisk",
        ".old-meta-hybrid", ".old-zygisk",
    ] {
        let dir = musu_dir.join(name);
        if dir.exists() {
            if let Err(e) = std::fs::remove_dir_all(&dir) {
                warn!("failed to remove legacy builtin dir {dir:?}: {e}");
            }
        }
    }
    for file in ["state.json", ".lock"] {
        let f = musu_dir.join(file);
        if f.exists() {
            if let Err(e) = std::fs::remove_file(&f) {
                warn!("failed to remove legacy builtin file {f:?}: {e}");
            }
        }
    }
    info!("legacy builtin cleanup completed (dirtyfrag preserved)");
}
#[cfg(test)]
mod legacy_cleanup_tests {
    use super::cleanup_legacy_builtin_at;
    use std::os::unix::fs::symlink;

    #[test]
    fn cleans_legacy_builtin_and_keeps_dirtyfrag_and_user_meta() {
        let tmp = tempfile::tempdir().unwrap();
        let adb = tmp.path();
        let musu = adb.join("musu");
        std::fs::create_dir_all(musu.join("meta-hybrid")).unwrap();
        std::fs::create_dir_all(musu.join("zygisk/bin")).unwrap();
        std::fs::create_dir_all(musu.join("run")).unwrap();
        std::fs::create_dir_all(musu.join("dirtyfrag")).unwrap();
        std::fs::write(musu.join("dirtyfrag/state.json"), b"{}").unwrap();
        std::fs::write(musu.join("state.json"), b"{}").unwrap();
        std::fs::write(musu.join(".lock"), b"").unwrap();
        symlink(musu.join("meta-hybrid"), adb.join("metamodule")).unwrap();

        cleanup_legacy_builtin_at(adb);

        assert!(!adb.join("metamodule").exists());
        assert!(!musu.join("meta-hybrid").exists());
        assert!(!musu.join("zygisk").exists());
        assert!(!musu.join("run").exists());
        assert!(!musu.join("state.json").exists());
        assert!(musu.join("dirtyfrag/state.json").exists());
    }

    #[test]
    fn keeps_user_installed_metamodule_symlink() {
        let tmp = tempfile::tempdir().unwrap();
        let adb = tmp.path();
        let musu = adb.join("musu");
        std::fs::create_dir_all(&musu).unwrap();
        std::fs::create_dir_all(adb.join("modules/custom-meta")).unwrap();
        std::fs::write(musu.join("state.json"), b"{}").unwrap();
        std::fs::create_dir_all(musu.join("meta-hybrid")).unwrap();
        symlink(adb.join("modules/custom-meta"), adb.join("metamodule")).unwrap();

        cleanup_legacy_builtin_at(adb);

        assert!(adb.join("metamodule").is_symlink());
    }

    #[test]
    fn noop_without_legacy_files() {
        let tmp = tempfile::tempdir().unwrap();
        let adb = tmp.path();
        std::fs::create_dir_all(adb.join("musu/dirtyfrag")).unwrap();
        cleanup_legacy_builtin_at(adb);
        assert!(adb.join("musu").exists());
        assert!(!adb.join("metamodule").exists());
    }
}
