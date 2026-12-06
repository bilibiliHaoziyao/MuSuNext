#ifndef __KSU_H_APK_V2_SIGN
#define __KSU_H_APK_V2_SIGN

#include <linux/types.h>

bool is_manager_apk(char *path);
/* Verify an APK against an arbitrary v2 certificate size/digest pair. */
bool ksu_check_apk_signature(char *path, unsigned expected_size, const char *expected_sha256);
int get_pkg_from_apk_dir_path(char *pkg, const char *path);

#endif
