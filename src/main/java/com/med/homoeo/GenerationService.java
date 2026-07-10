package com.med.homoeo;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
@Service
public class GenerationService {
    private final ChatLanguageModel chatModel;
    private final String api_key;

    public GenerationService(@Value("${openai.api.key}") String apiKey) {
        this.api_key=apiKey;
        this.chatModel = (new OpenAiChatModel.OpenAiChatModelBuilder()).apiKey(api_key).build();
    }

    public String generateResponse(String query, String context) {
        String prompt = "Based on the following context, answer the query:\n" + context + "\nQuery: " + query;
        return chatModel.generate(prompt);
    }
}