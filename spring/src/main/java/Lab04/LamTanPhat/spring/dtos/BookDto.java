package Lab04.LamTanPhat.spring.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookDto {
    private Long id;
    private String title;
    private String author;
    private Double price;
    private String categoryName; // Chỉ lấy tên danh mục, không lấy cả object Category
}