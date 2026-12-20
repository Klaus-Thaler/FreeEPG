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
