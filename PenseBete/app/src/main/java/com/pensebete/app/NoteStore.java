package com.pensebete.app;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/** Stocke les notes sur le téléphone (aucune connexion internet). */
public final class NoteStore {

    public static final class Note {
        public final long id;
        public final String text;

        Note(long id, String text) {
            this.id = id;
            this.text = text;
        }
    }

    private static final String PREFS = "pense_bete";
    private static final String KEY = "notes";

    private NoteStore() {}

    private static SharedPreferences prefs(Context c) {
        return c.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static synchronized List<Note> load(Context c) {
        List<Note> out = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(prefs(c).getString(KEY, "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                out.add(new Note(o.getLong("id"), o.getString("text")));
            }
        } catch (JSONException ignored) {
        }
        return out;
    }

    private static void save(Context c, List<Note> notes) {
        JSONArray arr = new JSONArray();
        try {
            for (Note n : notes) {
                JSONObject o = new JSONObject();
                o.put("id", n.id);
                o.put("text", n.text);
                arr.put(o);
            }
        } catch (JSONException ignored) {
        }
        prefs(c).edit().putString(KEY, arr.toString()).commit();
        NoteWidget.refreshAll(c);
    }

    public static synchronized void add(Context c, String text) {
        List<Note> notes = load(c);
        notes.add(0, new Note(System.currentTimeMillis(), text));
        save(c, notes);
    }

    public static synchronized void update(Context c, long id, String text) {
        List<Note> notes = load(c);
        for (int i = 0; i < notes.size(); i++) {
            if (notes.get(i).id == id) {
                notes.set(i, new Note(id, text));
                break;
            }
        }
        save(c, notes);
    }

    public static synchronized void delete(Context c, long id) {
        List<Note> notes = load(c);
        for (int i = 0; i < notes.size(); i++) {
            if (notes.get(i).id == id) {
                notes.remove(i);
                break;
            }
        }
        save(c, notes);
    }

    public static Note find(Context c, long id) {
        for (Note n : load(c)) {
            if (n.id == id) return n;
        }
        return null;
    }
}
