package Lab04.LamTanPhat.spring.controllers;

import Lab04.LamTanPhat.spring.entities.User;
import Lab04.LamTanPhat.spring.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    // 1. Hiển thị danh sách người dùng
    @GetMapping
    public String listUsers(Model model) {
        model.addAttribute("users", userService.getAllUsers());
        return "admin/user-list"; // Trả về file user-list.html
    }

    // 2. Hiển thị form sửa người dùng
    @GetMapping("/edit/{id}")
    public String editUserForm(@PathVariable Long id, Model model) {
        User user = userService.getUserById(id);
        if (user != null) {
            model.addAttribute("user", user);
            model.addAttribute("allRoles", userService.getAllRoles()); // Gửi danh sách quyền để chọn
            return "admin/user-edit"; // Trả về file user-edit.html
        }
        return "redirect:/admin/users";
    }

    // 3. Xử lý cập nhật
    @PostMapping("/edit")
    public String updateUser(@ModelAttribute("user") User user) {
        userService.updateUser(user);
        return "redirect:/admin/users";
    }

    // 4. Xóa tài khoản
    @GetMapping("/delete/{id}")
    public String deleteUser(@PathVariable Long id) {
        userService.deleteUserById(id);
        return "redirect:/admin/users";
    }
}