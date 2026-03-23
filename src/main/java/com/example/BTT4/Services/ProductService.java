package com.example.BTT4.Services;

import com.example.BTT4.Models.Product;
import com.example.BTT4.Repositories.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ProductService {
    @Autowired
    private ProductRepository productRepository;

    public List<Product> getAllProducts() { return productRepository.findAll(); }
    public Product getProductById(Integer id) { return productRepository.findById(id).orElse(null); }
    public void saveProduct(Product product) { productRepository.save(product); }
    public void deleteProduct(Integer id) { productRepository.deleteById(id); }

    // HÀM MỚI CHO CÂU 1, 2, 3, 4
    public Page<Product> getProductsWithFilterAndPaginate(String keyword, Integer categoryId, int pageNo, String sortDir) {
        // Quy định 5 sản phẩm / trang
        int pageSize = 5;

        // Sắp xếp theo giá (price)
        Sort sort = sortDir.equalsIgnoreCase("asc") ? Sort.by("price").ascending() : Sort.by("price").descending();
        Pageable pageable = PageRequest.of(pageNo - 1, pageSize, sort);

        if (keyword != null && !keyword.isEmpty() && categoryId != null) {
            return productRepository.findByNameContainingIgnoreCaseAndCategoryId(keyword, categoryId, pageable);
        } else if (keyword != null && !keyword.isEmpty()) {
            return productRepository.findByNameContainingIgnoreCase(keyword, pageable);
        } else if (categoryId != null) {
            return productRepository.findByCategoryId(categoryId, pageable);
        }

        return productRepository.findAll(pageable);
    }
}