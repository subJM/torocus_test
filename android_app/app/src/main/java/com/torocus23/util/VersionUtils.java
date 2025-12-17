package com.torocus23.util;

import android.text.TextUtils;
import android.util.Log;

/**
 * Version utility class for Semantic Versioning comparison
 * Supports version format: MAJOR.MINOR.PATCH (e.g., 1.0.0, 2.1.3)
 */
public class VersionUtils {
    private static final String TAG = "VersionUtils";

    /**
     * Compare two semantic versions
     * @param version1 First version (e.g., "1.0.0")
     * @param version2 Second version (e.g., "1.0.1")
     * @return Negative if version1 < version2, 0 if equal, positive if version1 > version2
     */
    public static int compareVersions(String version1, String version2) {
        if (TextUtils.isEmpty(version1) || TextUtils.isEmpty(version2)) {
            Log.w(TAG, "Empty version string detected");
            return 0;
        }

        try {
            String[] parts1 = version1.split("\\.");
            String[] parts2 = version2.split("\\.");

            int maxLength = Math.max(parts1.length, parts2.length);

            for (int i = 0; i < maxLength; i++) {
                int v1Part = i < parts1.length ? Integer.parseInt(parts1[i]) : 0;
                int v2Part = i < parts2.length ? Integer.parseInt(parts2[i]) : 0;

                if (v1Part < v2Part) {
                    return -1;
                } else if (v1Part > v2Part) {
                    return 1;
                }
            }

            return 0;
        } catch (NumberFormatException e) {
            Log.e(TAG, "Error parsing version: " + version1 + " or " + version2, e);
            return 0;
        }
    }

    /**
     * Check if version1 is newer than version2
     * @param version1 First version
     * @param version2 Second version
     * @return true if version1 > version2
     */
    public static boolean isNewer(String version1, String version2) {
        return compareVersions(version1, version2) > 0;
    }

    /**
     * Check if version1 is older than version2
     * @param version1 First version
     * @param version2 Second version
     * @return true if version1 < version2
     */
    public static boolean isOlder(String version1, String version2) {
        return compareVersions(version1, version2) < 0;
    }

    /**
     * Check if two versions are equal
     * @param version1 First version
     * @param version2 Second version
     * @return true if version1 == version2
     */
    public static boolean isEqual(String version1, String version2) {
        return compareVersions(version1, version2) == 0;
    }

    /**
     * Check if update is needed
     * @param currentVersion Current app version
     * @param serverVersion Server version
     * @return true if server version is newer than current version
     */
    public static boolean isUpdateNeeded(String currentVersion, String serverVersion) {
        if (TextUtils.isEmpty(currentVersion) || TextUtils.isEmpty(serverVersion)) {
            return false;
        }
        return isNewer(serverVersion, currentVersion);
    }

    /**
     * Normalize version string (remove any non-numeric characters except dots)
     * @param version Version string
     * @return Normalized version string
     */
    public static String normalizeVersion(String version) {
        if (TextUtils.isEmpty(version)) {
            return "0.0.0";
        }
        // Remove any non-numeric characters except dots
        return version.replaceAll("[^0-9.]", "");
    }
}

