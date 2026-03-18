package Lab04.LamTanPhat.spring;

import Lab04.LamTanPhat.spring.services.CustomOAuth2UserService;
import Lab04.LamTanPhat.spring.services.CustomUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private CustomOAuth2UserService customOAuth2UserService;

    @Autowired
    private CustomUserDetailsService customUserDetailsService;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        // 1. Cho phép truy cập tự do các trang này
                        // 👇 QUAN TRỌNG: Đã thêm "/images/**" để hiển thị ảnh bìa sách
                        .requestMatchers("/", "/register", "/login", "/css/**", "/js/**", "/images/**", "/error", "/403").permitAll()

                        // 👇 THÊM CẤU HÌNH API Ở ĐÂY (Cho phép truy cập tự do để test) 👇
                        .requestMatchers("/api/**").permitAll()

                        // 2. Chỉ ADMIN mới được Thêm/Sửa/Xóa sách
                        .requestMatchers("/books/add", "/books/edit/**", "/books/delete/**", "/admin/**").hasAuthority("ADMIN")

                        // 3. Các trang còn lại (như xem danh sách sách) chỉ cần đăng nhập là được
                        .requestMatchers("/books").authenticated()
                        .anyRequest().authenticated()
                )
                .formLogin(login -> login
                        .loginPage("/login")
                        .loginProcessingUrl("/perform_login")
                        .defaultSuccessUrl("/", true)
                        .failureUrl("/login?error=true")
                        .permitAll()
                )
                .oauth2Login(oauth2 -> oauth2
                        .loginPage("/login")
                        .defaultSuccessUrl("/", true)
                        .userInfoEndpoint(userInfo -> userInfo
                                .userService(customOAuth2UserService)
                        )
                )
                .rememberMe(rememberMe -> rememberMe
                        .key("hutech")
                        .rememberMeParameter("remember-me")
                        .tokenValiditySeconds(86400 * 7)
                        .userDetailsService(customUserDetailsService)
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout=true")
                        .permitAll()
                )
                // 4. XỬ LÝ LỖI TRUY CẬP BỊ TỪ CHỐI (403)
                .exceptionHandling(exception -> exception
                        .accessDeniedPage("/403")
                );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}