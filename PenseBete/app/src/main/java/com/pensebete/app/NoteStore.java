package com.pensebete.app;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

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

    private static final Pattern LEADING_NUMBER = Pattern.compile("^\\s*(\\d{1,6})");

    /** Numéro de priorité au début du texte, ou -1 s'il n'y en a pas. */
    public static int priority(String text) {
        Matcher m = LEADING_NUMBER.matcher(text);
        return m.find() ? Integer.parseInt(m.group(1)) : -1;
    }

    /** Notes triées : d'abord celles numérotées (1, 2, 3…), puis les autres. */
    public static synchronized List<Note> load(Context c) {
        List<Note> out = loadRaw(c);
        Collections.sort(out, (a, b) -> {
            int pa = priority(a.text), pb = priority(b.text);
            if (pa < 0 && pb < 0) return 0;
            if (pa < 0) return 1;
            if (pb < 0) return -1;
            return Integer.compare(pa, pb);
        });
        return out;
    }

    private static List<Note> loadRaw(Context c) {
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
        addAll(c, Collections.singletonList(text));
    }

    /** Ajoute plusieurs notes ; la première de la liste se retrouve en haut. */
    public static synchronized void addAll(Context c, List<String> texts) {
        List<Note> notes = loadRaw(c);
        long now = System.currentTimeMillis();
        for (int i = texts.size() - 1; i >= 0; i--) {
            notes.add(0, new Note(now + (texts.size() - i), texts.get(i)));
        }
        save(c, notes);
    }

    public static synchronized void update(Context c, long id, String text) {
        List<Note> notes = loadRaw(c);
        for (int i = 0; i < notes.size(); i++) {
            if (notes.get(i).id == id) {
                notes.set(i, new Note(id, text));
                break;
            }
        }
        save(c, notes);
    }

    public static synchronized void delete(Context c, long id) {
        List<Note> notes = loadRaw(c);
        for (int i = 0; i < notes.size(); i++) {
            if (notes.get(i).id == id) {
                notes.remove(i);
                break;
            }
        }
        save(c, notes);
    }

    public static Note find(Context c, long id) {
        for (Note n : loadRaw(c)) {
            if (n.id == id) return n;
        }
        return null;
    }
}
