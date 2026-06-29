package com.swosti.whatsappdemo.model;

public class Message {

    public static final int TYPE_SENT      = 1;
    public static final int TYPE_RECEIVED  = 2;
    public static final int TYPE_DATE      = 3;

    private String text;
    private String timestamp;
    private int    type;
    private boolean isDelivered;
    private boolean isSeen;

    /** Date header row (e.g. "Today", "Yesterday") */
    public Message(String dateLabel) {
        this.text = dateLabel;
        this.type = TYPE_DATE;
    }

    /** Normal sent / received message */
    public Message(String text, String timestamp, int type) {
        this.text      = text;
        this.timestamp = timestamp;
        this.type      = type;
    }

    public String  getText()        { return text; }
    public String  getTimestamp()   { return timestamp; }
    public int     getType()        { return type; }
    public boolean isDelivered()    { return isDelivered; }
    public boolean isSeen()         { return isSeen; }

    public void setDelivered(boolean delivered) { isDelivered = delivered; }
    public void setSeen(boolean seen)           { isSeen = seen; }
}