package Lab04.LamTanPhat.spring.controllers;

import Lab04.LamTanPhat.spring.dtos.ChatMessage;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

@Controller
public class ChatController {

    // Khi người dùng gửi tin nhắn tới địa chỉ "/app/chat.sendMessage"
    // Hàm này sẽ nhận, xử lý và gửi lại ra kênh chung "/topic/public"
    @MessageMapping("/chat.sendMessage")
    @SendTo("/topic/public")
    public ChatMessage sendMessage(ChatMessage chatMessage) {
        return chatMessage; // Trả về đúng tin nhắn đó cho tất cả mọi người
    }
}