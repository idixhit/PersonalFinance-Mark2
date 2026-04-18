package com.finance.personal_finance.service;

import java.util.List;

public class ChatRequest {

    public String model = "gpt-4.1-mini";

    public List<Message> messages;

    public ChatRequest(String prompt) {
        this.messages = List.of(new Message("user", prompt));
    }

    static class Message {
        public String role;
        public String content;

        public Message(String role, String content) {
            this.role = role;
            this.content = content;
        }
    }
}