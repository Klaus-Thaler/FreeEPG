package de.thaler.freeepg;

/*
 * Copyright 2026 Mathias Uebel
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

import android.annotation.SuppressLint;
import android.app.DownloadManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Build;
import android.os.Bundle;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

public class MainActivity extends AppCompatActivity {

    String LOG_TAG = "myLog MainActivity";
    @SuppressLint("StaticFieldLeak")
    public static MainActivity mainActivity;
    public static SharedPreferences mPreferenz;
    public static SharedPreferences.Editor mPreferenzEditor;

    public String[] defaltChannelList;

    private long downloadId;
    private boolean receiverRegistered = false;

    public ProgressBar progressBar;
    public BroadcastReceiver downloadReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
        Log.i(LOG_TAG, "onReceive: " + intent.getAction());
        long finishedId = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1L);

        Log.d(LOG_TAG, "fertig=" + finishedId + ", erwartet=" + downloadId);

        if (finishedId == downloadId) {
            progressBar.setVisibility(View.INVISIBLE);

            Intent newIntent = new Intent(context, ViewAllPrograms.class);
            startActivity(newIntent);
            //finish();
            // Hier optional den Download-Status prüfen
            Log.i(LOG_TAG, "download fertig");
            unregisterReceiver(downloadReceiver);
        }
        }
    };

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Log.i(LOG_TAG, "Android Version: " + Build.VERSION.SDK_INT + " " + Build.VERSION.CODENAME);

        mainActivity = this;
        progressBar = findViewById(R.id.progressBar);
        TextView textViewTitle = findViewById(R.id.textViewTitle);
        textViewTitle.setText("Boomer EPG");

        // TODO: 26.11.26   color 
        mPreferenz = this.getSharedPreferences("MyPref", 0);
        mPreferenzEditor = mPreferenz.edit();
        mPreferenzEditor.putInt("programViewWidth", 128).apply(); // how high the field should be, in dp
        mPreferenzEditor.putInt("programViewHeight", 44).apply(); // how high the field should be, in dp
        mPreferenzEditor.putInt("timeLineViewWidth", 128).apply(); // how high the field should be, in dp
        mPreferenzEditor.putInt("timeLineViewHeight", 44).apply(); // how high the field should be, in dp
        mPreferenzEditor.putInt("viewTextSize", 22).apply();
        mPreferenzEditor.putInt("scale", 16).apply(); // how wide the field should be
        mPreferenzEditor.putString("xmlDir", "xml").apply(); // name of download dir
        mPreferenzEditor.putString("xmlFileName", "epg.xml").apply(); // name of download file
        mPreferenzEditor.putInt("preHour", 6).apply(); // display now minus hours before

        defaltChannelList = new String[]{
                "DasErste.de",
                "ZDF.de",
                "ARTE.de", "phoenix.de",
                "3sat.de",
                "ONE.de",  "ARD-alpha.de",
                 "ZDFinfo.de", "zdf_neo.de",
                "tagesschau24.de", "n-tv.de",
                // private
                "SAT1.de", "ProSieben.de", "RTL.de", "SuperRTL.de", "RTLZWEI.de",
                "VOX.de", "KabelEins.de", "NITRO.de", "DMAX.de",
                "MTV.de", "N24Doku.de","DF1.de", "KiKA.de", "WELT.de",
                // lokale
                "rbbBerlin.de", "rbbBrandenburg.de",
                "NDR.de", //"NDRSchleswig-Holstein.de", "NDRFernsehenHamburg.de",
                //"NDRFernsehenMecklenburg-Vorpommern.de", "NDRFernsehenNiedersachsen.de",
                "WDR.de", // "WDRFernsehenKöln.de", "WDRAachen.de",
                "SWR.de", // "SWRBW.de", "SWRRP.de",
                // "RadioBremenTV.de",
                "MDRSachsen-Anhalt.de", "MDRSachsen-Anhalt.de", "MDRThuringen.de",
                "BR.de", //""BRFernsehenNord.de", "BRFernsehenSud.de"
                "hr.de"
                };

        // bild zum start
        AssetManager assetManager = getAssets();
        InputStream istr = null;
        try {
            istr = assetManager.open("tv.png");
        } catch (IOException e) {
            Log.e(LOG_TAG, "error: " + e);
            throw new RuntimeException(e);
        }
        Bitmap bitmap = BitmapFactory.decodeStream(istr);
        ImageView imageView = findViewById(R.id.tv);
        imageView.setImageBitmap(bitmap);

        // start
        new Handler(Looper.getMainLooper()).post(this::startDownload);

    }

    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    private void startDownload() {
        String downloadDirString = mPreferenz.getString("xmlDir","xml");
        String fileNameString = mPreferenz.getString("xmlFileName","epg.xml");
        File dir = new File(getExternalFilesDir(null), downloadDirString);
        if (!dir.exists() && !dir.mkdirs()) Log.e(LOG_TAG, "The folder could not be created."); // return;

        // remove old file
        File oldFile = new File(dir, fileNameString);
        long lastmod = oldFile.lastModified();
        long unixTime = System.currentTimeMillis();

        // epg file vorhanden? oder aelter als 24h
        if (!oldFile.exists() || (unixTime-lastmod) > 86400000) { // 86400000 == 1 Tag
            long downloadId = FileDownloader.download(this,
                    downloadDirString,
                    "https://free-epg.de/api/epg/de.xml",
                    fileNameString, true);

            // erst weiter, wenn download fertig
            downloadReceiver = new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    long completedId = intent.getLongExtra(
                            DownloadManager.EXTRA_DOWNLOAD_ID, -1L);
                    if (completedId == downloadId) {
                        new Handler(Looper.getMainLooper()).post(Main::createProgramData);
                    }
                }
            };
            registerReceiver(downloadReceiver,
                    new IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE)
            );
        } else {
            new Handler(Looper.getMainLooper()).post(Main::createProgramData);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
    }

    @Override
    protected void onDestroy() {
        if (receiverRegistered) {
            unregisterReceiver(downloadReceiver);
            receiverRegistered = false;
        }
        super.onDestroy();
    }
}