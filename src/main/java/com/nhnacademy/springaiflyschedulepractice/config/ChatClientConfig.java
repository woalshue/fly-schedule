package com.nhnacademy.springaiflyschedulepractice.config;

import com.nhnacademy.springaiflyschedulepractice.tool.CalculatorTool;
import com.nhnacademy.springaiflyschedulepractice.tool.DateTimeTool;
import com.nhnacademy.springaiflyschedulepractice.tool.flight.AirlineInfoTool;
import com.nhnacademy.springaiflyschedulepractice.tool.flight.AirportInfoTool;
import com.nhnacademy.springaiflyschedulepractice.tool.flight.FlightSearchTool;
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
                                       FlightSearchTool flightSearchTool,
                                       AirportInfoTool airportInfoTool,
                                       AirlineInfoTool airlineInfoTool) {

        return ChatClient.builder(ollamaChatModel)
                .defaultTools(calculatorTool, dateTimeTool, flightSearchTool, airportInfoTool, airlineInfoTool)
                .build();
    }

    @Bean
    public ChatClient geminiChatClient(@Qualifier("googleGenAiChatModel") ChatModel geminiChatModel,
                                       CalculatorTool calculatorTool,
                                       DateTimeTool dateTimeTool,
                                       FlightSearchTool flightSearchTool,
                                       AirportInfoTool airportInfoTool,
                                       AirlineInfoTool airlineInfoTool) {

        return ChatClient.builder(geminiChatModel)
                .defaultTools(calculatorTool, dateTimeTool, flightSearchTool, airportInfoTool, airlineInfoTool)
                .build();
    }

    /**
     * Tool 없는 순수 클라이언트를 별도 Bean으로 (LlmAnalysisService에서 사용 위해) (툴 콜링 X)
     */
    @Bean
    public ChatClient ollamaPureChatClient(@Qualifier("ollamaChatModel") ChatModel ollamaChatModel) {

        return ChatClient.builder(ollamaChatModel)
                .build();
    }

    @Bean
    public ChatClient geminiPureChatClient(@Qualifier("googleGenAiChatModel") ChatModel geminiChatModel) {

        return ChatClient.builder(geminiChatModel)
                .build();
    }
}