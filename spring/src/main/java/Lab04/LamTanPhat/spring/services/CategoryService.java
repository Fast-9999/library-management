package Lab04.LamTanPhat.spring.services;

import Lab04.LamTanPhat.spring.entities.Category;
import Lab04.LamTanPhat.spring.repositories.ICategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final ICategoryRepository categoryRepository;

    // Lấy tất cả danh mục từ DB
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }
}