package com.example.securestoragejava.external;

import android.content.Context;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/** Handles files stored in the app-specific external directory (no permissions required). */
public final class ExternalAppFilesStore {

    private ExternalAppFilesStore() {}

    private static File targetFile(Context ctx, String fileName) throws Exception {
        File dir = ctx.getExternalFilesDir(null);
        if (dir == null) throw new IllegalStateException("External storage unavailable");
        if (!dir.exists()) dir.mkdirs();
        return new File(dir, fileName);
    }

    /** Writes content to external app-specific storage. Returns the absolute path. */
    public static String write(Context ctx, String fileName, String content) throws Exception {
        File dest = targetFile(ctx, fileName);
        try (FileOutputStream out = new FileOutputStream(dest)) {
            out.write(content.getBytes(StandardCharsets.UTF_8));
        }
        return dest.getAbsolutePath();
    }

    /** Returns the file content, or {@code null} if the file does not exist. */
    public static String read(Context ctx, String fileName) throws Exception {
        File src = targetFile(ctx, fileName);
        if (!src.exists()) return null;
        try (FileInputStream in = new FileInputStream(src)) {
            return new String(readAllBytes(in), StandardCharsets.UTF_8);
        }
    }

    public static boolean delete(Context ctx, String fileName) {
        try {
            return targetFile(ctx, fileName).delete();
        } catch (Exception e) {
            return false;
        }
    }

    private static byte[] readAllBytes(InputStream is) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] chunk = new byte[8192];
        int n;
        while ((n = is.read(chunk)) != -1) buffer.write(chunk, 0, n);
        return buffer.toByteArray();
    }
}
