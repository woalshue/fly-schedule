package com.nhnacademy.springaiflyschedulepractice.config;

import com.nhnacademy.springaiflyschedulepractice.tool.CalculatorTool;
import com.nhnacademy.springaiflyschedulepractice.tool.DateTimeTool;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.util.List;

@Configuration
@Slf4j
public class ChatClientConfig {

    @Bean
    @Primary
    public ChatClient ollamaChatClient(@Qualifier("ollamaChatModel") ChatModel ollamaChatModel,
                                       List<Object> tools) {

        return ChatClient.builder(ollamaChatModel)
                .defaultTools(tools.toArray())
                .build();
    }

    @Bean
    public ChatClient geminiChatClient(@Qualifier("googleGenAiChatModel") ChatModel geminiChatModel,
                                       List<Object> tools) {

        return ChatClient.builder(geminiChatModel)
                .defaultTools(tools.toArray())
                .build();
    }
}