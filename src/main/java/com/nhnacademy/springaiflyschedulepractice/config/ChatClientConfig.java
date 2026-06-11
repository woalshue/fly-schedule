package com.nhnacademy.springaiflyschedulepractice.config;

import com.nhnacademy.springaiflyschedulepractice.tool.CalculatorTool;
import com.nhnacademy.springaiflyschedulepractice.tool.DateTimeTool;
import com.nhnacademy.springaiflyschedulepractice.tool.flight.*;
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
                                       AirlineInfoTool airlineInfoTool,
                                       TimeFilterTool timeFilterTool,
                                       PriceFilterTool priceFilterTool,
                                       GroupingTool groupingTool) {

        return ChatClient.builder(ollamaChatModel)
                .defaultTools(calculatorTool, dateTimeTool, flightSearchTool, airportInfoTool,
                        airlineInfoTool, timeFilterTool, priceFilterTool, groupingTool)
                .build();
    }

    @Bean
    public ChatClient geminiChatClient(@Qualifier("googleGenAiChatModel") ChatModel geminiChatModel,
                                       CalculatorTool calculatorTool,
                                       DateTimeTool dateTimeTool,
                                       FlightSearchTool flightSearchTool,
                                       AirportInfoTool airportInfoTool,
                                       AirlineInfoTool airlineInfoTool,
                                       TimeFilterTool timeFilterTool,
                                       PriceFilterTool priceFilterTool,
                                       GroupingTool groupingTool) {

        return ChatClient.builder(geminiChatModel)
                .defaultTools(calculatorTool, dateTimeTool, flightSearchTool, airportInfoTool,
                        airlineInfoTool, timeFilterTool, priceFilterTool, groupingTool)
                .build();
    }
}