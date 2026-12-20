package de.thaler.freeepg;

import android.app.DownloadManager;
import android.content.Context;
import android.net.Uri;
import android.os.Environment;
import android.util.Log;

import androidx.lifecycle.LifecycleOwner;

import java.io.File;
import java.io.IOException;

public final class FileDownloader extends MainActivity {
    static String LOG_TAG = "myLog FileDownloader";

    public static long download(Context context, String subDir, String uriString, String fileName, boolean replace) {
        File dir = new File(mainActivity.getExternalFilesDir(null), subDir);
        if (!dir.exists() && !dir.mkdirs()) Log.e(LOG_TAG, "Ordner konnte nicht erstellt werden"); // return;

        File oldFile = new File(dir, fileName);

        if (replace && oldFile.exists() && !oldFile.delete()) {
            try {
                throw new IOException("Alte epg.xml konnte nicht gelöscht werden");
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }

        DownloadManager.Request request = new DownloadManager.Request(Uri.parse(uriString));
        request.setTitle("file download");
        request.setDescription(fileName);
        request.setNotificationVisibility(
                DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);

        // Speichert in
        // adb shell ls -lah /storage/emulated/0/Android/data/de.thaler.freeepg/files/xml
        request.setDestinationInExternalFilesDir(context, subDir, fileName);
        //request.setDestinationInExternalPublicDir(context, subDir, fileName);

        DownloadManager manager =
                (DownloadManager) context.getSystemService(Context.DOWNLOAD_SERVICE);

        if (manager == null) {
            Log.i(LOG_TAG, "DownloadManager ist nicht verfügbar.");
            throw new IllegalStateException("DownloadManager ist nicht verfügbar.");
        }
        return manager.enqueue(request);
    }
}