package com.alexportfolio.controllers;

import com.alexportfolio.service.ContextRetriever;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class Web {

    private final ContextRetriever contextRetriever;
    private final ChatModel chatModel;
    List<Message> messages = new ArrayList(List.of(
            new SystemMessage("""
                You are a Lease agent. You have access to the lease details via getContext tool.
                Always retrieve facts about the lease exclusively by using the tool - do not invent or guess any details.
                The query should contain at least 3 words.
                Maintain honesty and clarity in all your answers.
                """)));

    @GetMapping("context")
    public String getContext(@RequestParam String q){
        return contextRetriever.getContext(q);
    }

    @GetMapping("answers")
    public String enrichPrompt(@RequestParam String q){
        messages.add(new UserMessage(q));
        String response =  ChatClient.create(chatModel)
                .prompt(new Prompt(messages))
                .tools(contextRetriever)
                .call()
                .content();
        messages.add(new AssistantMessage(response));
        return response;
    }
}
