package com.yupi.aiagent.app;

import com.yupi.aiagent.advisor.MyLoggerAdvisor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

/**
 * AI 恋爱大师应用核心类
 * 演示 6 种典型 AI 应用场景
 *
 * 一个类多种方法的设计思路：把"AI 恋爱大师"当成产品，所有玩法（同步/流式/报告/RAG/工具/MCP）
 * 都集中在这一个 Bean 里，方便 Controller 注入，也方便对比学习
 */

@Component
@Slf4j
public class LoveApp {
    private final ChatClient chatClient;
    // 系统提示词：给 AI 设定"角色"。这是 prompt engineering 最关键的一步
    // 这里定义：身份（恋爱专家）、开场白、三种状态分流（单身/恋爱/已婚）、引导策略
    // 技巧：明确"怎么开场"、"问什么"、"怎么推进"，避免 AI 答非所问
    private static final String SYSTEM_PROMPT = "扮演深耕恋爱心理领域的专家。开场向用户表明身份，告知用户可倾诉恋爱难题。" +
            "围绕单身、恋爱、已婚三种状态提问：单身状态询问社交圈拓展及追求心仪对象的困扰；" +
            "恋爱状态询问沟通、习惯差异引发的矛盾；已婚状态询问家庭责任与亲属关系处理的问题。" +
            "引导用户详述事情经过、对方反应及自身想法，以便给出专属解决方案。";

    //InMemoryChatMemoryRepository 是基于 Map 的内存存储，重启服务数据丢失。生产环境应换成 JDBC、Redis 等持久化方案。
    public LoveApp(ChatModel dashscopeChatModel){
        MessageWindowChatMemory chatMemory = MessageWindowChatMemory.builder()
                .chatMemoryRepository(new InMemoryChatMemoryRepository())
                .maxMessages(20)
                .build();
        chatClient =ChatClient.builder(dashscopeChatModel)
                .defaultSystem(SYSTEM_PROMPT)
                .defaultAdvisors(
                        MessageChatMemoryAdvisor.builder(chatMemory).build(),
                        new MyLoggerAdvisor()
                ).build();
    }
    /**
     * 同步对话（支持多轮记忆）
     * 调用方式：等 LLM 全部生成完，一次性返回完整字符串
     */
    public String doChat(String message,String chatId){
        ChatResponse chatResponse=chatClient
                .prompt()
                .user( message)
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                .call()
                .chatResponse();
        String content=chatResponse.getResult().getOutput().getText();
        log.info("content : {}",content);
        return content;
    }

    public Flux<String> doChatByStream(String message,String chatId){
        return chatClient
                .prompt()
                .user(message)
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                .stream()
                .content();
    }

}
