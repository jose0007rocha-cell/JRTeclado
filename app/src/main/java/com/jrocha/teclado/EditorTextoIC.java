package com.jrocha.teclado;

import android.content.Context;
import android.text.Editable;
import android.text.Selection;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.BaseInputConnection;

/** Campo de texto "falso" usado para editar um item da area de transferencia dentro do proprio teclado. */
public class EditorTextoIC extends BaseInputConnection {
    final Editable ed;

    public EditorTextoIC(Context ctx, String inicial) {
        super(new View(ctx), true);
        ed = getEditable();
        ed.replace(0, ed.length(), inicial);
        Selection.setSelection(ed, inicial.length());
    }

    public String texto() { return ed.toString(); }

    public int cursor() { return Selection.getSelectionStart(ed); }

    @Override public boolean sendKeyEvent(KeyEvent e) {
        if (e.getAction() != KeyEvent.ACTION_DOWN) return true;
        int sel = Math.max(0, Selection.getSelectionStart(ed));
        switch (e.getKeyCode()) {
            case KeyEvent.KEYCODE_DPAD_LEFT:
                Selection.setSelection(ed, Math.max(0, sel - 1));
                return true;
            case KeyEvent.KEYCODE_DPAD_RIGHT:
                Selection.setSelection(ed, Math.min(ed.length(), sel + 1));
                return true;
            case KeyEvent.KEYCODE_ENTER:
                commitText("\n", 1);
                return true;
            case KeyEvent.KEYCODE_DEL:
                deleteSurroundingText(1, 0);
                return true;
        }
        return true;
    }

    @Override public boolean performEditorAction(int action) {
        commitText("\n", 1);
        return true;
    }
}
