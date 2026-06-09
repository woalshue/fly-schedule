package com.nhnacademy.springaiflyschedulepractice.config;

import com.nhnacademy.springaiflyschedulepractice.tool.CalculatorTool;
import com.nhnacademy.springaiflyschedulepractice.tool.DateTimeTool;
import com.nhnacademy.springaiflyschedulepractice.tool.FlightSearchTool;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
@Slf4j
public class ChatClientConfig {

    @Bean
    @Primary
    public ChatClient ollamaChatClient(@Qualifier("ollamaChatModel") ChatModel ollamaChatModel,
                                       CalculatorTool calculatorTool,
                                       DateTimeTool dateTimeTool,
                                       FlightSearchTool flightSearchTool) {

        return ChatClient.builder(ollamaChatModel)
                .defaultTools(calculatorTool, dateTimeTool, flightSearchTool)
                .build();
    }

    @Bean
    public ChatClient geminiChatClient(@Qualifier("googleGenAiChatModel") ChatModel geminiChatModel,
                                       CalculatorTool calculatorTool,
                                       DateTimeTool dateTimeTool,
                                       FlightSearchTool flightSearchTool) {

        return ChatClient.builder(geminiChatModel)
                .defaultTools(calculatorTool, dateTimeTool, flightSearchTool)
                .build();
    }
}