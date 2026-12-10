package com.pensebete.app;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

/** Activité invisible : reçoit les clics faits dans le widget. */
public class WidgetActionActivity extends Activity {

    public static final String EXTRA_ACTION = "widget_action";
    public static final String EXTRA_ID = "widget_note_id";
    public static final String ACTION_EDIT = "edit";
    public static final String ACTION_DELETE = "delete";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Intent in = getIntent();
        String action = in.getStringExtra(EXTRA_ACTION);
        long id = in.getLongExtra(EXTRA_ID, -1);

        if (ACTION_DELETE.equals(action) && id != -1) {
            NoteStore.delete(this, id);
            Toast.makeText(this, R.string.deleted, Toast.LENGTH_SHORT).show();
        } else if (ACTION_EDIT.equals(action) && id != -1) {
            Intent open = new Intent(this, MainActivity.class);
            open.putExtra(MainActivity.EXTRA_NOTE_ID, id);
            open.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(open);
        }
        finish();
    }
}
