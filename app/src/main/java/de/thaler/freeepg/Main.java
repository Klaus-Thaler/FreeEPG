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
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.text.Html;
import android.text.Spanned;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.Xml;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class Main extends MainActivity {
    static String LOG_TAG = "myLog Main";
    public static List<TVProgram> allPrograms = new ArrayList<>();
    public static List<TVChannel> allChannels = new ArrayList<>();

    /**
     * XmlPullParser
     * <p>
     * searches the XML file in app/files/downloads
     * finds all TV programmes and stores them in classes (TVProgramm.java)
     */
    @SuppressLint("UseCompatLoadingForDrawables")
    public static void createProgramData() {
        String downloadDirString = mPreferenz.getString("xmlDir","xml");
        String fileNameString = mPreferenz.getString("xmlFileName","epg.xml");
        long timestamp1 = System.currentTimeMillis();
        XmlPullParser parser = Xml.newPullParser();

        // download
        File baseDir = mainActivity.getExternalFilesDir(null);
        if (baseDir == null) {
            try {
                throw new IOException("App-specific storage is not available");

            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }

        File downloadDir = new File(baseDir, downloadDirString);
        if (!downloadDir.exists() && !downloadDir.mkdirs()) {
            try {
                throw new IOException("The download folder could not be created");
            } catch (IOException e) {
                Log.e(LOG_TAG, "error " + e);
                throw new RuntimeException(e);
            }
        }

        File xmlFile = new File(downloadDir, fileNameString);

        Log.i(LOG_TAG, "in");

        // parse xml
        try (InputStream inputStream = new FileInputStream(xmlFile)) {
            parser.setInput(inputStream, StandardCharsets.UTF_8.name());
            int event = parser.getEventType();
            while (event != XmlPullParser.END_DOCUMENT) {
                if (event == XmlPullParser.START_TAG
                ) {
                    if (parser.getName().equals("channel")) {
                        TVChannel tvChannel = new TVChannel();
                        String channel = parser.getAttributeValue(0);
                        tvChannel.setChannel(channel);
                        // Innerhalb dieses channel Elements nach display-name suchen
                        int depth = 1;
                        int id = 0;
                        while (depth > 0) {
                            event = parser.next();
                            if (event == XmlPullParser.START_TAG) {
                                if (parser.getName().equals("display-name")) {
                                    String name = parser.nextText();
                                    tvChannel.setDisplayName(name);
                                } else {
                                    if (parser.getName().equals("icon")) {
                                        String icon = parser.getAttributeValue(0);
                                        tvChannel.setIcon(icon);
                                    } else {
                                        depth++;
                                    }
                                }
                            } else {
                                if (event == XmlPullParser.END_TAG) {
                                    depth--;
                                }
                            }
                        }
                        allChannels.add(tvChannel);
                    }
                    if (parser.getName().equals("programme")) {
                        TVProgram tvProgram = new TVProgram();
                        // start stop in timestape
                        String start = parser.getAttributeValue(0).split(" ")[0];
                        String stop = parser.getAttributeValue(1).split(" ")[0];

                        DateTimeFormatter format = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
                        LocalDateTime datumStart = LocalDateTime.parse(start, format);
                        long timestampStart = datumStart.atZone(ZoneId.of("Europe/Berlin"))
                                .toEpochSecond();
                        tvProgram.setStart(timestampStart);

                        LocalDateTime datumStop = LocalDateTime.parse(stop, format);
                        long timestampStop = datumStop.atZone(ZoneId.of("Europe/Berlin"))
                                .toEpochSecond();
                        tvProgram.setStop(timestampStop);

                        // channel
                        String channel = parser.getAttributeValue(2);
                        tvProgram.setChannel(channel);

                        // Innerhalb dieses programme-Elements nach title suchen
                        int depth = 1;
                        int id = 0;
                        while (depth > 0) {
                            event = parser.next();
                            if (event == XmlPullParser.START_TAG) {
                                tvProgram.setID(id++);
                                if (parser.getName().equals("title")) {
                                    tvProgram.setID(id++);
                                    String title = parser.nextText();
                                    tvProgram.setTitle(title);
                                    //Log.i(LOG_TAG, title);
                                } else {
                                    if (parser.getName().equals("desc")) {
                                        String description = parser.nextText();
                                        tvProgram.setDescription(description);
                                    } else if (parser.getName().equals("category")) {
                                        String category = parser.nextText();
                                        tvProgram.setCategory(category);
                                    } else {
                                        depth++;
                                    }
                                }
                            } else {
                                if (event == XmlPullParser.END_TAG) {
                                    depth--;
                                }
                            }
                        }
                        allPrograms.add(tvProgram);
                    }
                }
                event = parser.next();
            }
        } catch (IOException | XmlPullParserException e) {
            Log.e(LOG_TAG, "error eventsByChannel: " + e);
            throw new RuntimeException(e);
        } finally {
            long timestamp2 = System.currentTimeMillis();
            Log.i(LOG_TAG, "datensaetze " + allPrograms.toArray().length);
            Log.v(LOG_TAG, "Main: durch in " + (timestamp2 - timestamp1) / 1000);

            // diese channels werden angezeigt
            int z = 0;      // jeder channel aus defaultChannelList bekommt eine nummer
            for (String defChannel : MainActivity.mainActivity.defaltChannelList) {
                for (TVChannel channel : allChannels) {
                    if (defChannel.equals(channel.getChannel())) {
                        channel.setShow(true);
                        channel.setNumber(z++);
                    }
                }
            }
            // downloads der icons
            new Handler(Looper.getMainLooper()).post(Main::downloadIcons);

            Intent newIntent = new Intent(mainActivity, ViewAllPrograms.class);
            mainActivity.startActivity(newIntent);
            mainActivity.finish();
        }
    }

    /**
     * downloads the logos for the default channels
     */
    public static void downloadIcons() {
        String downloadDir = mPreferenz.getString("logoDir","logo");
        File dir = new File(mainActivity.getExternalFilesDir(null), downloadDir);
        if (!dir.exists() && !dir.mkdirs())
            Log.e(LOG_TAG, "The download folder could not be created"); // return;

        for (TVChannel tvChannel : allChannels) {
            if (tvChannel.getShow() // nur download, wenn noch nicht vorhanden
                && ! new File(dir, tvChannel.getChannel() + ".png").exists()) {
                //Log.e(LOG_TAG, "download " + tvChannel.getChannel() + ".png");
                // download icon pictures, only if show
                long downloadId = FileDownloader.download(mainActivity,
                        downloadDir,
                        tvChannel.getIcon(),
                        tvChannel.getChannel() + ".png", true);
                //Log.i(LOG_TAG, "download id: " + downloadId);
            }
        }
    }

    /**
     * The timeline at the top displays: "05:30 06:00 06:30 ...
     *
     * @param days:     the number of days, e.g. 24 hours or 8 hours ...
     * @param fullHour: starting from the top of the hour
     * @return LinearLayout
     */
    @SuppressLint("UseCompatLoadingForDrawables")
    public static LinearLayout timeLine(int days, int fullHour) {

        Log.i(LOG_TAG, "hour " + (fullHour - mPreferenz.getInt("preHour", 1)));

        // TODO: 21.12.26 hier eine verschiebung


        // timeline
        LinearLayout line = new LinearLayout(mainActivity);
        line.setOrientation(LinearLayout.HORIZONTAL);
        String[] timeList = new String[]{"00:00", "00:30", "01:00", "01:30", "02:00", "02:30", "03:00",
                "03:30", "04:00", "04:30", "05:00", "05:30", "06:00", "06:30", "07:00", "07:30", "08:00",
                "08:30", "09:00", "09:30", "10:00", "10:30", "11:00", "11:30", "12:00", "12:30", "13:00",
                "13:30", "14:00", "14:30", "15:00", "15:30", "16:00", "16:30", "17:00", "17:30", "18:00",
                "18:30", "19:00", "19:30", "20:00", "20:30", "21:00", "21:30", "22:00", "22:30", "23:00",
                "23:30"};
        for (int i = 0; i < days; i++) { // anzeige mehrerer Tage
            int h = 0;  // begrenzt die While
            int a = fullHour * 2;  // 2 halbe stunden
            while (h < 48) { // alle halbe stunde (24 * 2)
                TextView textView = new TextView(mainActivity);
                textView.setTextSize( mPreferenz.getInt("viewTextSize", 22));
                textView.setTextColor(mainActivity.getColor(R.color.black));
                textView.setMaxLines(1);
                textView.setBackground(mainActivity.getDrawable(R.drawable.shapes_channel));
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        Main.convertDpToPixel(mainActivity,
                                mPreferenz.getInt("timeLineViewHeight", 44)) - 8);
                params.setMargins(0, 0, 0, 0);
                textView.setLayoutParams(params);
                textView.setPadding(12, 0, 0, 0);
                textView.setWidth(mPreferenz.getInt("scale", 10) * 30);

                if (timeList.length == a) a = 0;

                textView.setText(timeList[a]);
                line.addView(textView);
                a++;
                h++;
            }
        }
        return line;
    }

    /**
     * create a LinearLayout with all Sender off List allSender
     * @param context context
     * @param title title
     */
    @SuppressLint("UseCompatLoadingForDrawables")
    public static void channelLine(Context context, LinearLayout title) {
        // sortieren
        allChannels.sort((a, b) -> Integer.compare(a.getNumber(), b.getNumber()));
        // erster eintrag in der reihe ist ohne sendername
        Calendar calendar = Calendar.getInstance(TimeZone.getDefault());
        int MonthNow = calendar.get(Calendar.MONTH); // 0-11
        int DayNow = calendar.get(Calendar.DAY_OF_MONTH);
        TextView textViewTime = new TextView(mainActivity);
        textViewTime.setText(String.format("%s.%s.",DayNow, MonthNow + 1));
        textViewTime.setTextSize( mPreferenz.getInt("viewTextSize", 22));
        textViewTime.setTextColor(mainActivity.getColor(R.color.black));

        textViewTime.setMaxLines(1);
        textViewTime.setTextColor(Color.BLACK);
        textViewTime.setBackground(mainActivity.getDrawable(R.drawable.shapes_channel));
        LinearLayout.LayoutParams paramsTime = new LinearLayout.LayoutParams(
                Main.convertDpToPixel(mainActivity,
                        mPreferenz.getInt("timeLineViewWidth", 44)) - 8,
                Main.convertDpToPixel(mainActivity,
                        mPreferenz.getInt("timeLineViewHeight", 44)) - 8);
        paramsTime.setMargins(4, 0, 4, 0);
        textViewTime.setLayoutParams(paramsTime);
        textViewTime.setTextAlignment(TextView.TEXT_ALIGNMENT_CENTER);
        title.addView(textViewTime);

        // logo directory
        String downloadDir = mPreferenz.getString("logoDir","logo");
        File dir = new File(mainActivity.getExternalFilesDir(null), downloadDir);

        for (TVChannel tvChannel : allChannels) {
            if (tvChannel.getShow()) {
                //Log.i(LOG_TAG, "sortiert: " + tvChannel.getShow() + " " + tvChannel.getDisplayName());

                String filePath = dir + File.separator + tvChannel.getChannel() + ".png";
                if (new File(filePath).exists()) {
                    ImageView imageView = new ImageView(mainActivity);
                    imageView.setBackgroundColor(mainActivity.getColor(R.color.gray));
                    Bitmap bmp = BitmapFactory.decodeFile(filePath);
                    imageView.setImageBitmap(bmp);

                    LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                            (int) Main.convertDpToPixel(mainActivity,
                                    mPreferenz.getInt("viewWidth", 44)) - 8,
                            (int) Main.convertDpToPixel(mainActivity,
                                    mPreferenz.getInt("viewHeight", 44)) - 8);
                    params.setMargins(4, 4, 4, 4);
                    imageView.setLayoutParams(params);
                    imageView.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            AlertDialog.Builder builder = new AlertDialog.Builder(context,
                                    R.style.programDialogTheme);
                            // Icon Of Alert Dialog
                            builder.setIcon(mainActivity.getDrawable(R.mipmap.ic_tv_foreground));
                            builder.setTitle(ShortSenderName(tvChannel.getChannel()))
                                    .setMessage(programsNow(tvChannel.getChannel()))
                                    .setCancelable(true)
                                    .setPositiveButton("close", new DialogInterface.OnClickListener() {
                                        @Override
                                        public void onClick(DialogInterface dialog, int which) {
                                            dialog.cancel();
                                        }
                                    });
                            AlertDialog dialog = builder.create();
                            dialog.show();
                        }
                    });
                    title.addView(imageView);
                } else {
                    TextView textView = new TextView(mainActivity);
                    textView.setText(ShortSenderName(tvChannel.getChannel()));
                    textView.setTextSize(22);
                    textView.setTextColor(mainActivity.getColor(R.color.black));
                    textView.setWidth(mPreferenz.getInt("viewWidth", 16));
                    textView.setHeight(mPreferenz.getInt("viewHeight", 16));
                    textView.setMaxLines(1);
                    textView.setTextColor(Color.BLACK);
                    textView.setBackground(mainActivity.getDrawable(R.drawable.shapes_channel));
                    LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT);
                    params.setMargins(0, 0, 0, 0);
                    textView.setLayoutParams(params);
                    textView.setTextAlignment(TextView.TEXT_ALIGNMENT_CENTER);
                    title.addView(textView);
                    textView.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            AlertDialog.Builder builder = new AlertDialog.Builder(context,
                                    R.style.programDialogTheme);
                            // Icon Of Alert Dialog
                            builder.setIcon(mainActivity.getDrawable(R.mipmap.ic_tv_foreground));
                            builder.setTitle(ShortSenderName(tvChannel.getChannel()))
                                    .setMessage(programsNow(tvChannel.getChannel()))
                                    .setCancelable(true)
                                    .setPositiveButton("close", new DialogInterface.OnClickListener() {
                                        @Override
                                        public void onClick(DialogInterface dialog, int which) {
                                            dialog.cancel();
                                        }
                                    });
                            AlertDialog dialog = builder.create();
                            dialog.show();
                        }
                    });
                    title.addView(textView);
                }
            }
        }
    }

    /**
     * @param name name of the sender
     * @return HTML-formatted text
     */
    private static Spanned programsNow(String name) {
        Spanned message = null;
        StringBuilder programList = new StringBuilder();
        // die volle Stunde fuer start in scrolling
        Calendar calendar = Calendar.getInstance(TimeZone.getDefault());
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        long timestampfullHour = (calendar.getTimeInMillis()/1000); //volle aktuelle stunde als timestamp
        programList.append("<i>(").append(name).append(")</i><br /><br />"); // langer name des senders
        for (TVProgram program : Main.allPrograms) {
            if ((program.getChannel().equals(name))
                    && (program.getStart() > timestampfullHour)
                    && (program.getStop() < timestampfullHour + (60*60*3)) // naechste drei stunden
            ) {
                SimpleDateFormat simpleDateFormat
                        = new SimpleDateFormat("HH:mm", Locale.getDefault());
                programList.append("<b>").append(program.getTitle()).append("</b><br />")
                        .append("&nbsp;&nbsp;&nbsp;<i>")
                        .append(simpleDateFormat.format(program.getStart() * 1000))
                        .append(" - ")
                        .append(simpleDateFormat.format(program.getStop() * 1000))
                        .append("</i>&nbsp;&nbsp;&nbsp;")
                        .append(program.getCategory())
                        .append("<br />");
                // spanned string to html format
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    message = Html.fromHtml(programList.toString(), Html.FROM_HTML_MODE_LEGACY);
                } else {
                    message = Html.fromHtml(programList.toString());
                }
            }
        }
        return message;
    }

    /**
     * drawable backgrounds change dynamically
     * after .setBackgroundResource(...)
     * with gradientDrawable colour gradient, strokes in shapes.xml
     * @param textView textView
     * @param value value
     */
    public static void setShapes(TextView textView, String value) {
        // create textview dynamically <getCategory>
        GradientDrawable gradientDrawable = (GradientDrawable) textView.getBackground().getCurrent();
        switch (value) {
            case "Nachrichten":
            case "Politik":
            case "Porträt":
            case "Gesellschaft":
                gradientDrawable.setStroke(1, mainActivity.getColor(R.color.red)); break;
            case "Comedy":
            case "Komödie":
                gradientDrawable.setStroke(1, mainActivity.getColor(R.color.teal_200)); break;
            case "Kinder":
            case "Vorschulreihe":
            case "Animation":
            case "Animationsserie":
            case "Phantasie":
                gradientDrawable.setStroke(1, mainActivity.getColor(R.color.yellow)); break;
            case "Unterhaltung":
            case "Show":
            case "Filme":
            case "Soap":
            case "Drama":
            case "Arztdrama":
            case "Western":
                gradientDrawable.setStroke(1, mainActivity.getColor(R.color.green)); break;
            case "Krimiserie":
            case "Krimi":
            case "Polizeiserie":
            case "True-Crime-Dokureihe":
                gradientDrawable.setStroke(1, mainActivity.getColor(R.color.purple)); break;
            case "Wissen":
            case "Dokumentation":
            case "Reisen":
            case "Reisereportage":
            case "Geschichte":
            case "Dokusoap":
            case "Telenovela":
            case "Abenteuer":
            case "Zoogeschichten":
            case "Natur und Tiere":
            case "Naturdoku":
                gradientDrawable.setStroke(1, mainActivity.getColor(R.color.orange)); break;
            case "Gesundheitsmagazin":
            case "Reportagemagazin":
            case "Auslandsmagazin":
            case "Magazin":
            case "Ratgeber":
            case "Lifestyle":
            case "Talkmagazin":
            case "Verbrauchermagazin":
            case "Kochen":
                gradientDrawable.setStroke(1, mainActivity.getColor(R.color.red)); break;
            case "Jazz":
            case "Musik":
            case "Oper":
            case "Konzert":
            case "Kulturmagazin":
                gradientDrawable.setStroke(1, mainActivity.getColor(R.color.blue)); break;
            case "Regionales":
            case "Regionalinfos":
            case "Regionalmagazin":
                gradientDrawable.setStroke(1, mainActivity.getColor(R.color.teal)); break;
            default:
                gradientDrawable.setStroke(1, mainActivity.getColor(R.color.black)); break;
        }
    }

    private static String ShortSenderName(String SenderName) {
        String shortName = "";
        shortName = SenderName.split("\\.")[0];
        if (shortName.length()>8) shortName = shortName.substring(0,8);
        //Log.i(LOG_TAG, "short: " + shortName);
        return shortName;
    }

    @Override
    protected void onPause() {
        super.onPause();
        /*
        getSharedPreferences(PREFS, MODE_PRIVATE)
                .edit()
                .putInt(KEY_SCROLL_Y, scrolling.getScrollY())
                .apply();
         */
    }

    public static int convertDpToPixel(Context context, int dp) {
        return dp * (context.getResources().getDisplayMetrics().densityDpi / DisplayMetrics.DENSITY_DEFAULT);
    }

    public static int convertPixelToDPp(Context context, int pixel) {
        return pixel * (DisplayMetrics.DENSITY_DEFAULT / context.getResources().getDisplayMetrics().densityDpi);
    }
}
