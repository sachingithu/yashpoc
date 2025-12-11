package com.yash.service;


import com.yash.entity.CartItem;
import com.yash.entity.Customer;
import com.yash.entity.Product;
import com.yash.entity.ShoppingCart;
import com.yash.exception.NotFoundException;
import com.yash.repository.CartItemRepository;
import com.yash.repository.CustomerRepository;
import com.yash.repository.ProductRepository;
import com.yash.repository.ShoppingCartRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ShoppingCartService {
    private final ShoppingCartRepository cartRepo;
    private final CustomerRepository customerRepo;
    private final ProductRepository productRepo;
    private final CartItemRepository cartItemRepo;

    public ShoppingCartService(ShoppingCartRepository cartRepo,
                               CustomerRepository customerRepo,
                               ProductRepository productRepo,
                               CartItemRepository cartItemRepo) {
        this.cartRepo = cartRepo;
        this.customerRepo = customerRepo;
        this.productRepo = productRepo;
        this.cartItemRepo = cartItemRepo;
    }

    public ShoppingCart getCart(Long customerId) {
        return cartRepo.findByCustomerId(customerId)
                .orElseGet(() -> {
                    Customer c = customerRepo.findById(customerId)
                            .orElseThrow(() -> new NotFoundException("Customer not found"));
                    ShoppingCart cart = new ShoppingCart();
                    cart.setCustomer(c);
                    return cartRepo.save(cart);
                });
    }

    public ShoppingCart addItem(Long customerId, Long productId, int qty) {
        ShoppingCart cart = getCart(customerId);
        Product product = productRepo.findById(productId)
                .orElseThrow(() -> new NotFoundException("Product not found"));
        CartItem item = cartItemRepo.findByCartIdAndProductId(cart.getId(), productId)
                .orElseGet(() -> {
                    CartItem ci = new CartItem();
                    ci.setCart(cart);
                    ci.setProduct(product);
                    ci.setQuantity(0);
                    cart.getItems().add(ci);//added
                    return ci;
                });
        item.setQuantity(item.getQuantity() + qty);
        cartItemRepo.save(item);
        return getCart(customerId);
    }

    public void removeItem(Long customerId, Long productId) {
        ShoppingCart cart = getCart(customerId);
        cartItemRepo.findByCartIdAndProductId(cart.getId(), productId)
                .ifPresent(item -> {
                    cart.getItems().remove(item);   // for removing from parent collection
                    cartItemRepo.delete(item);      // for delting from DataBas
                });
    }
}
