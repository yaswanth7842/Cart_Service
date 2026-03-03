package com.example.demo;


import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Autowired
    private CartService cartService;
    
    

    private Long extractUserId(HttpServletRequest request) {

        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new RuntimeException("Missing or invalid Authorization header");
        }

        String token = authHeader.substring(7);

        return JwtUtil.getUserIdFromToken(token);
    }

    @PostMapping("/add/{productId}")
    public ResponseEntity<String> addToCart(
            @PathVariable Long productId,
            HttpServletRequest request) {

        Long userId = extractUserId(request);

        cartService.addToCart(userId, productId);

        return ResponseEntity.ok("Added to cart");
    }

    @GetMapping("/all")
    public ResponseEntity<List<CartItemResponse>> viewCart(HttpServletRequest request) {

        Long userId = extractUserId(request);

        return ResponseEntity.ok(cartService.getMyCart(userId));
    }
    @DeleteMapping("/remove/{cartItemId}")
    public ResponseEntity<String> removeFromCart(@PathVariable Long cartItemId) {

        cartService.deleteItem(cartItemId);

        return ResponseEntity.ok("Item removed");
    }
    
    @DeleteMapping("/deleteproducts/{productId}")
    public void deleteByProduct(@PathVariable Long productId) {
        cartService.deleteByProductId(productId);
    }
}