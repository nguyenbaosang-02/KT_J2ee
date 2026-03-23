// Repositories/UserRepository.java
package com.example.BTT4.Repositories;

import com.example.BTT4.Models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {
    // Hàm hỗ trợ tìm user theo username để làm chức năng đăng nhập
    User findByUsername(String username);
}