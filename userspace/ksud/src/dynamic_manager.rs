/*
 * Dynamic manager operations backed by KSU_IOCTL_MANAGER_CMD.
 *
 * Lets the current manager (or root) register additional APKs as managers
 * at runtime: package name + v2 certificate size + certificate SHA-256.
 * The kernel re-verifies each entry against the on-disk base.apk before
 * honouring it; this file only manages the list and its persistence.
 */
use anyhow::Result;
use std::fs;
use std::io::Write;
use std::path::Path;

use crate::ksu_uapi;
use crate::ksucalls::dynamic_manager_io;

pub const DYNAMIC_MANAGER_FILE: &str = "/data/adb/ksu/.dynamic_managers";
const DYNAMIC_MANAGER_MAGIC: u32 = 0x4d53_4b44;
const DYNAMIC_MANAGER_VERSION: u32 = 1;

fn copy_manager_string<const N: usize>(target: &mut [libc::c_char; N], value: &str) -> Result<()> {
    anyhow::ensure!(
        value.len() < N && !value.as_bytes().contains(&0),
        "value is too long or contains NUL"
    );
    for (slot, byte) in target.iter_mut().zip(value.bytes()) {
        *slot = byte as libc::c_char;
    }
    Ok(())
}

fn cstr_from_array<const N: usize>(value: &[libc::c_char; N]) -> String {
    let bytes = unsafe { std::slice::from_raw_parts(value.as_ptr().cast::<u8>(), N) };
    let end = bytes.iter().position(|b| *b == 0).unwrap_or(N);
    String::from_utf8_lossy(&bytes[..end]).into_owned()
}

pub fn lookup_package_uid(package: &str) -> Result<u32> {
    let packages = fs::read_to_string("/data/system/packages.list")?;
    for line in packages.lines() {
        let mut fields = line.split_whitespace();
        if fields.next() == Some(package) {
            let uid = fields
                .next()
                .ok_or_else(|| anyhow::anyhow!("missing package UID"))?;
            return Ok(uid.parse()?);
        }
    }
    anyhow::bail!("package is not installed")
}

fn state_bytes(state: &ksu_uapi::ksu_manager_cmd) -> Vec<u8> {
    let mut bytes = Vec::with_capacity(16 + std::mem::size_of_val(&state.entries));
    bytes.extend_from_slice(&DYNAMIC_MANAGER_MAGIC.to_le_bytes());
    bytes.extend_from_slice(&DYNAMIC_MANAGER_VERSION.to_le_bytes());
    bytes.extend_from_slice(&state.enabled.to_le_bytes());
    bytes.extend_from_slice(&state.count.to_le_bytes());
    let entries = unsafe {
        std::slice::from_raw_parts(
            state.entries.as_ptr().cast::<u8>(),
            std::mem::size_of_val(&state.entries),
        )
    };
    bytes.extend_from_slice(entries);
    bytes
}

fn persist() -> Result<()> {
    let state = manager_get()?;
    let path = Path::new(DYNAMIC_MANAGER_FILE);
    let temp_path = path.with_extension("tmp");
    let mut file = fs::OpenOptions::new()
        .create(true)
        .truncate(true)
        .write(true)
        .open(&temp_path)?;
    file.write_all(&state_bytes(&state))?;
    file.sync_all()?;
    drop(file);
    fs::rename(temp_path, path)?;
    Ok(())
}

pub fn manager_get() -> Result<ksu_uapi::ksu_manager_cmd> {
    let mut cmd: ksu_uapi::ksu_manager_cmd = unsafe { std::mem::zeroed() };
    cmd.operation = ksu_uapi::KSU_MANAGER_GET;
    dynamic_manager_io(&raw mut cmd)?;
    Ok(cmd)
}

pub fn manager_add(package: &str, cert_size: u32, hash: &str) -> Result<()> {
    let mut cmd: ksu_uapi::ksu_manager_cmd = unsafe { std::mem::zeroed() };
    cmd.operation = ksu_uapi::KSU_MANAGER_ADD;
    cmd.cert_size = cert_size;
    cmd.uid = lookup_package_uid(package)?;
    copy_manager_string(&mut cmd.package, package)?;
    copy_manager_string(&mut cmd.hash, hash)?;
    dynamic_manager_io(&raw mut cmd)?;
    persist()
}

pub fn manager_remove(package: &str) -> Result<()> {
    let mut cmd: ksu_uapi::ksu_manager_cmd = unsafe { std::mem::zeroed() };
    cmd.operation = ksu_uapi::KSU_MANAGER_REMOVE;
    copy_manager_string(&mut cmd.package, package)?;
    dynamic_manager_io(&raw mut cmd)?;
    persist()
}

pub fn manager_set_enabled(enabled: bool) -> Result<()> {
    let mut cmd: ksu_uapi::ksu_manager_cmd = unsafe { std::mem::zeroed() };
    cmd.operation = ksu_uapi::KSU_MANAGER_SET_ENABLED;
    cmd.enabled = u32::from(enabled);
    dynamic_manager_io(&raw mut cmd)?;
    persist()
}

pub fn manager_clear() -> Result<()> {
    let mut cmd: ksu_uapi::ksu_manager_cmd = unsafe { std::mem::zeroed() };
    cmd.operation = ksu_uapi::KSU_MANAGER_CLEAR;
    dynamic_manager_io(&raw mut cmd)?;
    persist()
}

/// Print in the line protocol parsed by the manager UI:
/// `enabled: <bool>` then one `package\tcert_size\thash\tuid` line per entry.
pub fn manager_list() -> Result<()> {
    let state = manager_get()?;
    println!("enabled: {}", state.enabled != 0);
    for i in 0..state.count.min(ksu_uapi::KSU_MANAGER_MAX_ENTRIES as u32) as usize {
        let entry = &state.entries[i];
        println!(
            "{}\t{}\t{}\t{}",
            cstr_from_array(&entry.package),
            entry.cert_size,
            cstr_from_array(&entry.hash),
            entry.uid,
        );
    }
    Ok(())
}
