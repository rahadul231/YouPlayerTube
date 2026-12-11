package com.youplayertube.app;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import java.io.*;

/** Private, read-only test provider. Android enforces actual URI grants for the target UID. */
public class RecoveryDocumentProvider extends ContentProvider {
    static final String AUTHORITY="com.youplayertube.app.test.recovery";
    File file(Uri uri) { return new File(getContext().getFilesDir(),"recovery-"+uri.getLastPathSegment()); }
    public boolean onCreate() { return true; }
    public String getType(Uri uri) { String name=uri.getLastPathSegment(); return name.endsWith(".mp4") ? "video/mp4" : name.endsWith(".flac") ? "audio/flac" : "audio/wav"; }
    public Cursor query(Uri uri,String[] projection,String selection,String[] args,String sort) {
        MatrixCursor cursor=new MatrixCursor(new String[]{OpenableColumns.DISPLAY_NAME,OpenableColumns.SIZE});
        File f=file(uri);cursor.addRow(new Object[]{uri.getLastPathSegment(),f.length()});return cursor;
    }
    public ParcelFileDescriptor openFile(Uri uri,String mode) throws FileNotFoundException {
        if (!"r".equals(mode)) throw new FileNotFoundException("Read only");
        return ParcelFileDescriptor.open(file(uri),ParcelFileDescriptor.MODE_READ_ONLY);
    }
    public Uri insert(Uri uri,ContentValues values) { throw new UnsupportedOperationException("read only"); }
    public int update(Uri uri,ContentValues values,String where,String[] args) { throw new UnsupportedOperationException("read only"); }
    public int delete(Uri uri,String where,String[] args) { throw new UnsupportedOperationException("Original must not be deleted"); }
}
