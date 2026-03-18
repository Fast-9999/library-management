package Lab04.LamTanPhat.spring.controllers;

import Lab04.LamTanPhat.spring.daos.Cart;
import Lab04.LamTanPhat.spring.daos.Item;
import Lab04.LamTanPhat.spring.entities.Book;
import Lab04.LamTanPhat.spring.entities.Invoice;
import Lab04.LamTanPhat.spring.entities.InvoiceDetail;
import Lab04.LamTanPhat.spring.entities.User;
import Lab04.LamTanPhat.spring.repositories.IInvoiceRepository;
import Lab04.LamTanPhat.spring.services.BookService;
import Lab04.LamTanPhat.spring.services.CartService;
import Lab04.LamTanPhat.spring.services.UserService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable; // Nhớ import cái này
import org.springframework.web.bind.annotation.RequestMapping;

import java.security.Principal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Controller
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;
    private final BookService bookService;
    private final UserService userService;
    private final IInvoiceRepository invoiceRepository;

    @GetMapping
    public String showCart(HttpSession session, Model model) {
        model.addAttribute("cart", cartService.getCart(session));
        model.addAttribute("totalPrice", cartService.getSumPrice(session));
        model.addAttribute("totalQuantity", cartService.getSumQuantity(session));
        return "book/cart";
    }

    // 👇 1. MỚI THÊM: Hàm xử lý Xóa từng món
    @GetMapping("/removeFromCart/{id}")
    public String removeFromCart(HttpSession session, @PathVariable Long id) {
        var cart = cartService.getCart(session);
        cart.removeItems(id);
        return "redirect:/cart";
    }

    // 👇 2. MỚI THÊM: Hàm xử lý Xóa tất cả (Clear Cart)
    @GetMapping("/clearCart")
    public String clearCart(HttpSession session) {
        cartService.removeCart(session);
        return "redirect:/cart";
    }

    @GetMapping("/checkout")
    public String checkout(HttpSession session, Principal principal) {
        Cart cart = cartService.getCart(session);
        if (cart.getCartItems().isEmpty()) {
            return "redirect:/cart";
        }

        Invoice invoice = new Invoice();
        invoice.setInvoiceDate(new Date());
        invoice.setTotalPrice(cartService.getSumPrice(session));

        if (principal != null) {
            String username = principal.getName();
            User user = userService.getAllUsers().stream()
                    .filter(u -> u.getUsername().equals(username))
                    .findFirst().orElse(null);
            invoice.setUser(user);
        }

        List<InvoiceDetail> details = new ArrayList<>();
        for (Item item : cart.getCartItems()) {
            InvoiceDetail detail = new InvoiceDetail();
            detail.setInvoice(invoice);
            detail.setQuantity(item.getQuantity());
            detail.setPrice(item.getPrice());

            Book book = bookService.getBookById(item.getBookId()).orElse(null);
            detail.setBook(book);

            details.add(detail);
        }

        invoice.setInvoiceDetails(details);
        invoiceRepository.save(invoice);
        cartService.removeCart(session);
        return "redirect:/books";
    }
}