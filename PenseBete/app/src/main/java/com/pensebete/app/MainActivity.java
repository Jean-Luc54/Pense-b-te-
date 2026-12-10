package com.pensebete.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {

    public static final String EXTRA_NOTE_ID = "note_id";
    public static final String EXTRA_ADD = "add";

    private EditText input;
    private NotesAdapter adapter;
    private TextView empty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        input = findViewById(R.id.input);
        Button addButton = findViewById(R.id.add_button);
        ListView list = findViewById(R.id.list);
        empty = findViewById(R.id.empty);

        adapter = new NotesAdapter();
        list.setAdapter(adapter);
        list.setEmptyView(empty);

        addButton.setOnClickListener(v -> addFromInput());
        input.setOnEditorActionListener((TextView v, int actionId, KeyEvent e) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                addFromInput();
                return true;
            }
            return false;
        });

        handleIntent(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleIntent(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void handleIntent(Intent intent) {
        if (intent == null) return;
        if (intent.getBooleanExtra(EXTRA_ADD, false)) {
            intent.removeExtra(EXTRA_ADD);
            input.requestFocus();
            getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
            input.postDelayed(() -> {
                InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                imm.showSoftInput(input, InputMethodManager.SHOW_IMPLICIT);
            }, 200);
        }
        long id = intent.getLongExtra(EXTRA_NOTE_ID, -1);
        if (id != -1) {
            intent.removeExtra(EXTRA_NOTE_ID);
            NoteStore.Note n = NoteStore.find(this, id);
            if (n != null) showEditDialog(n);
        }
    }

    private void addFromInput() {
        String text = input.getText().toString().trim();
        if (text.isEmpty()) return;
        NoteStore.add(this, text);
        input.setText("");
        refresh();
    }

    private void refresh() {
        adapter.setNotes(NoteStore.load(this));
    }

    private void showEditDialog(NoteStore.Note note) {
        final EditText edit = new EditText(this);
        edit.setText(note.text);
        edit.setSelection(note.text.length());
        edit.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
                | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        edit.setPadding(pad, pad, pad, pad);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.edit_title)
                .setView(edit)
                .setPositiveButton(R.string.save, (d, w) -> {
                    String t = edit.getText().toString().trim();
                    if (t.isEmpty()) {
                        NoteStore.delete(this, note.id);
                    } else {
                        NoteStore.update(this, note.id, t);
                    }
                    refresh();
                })
                .setNeutralButton(R.string.delete, (d, w) -> deleteNote(note))
                .setNegativeButton(R.string.cancel, null)
                .create();
        dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
        dialog.show();
    }

    private void deleteNote(NoteStore.Note note) {
        NoteStore.delete(this, note.id);
        refresh();
        Toast.makeText(this, R.string.deleted, Toast.LENGTH_SHORT).show();
    }

    private class NotesAdapter extends BaseAdapter {
        private List<NoteStore.Note> notes = new ArrayList<>();

        void setNotes(List<NoteStore.Note> n) {
            notes = n;
            notifyDataSetChanged();
        }

        @Override public int getCount() { return notes.size(); }
        @Override public Object getItem(int p) { return notes.get(p); }
        @Override public long getItemId(int p) { return notes.get(p).id; }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            View v = convertView;
            if (v == null) {
                v = LayoutInflater.from(MainActivity.this).inflate(R.layout.note_item, parent, false);
            }
            NoteStore.Note note = notes.get(position);
            TextView text = v.findViewById(R.id.note_text);
            TextView del = v.findViewById(R.id.note_delete);
            text.setText(note.text);
            text.setOnClickListener(x -> showEditDialog(note));
            del.setOnClickListener(x -> deleteNote(note));
            return v;
        }
    }
}
