package com.yupi.aiagent.controller;


import com.yupi.aiagent.app.LoveApp;
import jakarta.annotation.Resource;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/ai")
public class AiController {
    @Resource
    private LoveApp loveApp;
    /**
     * 同步调用 AI 恋爱大师
     * 完整 URL：http://localhost:8123/api/ai/love_app/chat/sync?message=xxx&chatId=xxx
     * 用 @GetMapping 默认接受 query string 参数（因为方法参数没加 @RequestParam，会自动按名匹配）
     */
    @GetMapping("/love_app/chat/sync")
    public String doChatWithLoveApp(String message, String chatId) {
        return loveApp.doChat(message, chatId);
    }


    /**
     * SSE 流式调用 AI 恋爱大师
     * 关键 produces = MediaType.TEXT_EVENT_STREAM_VALUE：
     *   - 表示响应 Content-Type 是 text/event-stream（SSE 协议规定）
     *   - Spring MVC 看到这个值会自动用 Flux 写出 SSE 格式（data: xxx\n\n）
     *   - 前端 EventSource 才能正确解析
     */
    @GetMapping(value = "/love_app/chat/sse", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> doChatWithLoveAppByStream(String message, String chatId) {
        return loveApp.doChatByStream(message, chatId);
    }
}
