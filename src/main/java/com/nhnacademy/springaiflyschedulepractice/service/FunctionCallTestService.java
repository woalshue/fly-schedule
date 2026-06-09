package com.nhnacademy.springaiflyschedulepractice.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
public class FunctionCallTestService {

    private final ChatClient chatClient;

    public FunctionCallTestService(@Qualifier("geminiChatClient") ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    public String testFunctionCalling(String question) {

        return this.chatClient.prompt()
                .user(question)
                .call()
                .content();
    }
}