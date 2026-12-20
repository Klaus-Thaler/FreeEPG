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
