package com.pensebete.app;

import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;
import android.widget.RemoteViewsService;

import java.util.ArrayList;
import java.util.List;

/** Fournit les lignes de la liste affichée dans le widget. */
public class NoteWidgetService extends RemoteViewsService {

    @Override
    public RemoteViewsFactory onGetViewFactory(Intent intent) {
        return new Factory(getApplicationContext());
    }

    private static class Factory implements RemoteViewsFactory {
        private final Context context;
        private List<NoteStore.Note> notes = new ArrayList<>();

        Factory(Context context) {
            this.context = context;
        }

        @Override public void onCreate() { notes = NoteStore.load(context); }
        @Override public void onDataSetChanged() { notes = NoteStore.load(context); }
        @Override public void onDestroy() { notes.clear(); }
        @Override public int getCount() { return notes.size(); }
        @Override public RemoteViews getLoadingView() { return null; }
        @Override public int getViewTypeCount() { return 1; }
        @Override public boolean hasStableIds() { return true; }

        @Override
        public long getItemId(int position) {
            return position < notes.size() ? notes.get(position).id : position;
        }

        @Override
        public RemoteViews getViewAt(int position) {
            RemoteViews row = new RemoteViews(context.getPackageName(), R.layout.widget_item);
            if (position >= notes.size()) return row;
            NoteStore.Note note = notes.get(position);
            row.setTextViewText(R.id.widget_item_text, NoteStore.priority(note.text) >= 0
                    ? MainActivity.styled(note.text) : "•  " + note.text);

            Intent edit = new Intent();
            edit.putExtra(WidgetActionActivity.EXTRA_ACTION, WidgetActionActivity.ACTION_EDIT);
            edit.putExtra(WidgetActionActivity.EXTRA_ID, note.id);
            row.setOnClickFillInIntent(R.id.widget_item_text, edit);

            Intent del = new Intent();
            del.putExtra(WidgetActionActivity.EXTRA_ACTION, WidgetActionActivity.ACTION_DELETE);
            del.putExtra(WidgetActionActivity.EXTRA_ID, note.id);
            row.setOnClickFillInIntent(R.id.widget_item_delete, del);
            return row;
        }
    }
}
