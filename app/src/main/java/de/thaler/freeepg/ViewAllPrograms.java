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

import static de.thaler.freeepg.Main.allChannels;
import static de.thaler.freeepg.Main.allPrograms;
import static de.thaler.freeepg.MainActivity.mPreferenz;
import static de.thaler.freeepg.MainActivity.mainActivity;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;

import com.google.android.material.appbar.CollapsingToolbarLayout;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.renderscript.Sampler;
import android.text.Html;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.method.ScrollingMovementMethod;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.File;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Comparator;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;
import java.util.TimeZone;


import de.thaler.freeepg.databinding.ActivityViewallprogramsBinding;

public class ViewAllPrograms extends AppCompatActivity {
    static String LOG_TAG = "myLog ViewAllPrograms";
    @SuppressLint("StaticFieldLeak")
    private static HorizontalScrollView scrolling;
    private static long timestampfullHour;


    @SuppressLint("UseCompatLoadingForDrawables")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ActivityViewallprogramsBinding binding = ActivityViewallprogramsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        Toolbar toolbar = binding.toolbar;
        setSupportActionBar(toolbar);
        CollapsingToolbarLayout toolBarLayout = binding.toolbarLayout;
        toolBarLayout.setTitle(getTitle());

        FloatingActionButton fab = binding.fab;
        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // dialog erzeugen
                Dialog allChannelDialog = new Dialog(fab.getContext());
                allChannelDialog.setContentView(R.layout.dialog_allchannels);
                allChannelDialog.setCancelable(false);
                Objects.requireNonNull(
                        allChannelDialog.getWindow()).getAttributes().windowAnimations = R.style.animation;
                ScrollView scrollView = allChannelDialog.findViewById(R.id.dialogAllChannelsDescription);
                //scrollView.setBackground(mainActivity.getDrawable(R.mipmap.ic_tv_foreground));
                LinearLayout linearLayout = allChannelDialog.findViewById(R.id.dialogAllChannelsLinearLayout);

                for (TVChannel tvChannel : allChannels) { // erst alle default sender
                    if (!TextUtils.isDigitsOnly(tvChannel.getChannel())
                        && tvChannel.getShow()) {
                        CheckBox checkBox = new CheckBox(mainActivity);
                        checkBox.setText(tvChannel.getChannel());
                        checkBox.setChecked(true);
                        linearLayout.addView(checkBox);
                    }
                }
                for (TVChannel tvChannel : allChannels) { // dann alle, die nicht gesetzt sind
                    if (!TextUtils.isDigitsOnly(tvChannel.getChannel())
                            && !tvChannel.getShow()) {
                        CheckBox checkBox = new CheckBox(mainActivity);
                        checkBox.setText(tvChannel.getChannel());
                        checkBox.setChecked(false);
                        linearLayout.addView(checkBox);
                    }
                }
                Button close = allChannelDialog.findViewById(R.id.dialogAllChannelsButtonClose);
                close.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        allChannelDialog.dismiss();
                    }
                });
                allChannelDialog.show();
            }
        });

        /// anzeige in der scrolling view ////////////////////

        long timestamp1 = System.currentTimeMillis();

        // die volle Stunde fuer start in scrolling
        Calendar calendar = Calendar.getInstance(TimeZone.getDefault());
        int hourNow = calendar.get(Calendar.HOUR_OF_DAY); // 0-23
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        //volle aktuelle stunde als timestamp - vorzeitig anzeigen
        timestampfullHour = (calendar.getTimeInMillis()/1000)
                - (mPreferenz.getInt("preHour", 1) * 3600L);

        scrolling = findViewById(R.id.scrolling);

        // linke spalte mit kurzen sendernamen
        LinearLayout title = findViewById(R.id.title);
        Main.channelLine(this, title);  // vertical line with sendernames

        // das view über alles
        LinearLayout frame = new LinearLayout(this);
        frame.setOrientation(LinearLayout.VERTICAL);
        // zeitleiste startet um $HouerStart , wie oft? -> "days"
        // zeitleiste vor setzen

        //hourNow = 0;
        hourNow = hourNow - (mPreferenz.getInt("preHour", 1));

        if (hourNow < 0) hourNow = 24 + hourNow;

        Log.i(LOG_TAG, "hourNow " + hourNow);

        frame.addView(Main.timeLine(mPreferenz.getInt("days", 1), hourNow));

        // sortieren
        allChannels.sort((a, b) -> Integer.compare(a.getNumber(), b.getNumber()));

        int z = 0;
        for (TVChannel tvChannel: allChannels) {  // in alle sendernamen
            if (tvChannel.getShow()) {
                LinearLayout line = new LinearLayout(this);
                for (TVProgram program : allPrograms) { // in alle klassen suchen
                    // ab jetzt bis ... 24h = 86400
                    if (tvChannel.getChannel().equals(program.getChannel())    // sender in der liste == class?
                            && (program.getStart() > timestampfullHour)
                            && (program.getStop() < timestampfullHour + (60 * 60 * 24))) {

                        // textview pro sendung
                        //Log.i(LOG_TAG, "- " + program.getTitle());
                        TextView textView = new TextView(this);
                        textView.setTextSize(mPreferenz.getInt("viewTextSize", 22));
                        textView.setTextColor(getColor(R.color.black));

                        textView.setGravity(Gravity.CENTER);
                        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                                ViewGroup.LayoutParams.WRAP_CONTENT,
                                ViewGroup.LayoutParams.WRAP_CONTENT);
                        params.setMargins(0, 4, 0, 4);
                        if (z++ == 0) {   // das erste feld soll sich in die anfangszeit einreihen
                            // Log.i(LOG_TAG, "diff in min; " + ((program.getStart() - (System.currentTimeMillis() / 1000))/60));
                            int space = ((int) ((program.getStart() - timestampfullHour) / 60)
                                    * mPreferenz.getInt("scale", 10));
                            //Log.i(LOG_TAG, "space: " + space);
                            params.setMarginStart((int) space); // erste element aufruecken
                        }
                        textView.setLayoutParams(params);
                        textView.setPadding(12, 0, 0, 0);
                        // laenge der sendung = laenge der textview
                        int len = (int) (program.getStop() - program.getStart()) / 60;  // in min
                        textView.setWidth((int) len * mPreferenz.getInt("scale", 10));
                        textView.setHeight((int) Main.convertDpToPixel(mainActivity,
                                mPreferenz.getInt("programViewHeight", 44)) - 8);
                        textView.setMaxLines(1);
                        textView.setBackgroundResource(R.drawable.shapes_program);
                        // setze die farbe fuer border des views
                        Main.setShapes(textView, program.getCategory());
                        textView.setText(program.getTitle());
                        textView.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                Spanned message;  // markup text
                                //Creating dialog box
                                SimpleDateFormat simpleDateFormat
                                        = new SimpleDateFormat("HH:mm", Locale.getDefault());
                                String html = String.format("%s" +
                                                "<br />%s <i>minutes</i>" +
                                                "<br /><i>begin: %s - end: %s</i>" +
                                                "<br /><b>%s</b>",
                                        program.getDescription(),
                                        len,
                                        simpleDateFormat.format(program.getStart() * 1000),
                                        simpleDateFormat.format(program.getStop() * 1000),
                                        program.getCategory());

                                // spanned string to html format
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                                    message = Html.fromHtml(html, Html.FROM_HTML_MODE_LEGACY);
                                } else {
                                    message = Html.fromHtml(html);
                                }

                                AlertDialog.Builder builder = new AlertDialog.Builder(ViewAllPrograms.this);
                                builder.setTitle(program.getTitle())
                                        .setIcon(getDrawable(R.mipmap.ic_tv_round))
                                        .setMessage(message)
                                        .setCancelable(true)
                                        .setPositiveButton("close", new DialogInterface.OnClickListener() {
                                            @Override
                                            public void onClick(DialogInterface dialog, int which) {
                                                dialog.cancel();
                                            }
                                        });
                                // sender icon anzeigen
                                String downloadDir = mPreferenz.getString("logoDir","logo");
                                File dir = new File(mainActivity.getExternalFilesDir(null), downloadDir);
                                String filePath = dir + File.separator + tvChannel.getChannel() + ".png";
                                if (new File(filePath).exists()) {
                                    Bitmap bmp = BitmapFactory.decodeFile(filePath);
                                    Drawable drawable = new BitmapDrawable(getResources(), bmp);
                                    builder.setIcon(drawable);
                                }
                                AlertDialog programDialog = builder.create();
                                programDialog.show();
                            }
                        });
                        line.addView(textView);
                    }
                }
                frame.addView(line);
                //frame.addView(zeiger);
                z = 0;
            }
        }
        scrolling.addView(frame);

        long timestamp2 = System.currentTimeMillis();
        Log.v(LOG_TAG, "Scrolling: durch in " + (timestamp2-timestamp1) / 1000);

    }

    @Override
    protected void onResume() {
        super.onResume();
        // start timestamp - jetzt timestamp * multiplikator = springt nach aktuelle uhrzeit
        long flipTo = ((((System.currentTimeMillis() / 1000) - timestampfullHour) / 60)
                * mPreferenz.getInt("scale", 10));
        scrolling.post(() -> scrolling.scrollTo((int) flipTo,0));
    }
    @Override
    protected void onDestroy() {
        super.onDestroy();
    }

    public long DateStringToTimesStamp(String DateString) {
        Calendar cal = Calendar.getInstance(Locale.getDefault());
        @SuppressLint("SimpleDateFormat") // zB start="20261203062000"
        DateFormat formatter = new SimpleDateFormat("yyyyMMddHHmmss");
        Date date = null;
        try {
            date = (Date) formatter.parse(DateString);
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
        assert date != null;
        cal.setTime(date);
        return cal.getTimeInMillis() / 1000L;
    }
}