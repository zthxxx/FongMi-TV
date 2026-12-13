package androidx.media3.common.util;

import android.util.Base64;

import androidx.annotation.Nullable;
import androidx.media3.common.C;
import androidx.media3.common.MediaItem;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class LocalClearKeyLicense {

    private LocalClearKeyLicense() {
    }

    public static Map<String, String> parse(@Nullable MediaItem.DrmConfiguration drmConfiguration) {
        if (drmConfiguration == null
                || !C.CLEARKEY_UUID.equals(drmConfiguration.scheme)
                || drmConfiguration.licenseUri == null) {
            return Map.of();
        }
        return parse(drmConfiguration.licenseUri.toString());
    }

    public static Map<String, String> parse(@Nullable String license) {
        if (license == null) return Map.of();
        String trimmed = license.trim();
        if (!trimmed.startsWith("{")) return Map.of();
        try {
            JSONObject root = new JSONObject(trimmed);
            JSONArray keys = root.optJSONArray("keys");
            if (keys == null || keys.length() == 0) return Map.of();
            Map<String, String> result = new LinkedHashMap<>();
            for (int i = 0; i < keys.length(); i++) {
                JSONObject entry = keys.optJSONObject(i);
                if (entry == null) continue;
                String kid = entry.optString("kid", "").trim();
                String k = entry.optString("k", "").trim();
                if (kid.isEmpty() || k.isEmpty()) continue;
                if (!isValidBase64Url(kid) || !isValidBase64Url(k)) continue;
                result.put(kid, k);
            }
            return result.isEmpty() ? Map.of() : Collections.unmodifiableMap(result);
        } catch (JSONException e) {
            return Map.of();
        }
    }

    private static boolean isValidBase64Url(String value) {
        try {
            byte[] decoded = Base64.decode(value, Base64.URL_SAFE | Base64.NO_PADDING | Base64.NO_WRAP);
            return decoded != null && decoded.length > 0;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
