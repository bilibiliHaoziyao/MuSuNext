//! Data sources for snapshot backup/restore.
//!
//! Two sources, both read straight from their on-disk representation so this
//! module stays usable without the Android-only ksucalls/module modules:
//!   * modules: `/data/adb/modules/<id>/module.prop` + `disable` marker
//!   * allowlist: kernel-persisted `/data/adb/ksu/.allowlist` (uapi/app_profile.h v4)

use anyhow::{Context, Result};
use serde_json::{Value, json};
use std::{
    fs::{self, File},
    path::Path,
};

#[cfg(target_os = "android")]
pub const MODULE_DIR: &str = crate::defs::MODULE_DIR;
#[cfg(not(target_os = "android"))]
pub const MODULE_DIR: &str = "/data/adb/modules/";

pub const SNAPSHOT_DIR: &str = "/data/adb/ksu/snapshot/";

pub use super::allowlist::{read_profiles, write_profiles};

// --- modules ---------------------------------------------------------------

fn valid_module_id(id: &str) -> bool {
    !id.is_empty()
        && !id.starts_with('.')
        && id.len() <= 128
        && id
            .chars()
            .all(|c| c.is_ascii_alphanumeric() || matches!(c, '_' | '-' | '.'))
}

fn read_prop(path: &Path, key: &str) -> String {
    let Ok(text) = fs::read_to_string(path) else {
        return String::new();
    };
    for line in text.lines() {
        if let Some((k, v)) = line.split_once('=')
            && k.trim() == key
        {
            return v.trim().to_string();
        }
    }
    String::new()
}

pub fn read_modules() -> Result<Vec<Value>> {
    let entries = match fs::read_dir(MODULE_DIR) {
        Ok(entries) => entries,
        Err(err) if err.kind() == std::io::ErrorKind::NotFound => return Ok(Vec::new()),
        Err(err) => return Err(err).context("read module dir"),
    };
    let mut modules = Vec::new();
    for entry in entries.flatten() {
        let path = entry.path();
        let id = entry.file_name().to_string_lossy().into_owned();
        if !path.is_dir() || !valid_module_id(&id) || !path.join("module.prop").is_file() {
            continue;
        }
        modules.push(json!({
            "id": id,
            "enabled": !path.join("disable").exists(),
            "name": read_prop(&path.join("module.prop"), "name"),
            "version": read_prop(&path.join("module.prop"), "version"),
        }));
    }
    modules.sort_by(|a, b| a["id"].as_str().cmp(&b["id"].as_str()));
    Ok(modules)
}

/// Restore only enable/disable markers. Missing modules are left untouched.
pub fn apply_modules(modules: &[Value]) -> Result<(usize, usize)> {
    let mut applied = 0;
    let mut missing = 0;
    for entry in modules {
        let Some(id) = entry.get("id").and_then(Value::as_str) else {
            continue;
        };
        if !valid_module_id(id) {
            log::warn!("snapshot: refusing invalid module id {id:?}");
            continue;
        }
        let dir = Path::new(MODULE_DIR).join(id);
        if !dir.is_dir() {
            missing += 1;
            log::warn!("snapshot: module {id} is not installed, skipping state restore");
            continue;
        }
        let marker = dir.join("disable");
        let enabled = entry.get("enabled").and_then(Value::as_bool).unwrap_or(false);
        if enabled {
            if marker.exists() {
                fs::remove_file(&marker).with_context(|| format!("enable module {id}"))?;
            }
        } else {
            File::create(&marker).with_context(|| format!("disable module {id}"))?;
        }
        applied += 1;
    }
    Ok((applied, missing))
}

// Kept for archive schema compatibility; legacy entries are ignored.
pub fn read_builtins() -> Vec<Value> {
    Vec::new()
}

pub fn apply_builtins(_builtins: &[Value]) -> Result<usize> {
    Ok(0)
}
