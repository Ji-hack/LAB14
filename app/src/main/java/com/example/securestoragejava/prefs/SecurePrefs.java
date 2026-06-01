package com.example.securestoragejava.prefs;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

/** Stores sensitive data using AES-256-GCM encrypted SharedPreferences. */
public final class SecurePrefs {

    private static final String ENCRYPTED_FILE = "secure_storage_vault";
    private static final String KEY_TOKEN      = "user_api_token";

    private static SharedPreferences cachedInstance;

    private SecurePrefs() {}

    private static SharedPreferences openVault(Context ctx) throws Exception {
        if (cachedInstance == null) {
            MasterKey masterKey = new MasterKey.Builder(ctx.getApplicationContext())
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build();
            cachedInstance = EncryptedSharedPreferences.create(
                    ctx.getApplicationContext(),
                    ENCRYPTED_FILE,
                    masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            );
        }
        return cachedInstance;
    }

    public static void saveToken(Context ctx, String token) throws Exception {
        openVault(ctx).edit().putString(KEY_TOKEN, token).apply();
    }

    public static String loadToken(Context ctx) throws Exception {
        return openVault(ctx).getString(KEY_TOKEN, "");
    }

    public static void clear(Context ctx) throws Exception {
        cachedInstance = null;
        openVault(ctx).edit().clear().apply();
    }
}
