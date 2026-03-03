package com.example.demo;

import jakarta.persistence.*;

@Entity
@Table(name = "cart_items")
public class CartItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long cartId;

    @Column(nullable = false)
    private Long productId;

    private int quantity;

    public Long getId() { return id; }

    public Long getCartId() { return cartId; }

    public Long getProductId() { return productId; }

    public int getQuantity() { return quantity; }

    public void setId(Long id) { this.id = id; }

    public void setCartId(Long cartId) { this.cartId = cartId; }

    public void setProductId(Long productId) { this.productId = productId; }

    public void setQuantity(int quantity) { this.quantity = quantity; }
}