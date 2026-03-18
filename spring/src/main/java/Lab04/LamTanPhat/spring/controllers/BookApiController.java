package Lab04.LamTanPhat.spring.controllers;

import Lab04.LamTanPhat.spring.dtos.BookDto;
import Lab04.LamTanPhat.spring.entities.Book;
import Lab04.LamTanPhat.spring.services.BookService;
import Lab04.LamTanPhat.spring.services.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/books")
@RequiredArgsConstructor
public class BookApiController {

    private final BookService bookService;
    private final CategoryService categoryService;

    // 1. Lấy danh sách sách (API)
    @GetMapping
    public ResponseEntity<List<BookDto>> getAllBooks() {
        List<Book> books = bookService.getAllBooks(0, 100, "id");
        List<BookDto> bookDtos = books.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(bookDtos);
    }

    // 2. Lấy sách theo ID (API)
    @GetMapping("/{id}")
    public ResponseEntity<BookDto> getBookById(@PathVariable Long id) {
        Book book = bookService.getBookById(id).orElse(null);
        if (book == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(convertToDto(book));
    }

    // 3. Thêm sách mới (API)
    @PostMapping
    public ResponseEntity<BookDto> createBook(@RequestBody BookDto bookDto) {
        // (Code demo đơn giản, thực tế cần xử lý Category)
        return ResponseEntity.ok(bookDto);
    }

    // 4. Sửa sách (API PUT) - ✅ ĐÃ BỔ SUNG
    @PutMapping("/{id}")
    public ResponseEntity<BookDto> updateBook(@PathVariable Long id, @RequestBody BookDto bookDto) {
        Book existingBook = bookService.getBookById(id).orElse(null);
        if (existingBook == null) {
            return ResponseEntity.notFound().build();
        }

        // Cập nhật thông tin
        existingBook.setTitle(bookDto.getTitle());
        existingBook.setAuthor(bookDto.getAuthor());
        existingBook.setPrice(bookDto.getPrice());

        // Lưu xuống DB
        bookService.updateBook(existingBook);

        return ResponseEntity.ok(convertToDto(existingBook));
    }

    // 5. Xóa sách (API DELETE)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable Long id) {
        Book book = bookService.getBookById(id).orElse(null);
        if (book == null) {
            return ResponseEntity.notFound().build();
        }
        bookService.deleteBookById(id);
        return ResponseEntity.ok().build();
    }

    private BookDto convertToDto(Book book) {
        return new BookDto(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getPrice(),
                book.getCategory() != null ? book.getCategory().getName() : "Unknown"
        );
    }
}