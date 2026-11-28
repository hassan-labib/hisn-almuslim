package com.hassan.hisn;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;

/** Serves the installed app's own APK file so it can be shared through the Android share sheet. */
public class ApkProvider extends ContentProvider {
    public static final String NAME = "Hisn-al-Muslim.apk";
    public static final Uri URI = Uri.parse("content://com.hassan.hisn.apk/" + NAME);

    @Override public boolean onCreate() { return true; }
    @Override public String getType(Uri uri) { return "application/vnd.android.package-archive"; }
    @Override public Uri insert(Uri uri, ContentValues v) { return null; }
    @Override public int delete(Uri uri, String s, String[] a) { return 0; }
    @Override public int update(Uri uri, ContentValues v, String s, String[] a) { return 0; }

    private File ready() throws IOException {
        File src = new File(getContext().getApplicationInfo().sourceDir);
        File dir = new File(getContext().getCacheDir(), "share");
        dir.mkdirs();
        File out = new File(dir, NAME);
        if (!out.exists() || out.length() != src.length() || out.lastModified() < src.lastModified()) {
            File tmp = new File(dir, NAME + ".tmp");
            FileInputStream in = new FileInputStream(src);
            FileOutputStream os = new FileOutputStream(tmp);
            try {
                byte[] buf = new byte[65536];
                int n;
                while ((n = in.read(buf)) > 0) os.write(buf, 0, n);
            } finally {
                in.close();
                os.close();
            }
            out.delete();
            if (!tmp.renameTo(out)) throw new IOException("rename failed");
        }
        return out;
    }

    @Override
    public Cursor query(Uri uri, String[] proj, String sel, String[] args, String sort) {
        if (proj == null) proj = new String[]{"_display_name", "_size"};
        long size = new File(getContext().getApplicationInfo().sourceDir).length();
        MatrixCursor c = new MatrixCursor(proj);
        Object[] row = new Object[proj.length];
        for (int i = 0; i < proj.length; i++) {
            if ("_display_name".equals(proj[i])) row[i] = NAME;
            else if ("_size".equals(proj[i])) row[i] = Long.valueOf(size);
        }
        c.addRow(row);
        return c;
    }

    @Override
    public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        try {
            return ParcelFileDescriptor.open(ready(), ParcelFileDescriptor.MODE_READ_ONLY);
        } catch (IOException e) {
            throw new FileNotFoundException(String.valueOf(e));
        }
    }
}
