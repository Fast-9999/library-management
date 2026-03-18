package Lab04.LamTanPhat.spring.repositories;

import Lab04.LamTanPhat.spring.entities.Role;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Role findByName(String name);
}