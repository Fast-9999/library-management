package Lab04.LamTanPhat.spring.controllers;

import Lab04.LamTanPhat.spring.daos.Item;
import Lab04.LamTanPhat.spring.entities.Book;
import Lab04.LamTanPhat.spring.services.BookService;
import Lab04.LamTanPhat.spring.services.CartService;
import Lab04.LamTanPhat.spring.services.CategoryService;
import Lab04.LamTanPhat.spring.services.StorageService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collections; // Import thêm để xử lý list rỗng

@Controller
@RequestMapping("/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;
    private final CartService cartService;
    private final CategoryService categoryService;
    private final SimpMessagingTemplate messagingTemplate;
    private final StorageService storageService;

    // 1. Hiển thị danh sách sách (có phân trang)
    @GetMapping
    public String showAllBooks(Model model,
                               @RequestParam(defaultValue = "0") Integer pageNo,
                               @RequestParam(defaultValue = "20") Integer pageSize,
                               @RequestParam(defaultValue = "id") String sortBy) {
        model.addAttribute("books", bookService.getAllBooks(pageNo, pageSize, sortBy));
        model.addAttribute("currentPage", pageNo);
        model.addAttribute("totalPages", bookService.getAllBooks(pageNo, pageSize, sortBy).size() / pageSize);
        return "book/list";
    }

    // 2. Chức năng Tìm kiếm
    @GetMapping("/search")
    public String searchBook(@RequestParam("keyword") String keyword, Model model) {
        model.addAttribute("books", bookService.searchBook(keyword));
        return "book/list";
    }

    // 👇 3. XEM CHI TIẾT SÁCH (ĐÃ CẬP NHẬT TÍNH NĂNG GỢI Ý)
    @GetMapping("/{id}")
    public String getBookDetail(@PathVariable Long id, Model model) {
        // Lấy sách hiện tại
        Book book = bookService.getBookById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid book Id:" + id));
        model.addAttribute("book", book);

        // 👇 Logic Gợi ý: Lấy sách cùng thể loại, trừ cuốn đang xem
        if (book.getCategory() != null) {
            model.addAttribute("relatedBooks", bookService.getRelatedBooks(book.getCategory().getId(), id));
        } else {
            model.addAttribute("relatedBooks", Collections.emptyList());
        }

        return "book/detail";
    }

    // 4. GET: Hiển thị form thêm sách
    @GetMapping("/add")
    public String addBookForm(Model model) {
        model.addAttribute("book", new Book());
        model.addAttribute("categories", categoryService.getAllCategories());
        return "book/add";
    }

    // 5. POST: Xử lý lưu sách mới
    @PostMapping("/add")
    public String addBook(@Valid @ModelAttribute("book") Book book,
                          BindingResult result,
                          Model model,
                          @RequestParam("imageFile") MultipartFile imageFile) {
        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.getAllCategories());
            return "book/add";
        }

        if (!imageFile.isEmpty()) {
            String fileName = storageService.store(imageFile);
            book.setImage(fileName);
        } else {
            book.setImage("default-book.png");
        }

        bookService.addBook(book);
        messagingTemplate.convertAndSend("/topic/books", book);

        return "redirect:/books";
    }

    // 6. GET: Hiển thị form sửa sách
    @GetMapping("/edit/{id}")
    public String editBookForm(@PathVariable Long id, Model model) {
        Book book = bookService.getBookById(id).orElse(null);
        if (book != null) {
            model.addAttribute("book", book);
            model.addAttribute("categories", categoryService.getAllCategories());
            return "book/edit";
        }
        return "redirect:/books";
    }

    // 7. POST: Xử lý cập nhật sách
    @PostMapping("/edit")
    public String editBook(@Valid @ModelAttribute("book") Book book,
                           BindingResult result,
                           Model model,
                           @RequestParam("imageFile") MultipartFile imageFile) {
        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.getAllCategories());
            return "book/edit";
        }

        Book existingBook = bookService.getBookById(book.getId()).orElse(null);

        if (!imageFile.isEmpty()) {
            String fileName = storageService.store(imageFile);
            book.setImage(fileName);
        } else {
            if (existingBook != null) {
                book.setImage(existingBook.getImage());
            }
        }

        bookService.updateBook(book);
        return "redirect:/books";
    }

    // 8. Xử lý xóa sách
    @GetMapping("/delete/{id}")
    public String deleteBook(@PathVariable Long id) {
        bookService.deleteBookById(id);
        return "redirect:/books";
    }

    // 9. Thêm vào giỏ hàng
    @PostMapping("/add-to-cart")
    public String addToCart(HttpSession session,
                            @RequestParam long id,
                            @RequestParam String name,
                            @RequestParam double price,
                            @RequestParam(defaultValue = "1") int quantity) {
        var cart = cartService.getCart(session);
        cart.addItems(new Item(id, name, price, quantity));
        cartService.updateCart(session, cart);
        return "redirect:/books";
    }
}