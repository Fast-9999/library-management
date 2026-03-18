package Lab04.LamTanPhat.spring.repositories;

import Lab04.LamTanPhat.spring.entities.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query; // Nhớ import cái này
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface IInvoiceRepository extends JpaRepository<Invoice, Long> {
    List<Invoice> findByUserId(Long userId);

    // 👇 MỚI THÊM: Tính tổng doanh thu
    @Query("SELECT SUM(i.totalPrice) FROM Invoice i")
    Double sumTotalRevenue();
}