package com.med.homoeo;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.openai.OpenAiEmbeddingModel;
import java.util.List;
@Service
public class EmbeddingService {

    private final EmbeddingModel embeddingModel;
    private final String api_key;
    public EmbeddingService(@Value("${openai.api.key}") String apiKey) {
        this.api_key=apiKey;
        this.embeddingModel =(new OpenAiEmbeddingModel.OpenAiEmbeddingModelBuilder()).apiKey(api_key).build();
    }
    public float[] getEmbedding(String text) {
        List<Float> embeddingList = embeddingModel.embed(text).content().vectorAsList();
        Float[] data = embeddingList.stream().toArray(Float[]::new);
        float[] primData = new float[data.length];

        for(int x = 0; x < data.length; x ++) {
            primData[x] = data[x].floatValue();
        }

        return primData;

    }
}