package Lab04.LamTanPhat.spring.repositories;

import Lab04.LamTanPhat.spring.entities.Book;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface IBookRepository extends PagingAndSortingRepository<Book, Long>, JpaRepository<Book, Long> {

    // 1. Hàm tìm kiếm sách theo từ khóa (Title, Author, hoặc Category Name)
    @Query("""
        SELECT b FROM Book b
        WHERE b.title LIKE %?1%
        OR b.author LIKE %?1%
        OR b.category.name LIKE %?1%
        """)
    List<Book> searchBook(String keyword);

    // 2. Hàm lấy tất cả sách có phân trang (Giữ nguyên)
    default List<Book> findAllBooks(Integer pageNo, Integer pageSize, String sortBy) {
        return findAll(PageRequest.of(pageNo, pageSize, Sort.by(sortBy))).getContent();
    }

    // 👇 3. MỚI THÊM: Tìm 4 cuốn sách cùng thể loại nhưng trừ cuốn hiện tại ra
    // Spring Data JPA sẽ tự động tạo câu SQL dựa trên tên hàm này
    List<Book> findTop4ByCategory_IdAndIdNot(Long categoryId, Long bookId);
}