package org.schabi.newpipe.settings;

import android.app.AlertDialog;
import android.view.View;
import android.widget.EditText;

import org.schabi.newpipe.R;
import org.schabi.newpipe.util.StudyAllowlistManager;

import java.util.Collections;

/**
 * Settings activity to view, add, edit, and remove channels in the StudyPipe allowlist.
 */
public class StudyAllowlistActivity extends BaseFilterListActivity {
    @Override
    protected String getPreferenceKey() {
        return StudyAllowlistManager.PREF_CHANNELS_KEY;
    }

    @Override
    protected String getEmptyViewText() {
        return getString(R.string.study_allowlist_empty);
    }

    @Override
    protected String getAddDialogTitle() {
        return getString(R.string.study_allowlist_add_title);
    }

    @Override
    protected String getActivityTitle() {
        return getString(R.string.study_allowlist_title);
    }

    @Override
    protected void loadFilterItems() {
        StudyAllowlistManager.ensureInitialized(this);
        super.loadFilterItems();
        Collections.sort(filterItems, String.CASE_INSENSITIVE_ORDER);
    }

    @Override
    protected void onItemClicked(final String item) {
        final String[] actions = new String[]{
                getString(R.string.study_allowlist_edit_action),
                getString(R.string.delete)
        };
        new AlertDialog.Builder(this)
                .setTitle(item)
                .setItems(actions, (dialog, which) -> {
                    if (which == 0) {
                        showEditDialog(item);
                    } else {
                        confirmDeleteFilterItem(item);
                    }
                })
                .show();
    }

    private void showEditDialog(final String currentItem) {
        final View view = getLayoutInflater().inflate(R.layout.dialog_add_filter, null);
        final EditText input = view.findViewById(R.id.filter_input);
        input.setText(currentItem);
        input.setSelection(currentItem.length());

        new AlertDialog.Builder(this)
                .setTitle(R.string.study_allowlist_edit_title)
                .setView(view)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                    final String updated = input.getText().toString().trim();
                    editFilterItem(currentItem, updated);
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }
}
