package com.example.BTT4.Config;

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

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(); // Mã hóa mật khẩu an toàn
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/cart/checkout").authenticated() // CHỈ bắt buộc đăng nhập khi bấm Thanh Toán
                        .anyRequest().permitAll() // Xem sản phẩm, giỏ hàng, đăng ký... thoải mái
                )
                .formLogin(form -> form
                        .loginPage("/login") // Trỏ tới trang đăng nhập tự làm
                        .defaultSuccessUrl("/cart", true) // Đăng nhập xong tự động về lại giỏ hàng để mua tiếp
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutSuccessUrl("/products")
                        .permitAll()
                )
                .csrf(csrf -> csrf.disable()); // Tạm tắt CSRF để submit form không bị lỗi (tùy chọn trong lúc học)

        return http.build();
    }
}