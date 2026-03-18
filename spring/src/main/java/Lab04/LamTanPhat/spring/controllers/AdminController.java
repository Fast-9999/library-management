package Lab04.LamTanPhat.spring.controllers;

import Lab04.LamTanPhat.spring.repositories.IBookRepository;
import Lab04.LamTanPhat.spring.repositories.IInvoiceRepository;
import Lab04.LamTanPhat.spring.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserRepository userRepository;
    private final IBookRepository bookRepository;
    private final IInvoiceRepository invoiceRepository;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        // 1. Đếm số lượng User
        model.addAttribute("userCount", userRepository.count());

        // 2. Đếm số lượng Sách
        model.addAttribute("bookCount", bookRepository.count());

        // 3. Đếm số lượng Hóa đơn
        model.addAttribute("invoiceCount", invoiceRepository.count());

        // 4. Tính tổng doanh thu (nếu chưa có đơn nào thì trả về 0)
        Double revenue = invoiceRepository.sumTotalRevenue();
        model.addAttribute("revenue", revenue != null ? revenue : 0.0);

        return "admin/dashboard"; // Trả về file dashboard.html
    }
}