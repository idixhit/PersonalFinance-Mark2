package com.finance.personal_finance.service;

import java.util.List;

public class ChatResponse {

    public List<Choice> choices;

    public String getReply() {
        return choices.get(0).message.content;
    }

    static class Choice {
        public Message message;
    }

    static class Message {
        public String content;
    }
}