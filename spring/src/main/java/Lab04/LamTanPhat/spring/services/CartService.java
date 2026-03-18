package Lab04.LamTanPhat.spring.services;

import Lab04.LamTanPhat.spring.daos.Cart;
import Lab04.LamTanPhat.spring.daos.Item;
import Lab04.LamTanPhat.spring.entities.Invoice;
import Lab04.LamTanPhat.spring.entities.InvoiceDetail;
import Lab04.LamTanPhat.spring.repositories.IBookRepository;
import Lab04.LamTanPhat.spring.repositories.IInvoiceDetailRepository;
import Lab04.LamTanPhat.spring.repositories.IInvoiceRepository;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(isolation = Isolation.SERIALIZABLE, rollbackFor = {Exception.class, Throwable.class})
public class CartService {
    private static final String CART_SESSION_KEY = "cart";
    private final IInvoiceRepository invoiceRepository;
    private final IInvoiceDetailRepository invoiceDetailRepository;
    private final IBookRepository bookRepository;

    public Cart getCart(HttpSession session) {
        return Optional.ofNullable((Cart) session.getAttribute(CART_SESSION_KEY))
                .orElseGet(() -> {
                    Cart cart = new Cart();
                    session.setAttribute(CART_SESSION_KEY, cart);
                    return cart;
                });
    }

    public void updateCart(HttpSession session, Cart cart) {
        session.setAttribute(CART_SESSION_KEY, cart);
    }

    public void removeCart(HttpSession session) {
        session.removeAttribute(CART_SESSION_KEY);
    }

    public int getSumQuantity(HttpSession session) {
        return getCart(session).getCartItems().stream().mapToInt(Item::getQuantity).sum();
    }

    public double getSumPrice(HttpSession session) {
        return getCart(session).getCartItems().stream().mapToDouble(item -> item.getPrice() * item.getQuantity()).sum();
    }

    // Hàm mới: Lưu giỏ hàng vào CSDL
    public void saveCart(HttpSession session) {
        var cart = getCart(session);
        if (cart.getCartItems().isEmpty()) return; // Không lưu nếu giỏ rỗng

        var invoice = new Invoice();
        invoice.setInvoiceDate(new Date());
        invoice.setTotalPrice(getSumPrice(session));
        invoiceRepository.save(invoice);

        cart.getCartItems().forEach(item -> {
            var items = new InvoiceDetail();
            items.setInvoice(invoice);
            items.setQuantity(item.getQuantity());
            items.setPrice(item.getPrice());
            items.setBook(bookRepository.findById(item.getBookId()).orElse(null));
            invoiceDetailRepository.save(items);
        });

        // Xóa giỏ hàng sau khi lưu thành công
        removeCart(session);
    }
}