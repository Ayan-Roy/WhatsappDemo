package com.swosti.whatsappdemo.model;

public class ChatUser {

    public enum MessageStatus { NONE, SENT, DELIVERED, READ }

    private final String name;
    private final String lastMessage;
    private final String timestamp;
    private final int unreadCount;
    private final boolean isOnline;
    private final boolean isMuted;
    private final MessageStatus messageStatus;
    private final int avatarColorIndex;
    private final boolean isGroup;

    public ChatUser(String name, String lastMessage, String timestamp,
                    int unreadCount, boolean isOnline, boolean isMuted,
                    MessageStatus messageStatus, int avatarColorIndex, boolean isGroup) {
        this.name             = name;
        this.lastMessage      = lastMessage;
        this.timestamp        = timestamp;
        this.unreadCount      = unreadCount;
        this.isOnline         = isOnline;
        this.isMuted          = isMuted;
        this.messageStatus    = messageStatus;
        this.avatarColorIndex = avatarColorIndex;
        this.isGroup          = isGroup;
    }

    public String getName()                 { return name; }
    public String getLastMessage()          { return lastMessage; }
    public String getTimestamp()            { return timestamp; }
    public int getUnreadCount()             { return unreadCount; }
    public boolean isOnline()               { return isOnline; }
    public boolean isMuted()                { return isMuted; }
    public MessageStatus getMessageStatus() { return messageStatus; }
    public int getAvatarColorIndex()        { return avatarColorIndex; }
    public boolean isGroup()                { return isGroup; }

    public String getInitials() {
        if (name == null || name.isEmpty()) return "?";
        String[] parts = name.trim().split("\\s+");
        if (parts.length >= 2)
            return (String.valueOf(parts[0].charAt(0)) + parts[1].charAt(0)).toUpperCase();
        return name.substring(0, Math.min(2, name.length())).toUpperCase();
    }
}