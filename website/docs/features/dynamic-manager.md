# Dynamic Manager

Dynamic Manager lets you authorize extra installed APKs to act as a MuSu Next manager at runtime, without reinstalling or replacing the main manager.

## Usage

1. Open **Settings → Dynamic Manager** in the MuSu Next manager.
2. Turn on the **Enable dynamic managers** master switch.
3. Tap **Add app** and pick an installed APK from the list. The selected app is authorized as a manager.
4. To revoke authorization, tap **Remove** next to the app in the list. Turning off the master switch disables all dynamic managers at once without removing the list.

## How it works

- Once authorized, the app's UID is recognized by the kernel's `is_manager()` check, granting it manager privileges.
- Whether the other manager's UI shows "Activated" depends on that manager's own environment probe; Dynamic Manager only grants the kernel-level manager identity.
- On every boot, the kernel rescans and re-verifies the signatures of authorized APKs; if a signature no longer matches, authorization becomes invalid.
- When an authorized APK is updated (overwritten), its signature is re-verified on the new APK.
