package Lab04.LamTanPhat.spring.entities;

import com.fasterxml.jackson.annotation.JsonIgnore; // 1. Import thư viện Jackson
import jakarta.persistence.*;
import lombok.*;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@ToString
@RequiredArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "category")
public class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "name", length = 50, nullable = false)
    private String name;

    @OneToMany(mappedBy = "category", cascade = CascadeType.ALL)
    @ToString.Exclude // Chặn vòng lặp khi in Log (Java)
    @JsonIgnore       // 👈 2. QUAN TRỌNG: Chặn vòng lặp khi chuyển thành JSON (API/WebSocket)
    private List<Book> books = new ArrayList<>();
}