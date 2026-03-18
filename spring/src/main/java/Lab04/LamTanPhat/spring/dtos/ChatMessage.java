package Lab04.LamTanPhat.spring.dtos;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ChatMessage {
    private String sender;   // Tên người gửi
    private String content;  // Nội dung tin nhắn
}