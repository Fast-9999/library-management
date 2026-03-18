package Lab04.LamTanPhat.spring.services;

import Lab04.LamTanPhat.spring.entities.Role;
import Lab04.LamTanPhat.spring.entities.User;
import Lab04.LamTanPhat.spring.repositories.RoleRepository;
import Lab04.LamTanPhat.spring.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    // Lấy tất cả người dùng
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // Lấy tất cả các quyền (Roles)
    public List<Role> getAllRoles() {
        return roleRepository.findAll();
    }

    // Lấy user theo ID
    public User getUserById(Long id) {
        return userRepository.findById(id).orElse(null);
    }

    // Lưu thay đổi user
    public void updateUser(User user) {
        User existingUser = getUserById(user.getId());
        if (existingUser != null) {
            // 👇 Cập nhật các trường có thật trong DB
            existingUser.setFullName(user.getFullName());
            existingUser.setEmail(user.getEmail());
            // Đã xóa dòng setPhone gây lỗi

            // Cập nhật quyền (Roles)
            existingUser.setRoles(user.getRoles());

            userRepository.save(existingUser);
        }
    }

    // Xóa user
    public void deleteUserById(Long id) {
        userRepository.deleteById(id);
    }
}