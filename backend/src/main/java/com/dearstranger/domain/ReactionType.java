package com.dearstranger.domain;

public enum ReactionType {
    MADE_MY_DAY("Your words made someone's Christmas a little better."),
    NEEDED_THIS("Someone needed to hear these exact words today."),
    WARM_HEART("Your letter brought warmth to a stranger across the world.");

    private final String senderMessage;

    ReactionType(String senderMessage) {
        this.senderMessage = senderMessage;
    }

    public String getSenderMessage() {
        return senderMessage;
    }
}
