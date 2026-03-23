package com.example.BTT4.Controllers;

import com.example.BTT4.Models.*;
import com.example.BTT4.Repositories.OrderDetailRepository;
import com.example.BTT4.Repositories.OrderRepository;
import com.example.BTT4.Repositories.UserRepository;
import com.example.BTT4.Services.ProductService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Controller
@RequestMapping("/cart")
public class CartController {

    @Autowired
    private ProductService productService;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderDetailRepository orderDetailRepository;
    @Autowired
    private UserRepository userRepository;

    @PostMapping("/add")
    public String addToCart(@RequestParam("productId") Integer productId,
                            @RequestParam("quantity") Integer quantity,
                            HttpSession session) {
        List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");
        if (cart == null) {
            cart = new ArrayList<>();
        }

        boolean exists = false;
        for (CartItem item : cart) {
            if (item.getProduct().getId() == productId) {
                item.setQuantity(item.getQuantity() + quantity);
                exists = true;
                break;
            }
        }

        if (!exists) {
            Product product = productService.getProductById(productId);
            if(product != null) cart.add(new CartItem(product, quantity));
        }

        session.setAttribute("cart", cart);
        return "redirect:/products";
    }

    @GetMapping
    public String viewCart(HttpSession session, Model model) {
        List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");
        if (cart == null) cart = new ArrayList<>();

        long total = 0;
        for (CartItem item : cart) {
            total += item.getProduct().getPrice() * item.getQuantity();
        }

        model.addAttribute("cart", cart);
        model.addAttribute("total", total);
        return "product/cart"; // Trỏ tới file cart.html
    }

    @PostMapping("/checkout")
    public String checkout(HttpSession session, Principal principal) {
        // Lấy danh sách giỏ hàng
        List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");
        if (cart == null || cart.isEmpty()) return "redirect:/cart";

        // Lấy thông tin user đang đăng nhập từ Spring Security Context Holder
        String username = principal.getName();
        User loggedInUser = userRepository.findByUsername(username);

        long total = 0;
        for (CartItem item : cart) total += item.getProduct().getPrice() * item.getQuantity();

        // Lưu Order
        Order order = new Order();
        order.setOrderDate(new Date());
        order.setTotalAmount(total);
        order.setUser(loggedInUser); // Khóa ngoại kết nối với User
        orderRepository.save(order);

        // Lưu OrderDetail
        for (CartItem item : cart) {
            OrderDetail detail = new OrderDetail();
            detail.setOrder(order);
            detail.setProduct(item.getProduct());
            detail.setQuantity(item.getQuantity());
            detail.setPrice(item.getProduct().getPrice());
            orderDetailRepository.save(detail);
        }

        session.removeAttribute("cart");
        return "redirect:/products";
    }
}