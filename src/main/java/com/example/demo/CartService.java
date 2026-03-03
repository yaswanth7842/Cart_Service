package com.example.demo;


import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import jakarta.transaction.Transactional;

@Service
public class CartService {

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private RestTemplate restTemplate;

    private static final String PRODUCT_URL =
            "http://PRODUCT-SERVICE/products/id/";


    public void addToCart(Long userId, Long productId) {

        Cart cart = cartRepository.findByUserId(userId)
                .orElseGet(() -> {
                    Cart newCart = new Cart();
                    newCart.setUserId(userId);
                    return cartRepository.save(newCart);
                });

        CartItem cartItem = cartItemRepository
                .findByCartIdAndProductId(cart.getId(), productId)
                .orElse(null);

        if (cartItem != null) {
            cartItem.setQuantity(cartItem.getQuantity() + 1);
        } else {
            cartItem = new CartItem();
            cartItem.setCartId(cart.getId());
            cartItem.setProductId(productId);
            cartItem.setQuantity(1);
        }

        cartItemRepository.save(cartItem);
    }

    public List<CartItemResponse> getMyCart(Long userId) {

        Cart cart = cartRepository.findByUserId(userId).orElse(null);

        if (cart == null) {
            return new ArrayList<>();
        }

        List<CartItem> items = cartItemRepository.findByCartId(cart.getId());

        List<CartItemResponse> responseList = new ArrayList<>();

        for (CartItem item : items) {

            try {

                System.out.println("Calling PRODUCT-SERVICE for productId: " + item.getProductId());

                ProductResponse product = restTemplate.getForObject(
                        PRODUCT_URL + item.getProductId(),
                        ProductResponse.class
                );

                System.out.println("Response received: " + product);

                CartItemResponse response = new CartItemResponse();

                response.setCartItemId(item.getId());
                response.setProductId(item.getProductId());
                response.setQuantity(item.getQuantity());

                if (product != null) {
                    response.setName(product.getName());
                    response.setPrice(product.getPrice());
                    response.setImageUrls(product.getImageUrls());
                }

                responseList.add(response);

            } catch (Exception e) {

                System.out.println("ERROR calling PRODUCT-SERVICE");
                e.printStackTrace();
            }
        }

        return responseList;
    }
    public void deleteItem(Long cartItemId) {
        cartItemRepository.deleteById(cartItemId);
    }

    @Transactional
    public void deleteByProductId(Long productId) {
        cartItemRepository.deleteByProductId(productId);
    }
}