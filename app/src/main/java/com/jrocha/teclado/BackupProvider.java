package com.jrocha.teclado;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;

import java.io.File;
import java.io.FileNotFoundException;

/** Entrega o arquivo de backup temporario (pasta de cache) para o app escolhido no "Compartilhar". */
public class BackupProvider extends ContentProvider {
    public static final String AUTORIDADE = "com.jrocha.teclado.backup";

    File arquivo(Uri uri) {
        String nome = uri.getLastPathSegment();
        if (nome == null || nome.contains("/") || nome.contains("..") || !nome.endsWith(".json")) return null;
        File f = new File(new File(getContext().getCacheDir(), "backup"), nome);
        return f.exists() ? f : null;
    }

    @Override public boolean onCreate() { return true; }

    @Override public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        File f = arquivo(uri);
        if (f == null) throw new FileNotFoundException();
        return ParcelFileDescriptor.open(f, ParcelFileDescriptor.MODE_READ_ONLY);
    }

    @Override public Cursor query(Uri uri, String[] proj, String sel, String[] args, String ord) {
        File f = arquivo(uri);
        if (f == null) return null;
        MatrixCursor c = new MatrixCursor(new String[]{OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE});
        c.addRow(new Object[]{f.getName(), f.length()});
        return c;
    }

    @Override public String getType(Uri uri) { return "application/json"; }
    @Override public Uri insert(Uri uri, ContentValues values) { return null; }
    @Override public int delete(Uri uri, String sel, String[] args) { return 0; }
    @Override public int update(Uri uri, ContentValues values, String sel, String[] args) { return 0; }
}
