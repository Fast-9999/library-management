package Lab04.LamTanPhat.spring.controllers;

import Lab04.LamTanPhat.spring.entities.User;
import Lab04.LamTanPhat.spring.entities.Role; // Nhớ import Role
import Lab04.LamTanPhat.spring.repositories.UserRepository;
import Lab04.LamTanPhat.spring.repositories.RoleRepository; // Nhớ import RoleRepository
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet; // Import HashSet
import java.util.Set; // Import Set

@Controller
public class AuthController {

    @Autowired private UserRepository userRepository;
    @Autowired private RoleRepository roleRepository; // Inject thêm cái này để tìm Role
    @Autowired private PasswordEncoder passwordEncoder;

    @GetMapping("/login")
    public String login() { return "login"; }

    @GetMapping("/register")
    public String register(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    @PostMapping("/register")
    public String processRegister(@Valid @ModelAttribute("user") User user,
                                  BindingResult bindingResult,
                                  Model model) {

        if (bindingResult.hasErrors()) {
            return "register";
        }

        // Kiểm tra trùng Username
        if(userRepository.findByUsername(user.getUsername()).isPresent()){
            bindingResult.rejectValue("username", "error.user", "Tên đăng nhập đã tồn tại");
            return "register";
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setProvider(User.Provider.LOCAL);

        // Gán Role mặc định là "USER"
        Role userRole = roleRepository.findByName("USER");
        if (userRole != null) {
            Set<Role> roles = new HashSet<>();
            roles.add(userRole);
            user.setRoles(roles);
        }

        userRepository.save(user);
        return "redirect:/login";
    }

    // 👇 ĐOẠN CODE MỚI THÊM VÀO ĐÂY 👇
    // Ý nghĩa: Khi hệ thống gọi /403, hãy mở file templates/error/403.html lên
    @GetMapping("/403")
    public String error403() {
        return "error/403";
    }
}