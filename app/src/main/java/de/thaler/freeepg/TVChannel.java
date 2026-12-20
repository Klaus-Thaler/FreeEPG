package de.thaler.freeepg;

import android.util.Log;

import java.io.File;

public class TVChannel extends MainActivity{
    static String LOG_TAG = "myLog TVChannel";
    private int id = 0;
    private boolean show = false;
    private int number = 0;
    private String channel = "no channel";
    private String displayName = "no title";
    private String icon = "no icon";

    // Getter
    public void setChannel (String channel) { this.channel = channel; }
    public void setShow (boolean show) { this.show = show; }
    public void setNumber (int number) { this.number=number; }
    public void setDisplayName (String displayName) {
        this.displayName = displayName;
    }
    public void setIcon (String icon) { this.icon = icon; }

    // Getter
    public boolean getShow () { return show; }
    public int getNumber () { return number; }
    public String getChannel () { return  channel; }
    public String getDisplayName () { return displayName; }
    public String getIcon () { return icon; }

}
