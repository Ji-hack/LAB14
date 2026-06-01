package com.example.securestoragejava.files;

import android.content.Context;

import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;

/** Reads and writes plain-text files in the application's private internal storage. */
public final class InternalTextStore {

    private InternalTextStore() {}

    public static void writeUtf8(Context ctx, String fileName, String content) throws Exception {
        try (OutputStreamWriter writer = new OutputStreamWriter(
                ctx.openFileOutput(fileName, Context.MODE_PRIVATE), StandardCharsets.UTF_8)) {
            writer.write(content);
        }
    }

    public static String readUtf8(Context ctx, String fileName) throws Exception {
        try (FileInputStream fis = ctx.openFileInput(fileName)) {
            return new String(streamToBytes(fis), StandardCharsets.UTF_8);
        }
    }

    public static boolean delete(Context ctx, String fileName) {
        return ctx.deleteFile(fileName);
    }

    /** Utility: drains an {@link InputStream} fully into a byte array. */
    static byte[] streamToBytes(InputStream is) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int n;
        while ((n = is.read(buf)) != -1) out.write(buf, 0, n);
        return out.toByteArray();
    }
}
