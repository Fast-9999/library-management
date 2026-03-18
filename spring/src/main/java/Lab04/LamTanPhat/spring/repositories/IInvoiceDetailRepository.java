package Lab04.LamTanPhat.spring.repositories;

import Lab04.LamTanPhat.spring.entities.InvoiceDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IInvoiceDetailRepository extends JpaRepository<InvoiceDetail, Long> {
}