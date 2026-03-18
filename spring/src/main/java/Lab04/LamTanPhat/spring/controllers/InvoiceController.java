package Lab04.LamTanPhat.spring.controllers;

import Lab04.LamTanPhat.spring.entities.Invoice;
import Lab04.LamTanPhat.spring.services.InvoiceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/invoices") // Đổi đường dẫn thành /invoices
@RequiredArgsConstructor
public class InvoiceController {

    private final InvoiceService invoiceService;

    @GetMapping
    public String listInvoices(Principal principal, Model model) {
        if (principal == null) {
            return "redirect:/login";
        }
        String username = principal.getName();
        List<Invoice> invoices = invoiceService.getInvoicesByUser(username);
        model.addAttribute("invoices", invoices);
        return "invoice/list"; // Trả về file list.html trong thư mục invoice
    }

    @GetMapping("/{id}")
    public String invoiceDetail(@PathVariable Long id, Model model) {
        Invoice invoice = invoiceService.getInvoiceById(id);
        if (invoice == null) {
            return "redirect:/invoices";
        }
        model.addAttribute("invoice", invoice);
        return "invoice/detail";
    }
}