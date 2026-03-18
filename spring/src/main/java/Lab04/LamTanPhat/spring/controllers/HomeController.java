package Lab04.LamTanPhat.spring.controllers;

import Lab04.LamTanPhat.spring.services.BookService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/")
@RequiredArgsConstructor // 👇 Tự động tạo Constructor để tiêm Dependency
public class HomeController {

    private final BookService bookService;

    @GetMapping
    public String home(Model model) {
        // 👇 Lấy 4 cuốn sách (Page 0, Size 4) để hiển thị section "Sách Mới"
        model.addAttribute("books", bookService.getAllBooks(0, 4, "id"));
        return "home/index";
    }

    @GetMapping("/chat")
    public String chatPage() {
        return "chat";
    }
}