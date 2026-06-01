package com.example.securestoragejava.cache;

import android.content.Context;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/** Manages temporary files in the application cache directory. */
public final class CacheStore {

    private CacheStore() {}

    private static File cacheFile(Context ctx, String name) {
        return new File(ctx.getCacheDir(), name);
    }

    public static void write(Context ctx, String fileName, String data) throws Exception {
        try (FileOutputStream out = new FileOutputStream(cacheFile(ctx, fileName))) {
            out.write(data.getBytes(StandardCharsets.UTF_8));
        }
    }

    public static String read(Context ctx, String fileName) throws Exception {
        File target = cacheFile(ctx, fileName);
        if (!target.exists()) return null;
        try (FileInputStream in = new FileInputStream(target)) {
            return new String(readAllBytes(in), StandardCharsets.UTF_8);
        }
    }

    /** Deletes all files in the cache directory and returns the count removed. */
    public static int purge(Context ctx) {
        File[] files = ctx.getCacheDir().listFiles();
        if (files == null) return 0;
        int removed = 0;
        for (File f : files) {
            if (f.isFile() && f.delete()) removed++;
        }
        return removed;
    }

    private static byte[] readAllBytes(InputStream is) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] chunk = new byte[8192];
        int read;
        while ((read = is.read(chunk)) != -1) buffer.write(chunk, 0, read);
        return buffer.toByteArray();
    }
}
