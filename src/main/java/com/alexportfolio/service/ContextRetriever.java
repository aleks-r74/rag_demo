package com.alexportfolio.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Log4j2
public class ContextRetriever {
    private final VectorStore vectorStore;

    @Tool(name = "getContext", description = "You can query information about the lease")
    public String getContext(String query){
        log.info("LLM called getContext() with query '{}'", query);
        SearchRequest request = SearchRequest.builder()
                .query(query)
                .topK(2)
                .build();
        List<Document> results = vectorStore.similaritySearch(request);
        return results.stream()
                .map(d-> """
                       === source: %s ===
                       %s
                       """.formatted(d.getMetadata().get("source"),d.getText())
                )
                .collect(Collectors.joining("\n"));
    }

}
