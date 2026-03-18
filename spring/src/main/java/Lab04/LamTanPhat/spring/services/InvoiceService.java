package Lab04.LamTanPhat.spring.services;

import Lab04.LamTanPhat.spring.entities.Invoice;
import Lab04.LamTanPhat.spring.entities.User;
import Lab04.LamTanPhat.spring.repositories.IInvoiceRepository;
import Lab04.LamTanPhat.spring.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class InvoiceService {

    // 👇 Inject đúng cái Repository "Invoice" của ní
    private final IInvoiceRepository invoiceRepository;
    private final UserRepository userRepository;

    public List<Invoice> getInvoicesByUser(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return invoiceRepository.findByUserId(user.getId());
    }

    public Invoice getInvoiceById(Long id) {
        return invoiceRepository.findById(id).orElse(null);
    }
}