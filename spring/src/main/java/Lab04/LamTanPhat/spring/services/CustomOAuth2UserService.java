package Lab04.LamTanPhat.spring.services;

import Lab04.LamTanPhat.spring.entities.Role; // 1. Import Role
import Lab04.LamTanPhat.spring.entities.User;
import Lab04.LamTanPhat.spring.repositories.RoleRepository; // 2. Import RoleRepository
import Lab04.LamTanPhat.spring.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository; // 3. Inject thêm RoleRepository để tìm quyền

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oauth2User = super.loadUser(userRequest);
        String email = oauth2User.getAttribute("email");
        String name = oauth2User.getAttribute("name");

        userRepository.findByEmail(email).ifPresentOrElse(
                user -> {
                    user.setFullName(name);
                    userRepository.save(user);
                },
                () -> {
                    User newUser = new User();
                    newUser.setEmail(email);
                    newUser.setUsername(email);
                    newUser.setFullName(name);
                    newUser.setPassword("");
                    newUser.setProvider(User.Provider.GOOGLE);

                    // 👇 4. SỬA LỖI Ở ĐÂY: Gán quyền theo kiểu mới (Set<Role>)
                    Set<Role> roles = new HashSet<>();
                    Role userRole = roleRepository.findByName("USER"); // Tìm role USER trong DB

                    // Kiểm tra cho chắc chắn (dù DatabaseInitializer đã tạo rồi)
                    if (userRole != null) {
                        roles.add(userRole);
                    }

                    newUser.setRoles(roles); // Dùng setRoles thay vì setRole

                    userRepository.save(newUser);
                }
        );

        return oauth2User;
    }
}