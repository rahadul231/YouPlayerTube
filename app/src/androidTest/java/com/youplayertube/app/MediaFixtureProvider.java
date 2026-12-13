package com.youplayertube.app;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.FileOutputStream;

/** Test APK only. Pure Android/Java: its separate process cannot load target APK Kotlin classes. */
public final class MediaFixtureProvider extends ContentProvider {
    @Override public boolean onCreate() { return true; }
    private File file(Uri uri) throws FileNotFoundException {
        String name = uri.getLastPathSegment();
        if (!name.startsWith("orientation-") && !name.startsWith("sample.") && !"damaged.mp4".equals(name) && !"tone.wav".equals(name) && !"tone-long.wav".equals(name) && !"clip.mp4".equals(name) && !"clip-portrait.mp4".equals(name) && !"clip-wide.mp4".equals(name)) throw new FileNotFoundException("Unknown fixture");
        File file = new File(getContext().getCacheDir(), name);
        if (!file.exists()) {
            try (InputStream input = getContext().getAssets().open((name.startsWith("sample.") || name.equals("damaged.mp4") ? "formats/" : "") + name); OutputStream output = new FileOutputStream(file)) {
                byte[] buffer = new byte[8192];
                int count;
                while ((count = input.read(buffer)) != -1) output.write(buffer, 0, count);
            } catch (IOException cause) { throw new FileNotFoundException("Fixture unavailable: " + name); }
        }
        return file;
    }
    @Override public String getType(Uri uri) { String name = uri.getLastPathSegment(); return name != null && name.endsWith(".mp4") ? "video/mp4" : "audio/wav"; }
    @Override public Cursor query(Uri uri, String[] projection, String selection, String[] args, String order) {
        final File file;
        try { file = file(uri); } catch (FileNotFoundException cause) { throw new IllegalArgumentException(cause); }
        String[] columns = projection == null ? new String[]{OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE} : projection;
        Object[] values = new Object[columns.length];
        for (int i=0; i<columns.length; i++) {
            if (OpenableColumns.DISPLAY_NAME.equals(columns[i])) values[i] = file.getName();
            else if (OpenableColumns.SIZE.equals(columns[i])) values[i] = file.length();
        }
        MatrixCursor cursor = new MatrixCursor(columns); cursor.addRow(values); return cursor;
    }
    @Override public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        if (!"r".equals(mode)) throw new FileNotFoundException("Read only");
        return ParcelFileDescriptor.open(file(uri), ParcelFileDescriptor.MODE_READ_ONLY);
    }
    @Override public Uri insert(Uri uri, ContentValues values) { throw new UnsupportedOperationException(); }
    @Override public int update(Uri uri, ContentValues values, String selection, String[] args) { return 0; }
    @Override public int delete(Uri uri, String selection, String[] args) { return 0; }
}
