package com.example.securestoragejava.files;

import android.content.Context;

import com.example.securestoragejava.model.Student;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Serialises and persists a list of {@link Student} objects as a JSON file in internal storage. */
public final class StudentsJsonStore {

    public static final String FILE_NAME = "students.json";

    private StudentsJsonStore() {}

    public static void save(Context ctx, List<Student> students) throws Exception {
        String json = toJson(students);
        try (OutputStreamWriter writer = new OutputStreamWriter(
                ctx.openFileOutput(FILE_NAME, Context.MODE_PRIVATE), StandardCharsets.UTF_8)) {
            writer.write(json);
        }
    }

    public static List<Student> load(Context ctx) {
        try (var stream = ctx.openFileInput(FILE_NAME)) {
            byte[] bytes = InternalTextStore.streamToBytes(stream);
            return fromJson(new String(bytes, StandardCharsets.UTF_8));
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    public static boolean delete(Context ctx) {
        return ctx.deleteFile(FILE_NAME);
    }

    // ── JSON helpers ─────────────────────────────────────────────────────────

    private static String toJson(List<Student> students) throws Exception {
        JSONArray array = new JSONArray();
        for (Student s : students) {
            array.put(new JSONObject()
                    .put("id",   s.id)
                    .put("name", s.name)
                    .put("age",  s.age));
        }
        return array.toString(2);
    }

    private static List<Student> fromJson(String raw) throws Exception {
        JSONArray array = new JSONArray(raw);
        List<Student> list = new ArrayList<>(array.length());
        for (int i = 0; i < array.length(); i++) {
            JSONObject obj = array.getJSONObject(i);
            list.add(Student.build(obj.getInt("id"), obj.getString("name"), obj.getInt("age")));
        }
        return list;
    }
}
