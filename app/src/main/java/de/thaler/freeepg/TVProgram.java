package de.thaler.freeepg;

import android.util.Log;

import java.lang.reflect.InvocationTargetException;

public class TVProgram {
    static String LOG_TAG = "myLog TVProgramm";

    private int id = 0;
    private String title = "no title";
    private String description = "no descriptiom";
    private String category = "no category";
    private String channel = "no channel";
    private long start = 0, stop = 0;

    //  https://dev.to/rajeshbhola1/java-new-vs-newinstance-35hb

    // Setter
    public void setID (int id) {
        this.id = id;
    }
    public void setTitle (String title) {
        this.title = (title != null) ? title : "no title";
    }
    public void setDescription (String description) {
        this.description = (description != null) ? description : "no description";
    }
    public void setCategory (String category) {
        this.category = (category != null) ? category : "no category";
    }
    public void setStart (long start) {
        this.start = start;
    }
    public void setStop (long stop) {
        this.stop = stop;
    }
    public void setChannel (String channel) {
        this.channel = (channel != null) ? channel : "no channel";
    }

    // Getter
    public int getID () { return id; }
    public String getTitle () { return title; }
    public String getDescription () { return description; }
    public String getCategory () { return category; }
    public long getStart () { return start; }
    public long getStop () { return stop; }
    public String getChannel () { return channel; }

}
