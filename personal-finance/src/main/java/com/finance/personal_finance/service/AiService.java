package com.finance.personal_finance.service;

import com.finance.personal_finance.model.Transaction;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;

@Service
public class AiService {

    private final WebClient webClient;

    // 🔥 NVIDIA API KEY
    private final String API_KEY = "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";

    public AiService() {
        this.webClient = WebClient.builder()
                .baseUrl("https://integrate.api.nvidia.com/v1")
                .defaultHeader("Authorization", "Bearer " + API_KEY)
                .defaultHeader("Content-Type", "application/json")
                .build();
    }

    public String askAI(String message, List<Transaction> transactions) {

        // 📊 Build transaction context
        StringBuilder context = new StringBuilder("User transactions:\n");

        for (Transaction t : transactions) {
            context.append("Description: ").append(t.getDescription())
                    .append(", Amount: ₹").append(t.getAmount())
                    .append(", Type: ").append(t.getType())
                    .append(", Category: ").append(t.getCategory())
                    .append("\n");
        }

        // 🧠 PROMPT
        String prompt = "You are a financial assistant.\n\n"
                + context
                + "\nUser question: " + message
                + "\n\nExplain clearly which transaction it is and why.";

        try {

            // 🔥 NVIDIA REQUEST FORMAT (Llama-style)
            Map<String, Object> request = Map.of(
                    "model", "meta/llama3-70b-instruct",
                    "messages", List.of(
                            Map.of("role", "user", "content", prompt)
                    ),
                    "temperature", 0.2,
                    "max_tokens", 500
            );

            Map response = webClient.post()
                    .uri("/chat/completions")
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            // 🔥 EXTRACT RESPONSE
            List choices = (List) response.get("choices");
            Map choice = (Map) choices.get(0);
            Map messageMap = (Map) choice.get("message");

            return messageMap.get("content").toString();

        } catch (Exception e) {
            e.printStackTrace();
            return "AI service is currently unavailable. Please try again.";
        }
    }
}