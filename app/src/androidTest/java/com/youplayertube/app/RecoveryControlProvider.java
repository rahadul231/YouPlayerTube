package com.youplayertube.app;

import android.content.*;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import java.io.*;
import java.security.MessageDigest;

/** Synthetic test fixtures only; absent from production APK. Runs as the provider UID. */
public class RecoveryControlProvider extends ContentProvider {
    public boolean onCreate() { return true; }
    public Bundle call(String method,String arg,Bundle extras) {
        try {
            Uri uri=Uri.parse("content://"+RecoveryDocumentProvider.AUTHORITY+"/"+arg);
            File file=new File(getContext().getFilesDir(),"recovery-"+arg);
            Bundle result=new Bundle();
            if ("create".equals(method)) {
                try(InputStream input=getContext().getAssets().open(extras != null ? extras.getString("asset","tone-long.wav") : "tone-long.wav");OutputStream out=new FileOutputStream(file)) {
                    byte[] bytes=new byte[8192];int n;while((n=input.read(bytes))!=-1) out.write(bytes,0,n);
                }
            } else if ("grant".equals(method)) {
                getContext().grantUriPermission("com.youplayertube.app",uri,Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
            } else if ("revoke".equals(method)) {
                getContext().revokeUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } else if ("move".equals(method)) {
                if (!file.renameTo(new File(getContext().getFilesDir(),"recovery-"+extras.getString("to")))) throw new IOException("rename failed");
            } else if ("hash".equals(method)) {
                MessageDigest digest=MessageDigest.getInstance("SHA-256");
                try(InputStream in=new FileInputStream(file)) {byte[] b=new byte[8192];int n;while((n=in.read(b))!=-1) digest.update(b,0,n);}
                StringBuilder hex=new StringBuilder();for(byte b:digest.digest()) hex.append(String.format("%02x",b));
                result.putString("hash",hex.toString());
            }
            return result;
        } catch(Exception ex) { throw new IllegalStateException(ex); }
    }
    public String getType(Uri uri) {return null;}
    public Cursor query(Uri u,String[] p,String s,String[] a,String o) {return null;}
    public Uri insert(Uri u,ContentValues v) {throw new UnsupportedOperationException();}
    public int update(Uri u,ContentValues v,String s,String[] a) {throw new UnsupportedOperationException();}
    public int delete(Uri u,String s,String[] a) {throw new UnsupportedOperationException();}
}
