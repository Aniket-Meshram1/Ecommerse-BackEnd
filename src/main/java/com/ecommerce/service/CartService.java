package com.ecommerce.service;

import org.springframework.stereotype.Service;

import com.ecommerce.dto.AddToCartRequest;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.model.Cart;
import com.ecommerce.model.CartItem;
import com.ecommerce.model.Product;
import com.ecommerce.model.User;
import com.ecommerce.repository.CartItemRepository;
import com.ecommerce.repository.CartRepository;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.UserRepository;

@Service
public class CartService {

	private final UserRepository userRepository;
	private final ProductRepository productRepository;
	private final CartRepository cartRepository;
	private final CartItemRepository cartItemRepository;

	public CartService(UserRepository userRepository, ProductRepository productRepository,
			CartRepository cartRepository, CartItemRepository cartItemRepository) {
		super();
		this.userRepository = userRepository;
		this.productRepository = productRepository;
		this.cartRepository = cartRepository;
		this.cartItemRepository = cartItemRepository;
	}

	public String addToCart(AddToCartRequest request) {

		// Check if User Is Present or Not
		User user = userRepository.findById(request.getUserId())
				.orElseThrow(() -> new ResourceNotFoundException("User not found"));
		// Check if Product exist or Not

		Product product = productRepository.findById(request.getProductId())
				.orElseThrow(() -> new ResourceNotFoundException("Product Not found"));

		// Check the stock

		if (product.getStock() < request.getQuantity()) {
			throw new RuntimeException("insufficient Stock");

		}

		// find or create Cart
		Cart cart = cartRepository.findByUser(user).orElseGet(() -> {
			Cart newCart = new Cart();
			newCart.setUser(user);
			return cartRepository.save(newCart);
		});

		// Check existing Items

		CartItem cartItem = cartItemRepository.findByCartAndProduct(cart, product).orElse(null);
		if (cartItem != null) {
			cartItem.setQuantity(cartItem.getQuantity() + request.getQuantity());
		} else {
			cartItem = new CartItem();
			cartItem.setCart(cart);
			cartItem.setProduct(product);
			cartItem.setQuantity(request.getQuantity());
		}

		cartItemRepository.save(cartItem);

		return "Product Added to cart successfully";

	}

}
