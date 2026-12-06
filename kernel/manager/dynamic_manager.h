#ifndef __KSU_H_DYNAMIC_MANAGER
#define __KSU_H_DYNAMIC_MANAGER

#include <linux/types.h>

#include "uapi/manager.h"

/*
 * Dynamic manager subsystem.
 *
 * Lets the current manager (or root) authorise additional APKs as managers
 * at runtime: package name + v2 certificate size + certificate SHA-256.
 * Entries are persisted to /data/adb/ksu/.dynamic_managers and re-verified
 * against the on-disk APK before they are honoured.
 */

bool ksu_dynamic_manager_enabled(void);
bool ksu_dynamic_manager_package_registered(const char *package);
bool ksu_dynamic_manager_uid_registered(uid_t uid);
bool ksu_dynamic_manager_verify_apk(char *path, const char *package, uid_t uid);
void ksu_dynamic_manager_reset_verification(void);
void ksu_dynamic_manager_load(void);
int ksu_dynamic_manager_set(struct ksu_manager_cmd *cmd);
int ksu_dynamic_manager_get(struct ksu_manager_cmd *cmd);

/*
 * Manager identity, SukiSU-compatible. is_manager()/is_uid_manager() forward
 * to ksu_manager_uid_authorized(); ksu_manager_package_authorized() is the
 * strict (signature-verified) form used before crowning.
 */
bool ksu_manager_enabled(void);
bool ksu_manager_uid_authorized(uid_t uid);
bool ksu_manager_package_authorized(const char *package, uid_t uid);

/* Static built-in manager package or any registered dynamic manager package. */
bool ksu_is_manager_package(const char *package);

#endif /* __KSU_H_DYNAMIC_MANAGER */
