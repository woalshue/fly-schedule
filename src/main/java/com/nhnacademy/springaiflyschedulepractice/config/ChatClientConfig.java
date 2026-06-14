package com.nhnacademy.springaiflyschedulepractice.config;

import com.nhnacademy.springaiflyschedulepractice.tool.CalculatorTool;
import com.nhnacademy.springaiflyschedulepractice.tool.DateTimeTool;
import com.nhnacademy.springaiflyschedulepractice.tool.AirlineInfoTool;
import com.nhnacademy.springaiflyschedulepractice.tool.AirportInfoTool;
import com.nhnacademy.springaiflyschedulepractice.tool.FlightSearchTool;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
@Slf4j
@RequiredArgsConstructor
public class ChatClientConfig {

    private final CalculatorTool calculatorTool;
    private final DateTimeTool dateTimeTool;
    private final FlightSearchTool flightSearchTool;
    private final AirportInfoTool airportInfoTool;
    private final AirlineInfoTool airlineInfoTool;

    /**
     * ChatMemory Bean 생성
     * InMemoryChatMemoryRepository: 대화 내용을 메모리(Map)에 저장하는 저장소
     * MessageWindowChatMemory: 최근 20개 메시지만 유지하는 윈도우 방식
     * 서버 재시작하면 날라감
     */
    @Bean
    public ChatMemory chatMemory() {

        return MessageWindowChatMemory.builder()
                .chatMemoryRepository(new InMemoryChatMemoryRepository())
                .maxMessages(20) // 최근 20개 메시지 유지
                .build();
    }

    @Bean
    @Primary
    public ChatClient ollamaChatClient(@Qualifier("ollamaChatModel") ChatModel ollamaChatModel,
                                       ChatMemory chatMemory) {

        return this.buildChatClient(ollamaChatModel, chatMemory);
    }

    @Bean
    public ChatClient geminiChatClient(@Qualifier("googleGenAiChatModel") ChatModel geminiChatModel,
                                       ChatMemory chatMemory) {

        return this.buildChatClient(geminiChatModel, chatMemory);
    }

    /**
     * Tool 없는 순수 클라이언트를 별도 Bean으로 (LlmAnalysisService에서 사용 위해) (Tool Calling X)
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

    /**
     * 공통 로직 헬퍼
     */
    private ChatClient buildChatClient(ChatModel chatModel, ChatMemory chatMemory) {

        return ChatClient.builder(chatModel)
                .defaultTools(calculatorTool, dateTimeTool, flightSearchTool, airportInfoTool, airlineInfoTool)
                .defaultAdvisors(
                        /**
                         * MessageChatMemoryAdvisor를 ChatClient에 Advisor로 등록
                         * Advisor는 LLM 호출 전후에 끼어드는 인터셉터 같은 것
                         * 요청 전: 이전 대화 기록을 프롬프트에 자동으로 추가
                         * 요청 후: 새 메시지를 메모리에 자동으로 저장
                         */
                        MessageChatMemoryAdvisor
                                .builder(chatMemory)
                                .build(),
                        new SimpleLoggerAdvisor()
                )
                .build();
    }
}