import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.yash.entity.*;
import com.yash.exception.NotFoundException;
import com.yash.repository.*;
import com.yash.service.ShoppingCartService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

class ShoppingCartServiceTest {

    private ShoppingCartRepository cartRepo;
    private CustomerRepository customerRepo;
    private ProductRepository productRepo;
    private CartItemRepository cartItemRepo;
    private ShoppingCartService cartService;

    @BeforeEach
    void setUp() {
        cartRepo = mock(ShoppingCartRepository.class);
        customerRepo = mock(CustomerRepository.class);
        productRepo = mock(ProductRepository.class);
        cartItemRepo = mock(CartItemRepository.class);
        cartService = new ShoppingCartService(cartRepo, customerRepo, productRepo, cartItemRepo);
    }

    // ---------------- getCart ----------------
    @Test
    void testGetCart_existingCart() {
        Customer customer = new Customer();
        customer.setId(1L);
        ShoppingCart existingCart = new ShoppingCart();
        existingCart.setId(10L);
        existingCart.setCustomer(customer);

        when(cartRepo.findByCustomerId(1L)).thenReturn(Optional.of(existingCart));

        ShoppingCart result = cartService.getCart(1L);

        assertEquals(existingCart, result);
        verify(cartRepo).findByCustomerId(1L);
        verify(customerRepo, never()).findById(anyLong());
    }

    @Test
    void testGetCart_newCartCreated() {
        Customer customer = new Customer();
        customer.setId(1L);
        ShoppingCart newCart = new ShoppingCart();
        newCart.setId(20L);
        newCart.setCustomer(customer);

        when(cartRepo.findByCustomerId(1L)).thenReturn(Optional.empty());
        when(customerRepo.findById(1L)).thenReturn(Optional.of(customer));
        when(cartRepo.save(any(ShoppingCart.class))).thenReturn(newCart);

        ShoppingCart result = cartService.getCart(1L);

        assertEquals(newCart, result);
        verify(cartRepo).save(any(ShoppingCart.class));
    }

    @Test
    void testGetCart_customerNotFound() {
        when(cartRepo.findByCustomerId(1L)).thenReturn(Optional.empty());
        when(customerRepo.findById(1L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> cartService.getCart(1L));
    }

    // ---------------- addItem ----------------
    @Test
    void testAddItem_newItem() {
        Customer customer = new Customer();
        customer.setId(1L);
        ShoppingCart cart = new ShoppingCart();
        cart.setId(10L);
        cart.setCustomer(customer);
        cart.setItems(new ArrayList<>());

        Product product = new Product();
        product.setId(2L);
        product.setPrice(50.0);

        when(cartRepo.findByCustomerId(1L)).thenReturn(Optional.of(cart));
        when(productRepo.findById(2L)).thenReturn(Optional.of(product));
        when(cartItemRepo.findByCartIdAndProductId(10L, 2L)).thenReturn(Optional.empty());
        when(cartItemRepo.save(any(CartItem.class))).thenAnswer(inv -> inv.getArgument(0));
        when(cartRepo.findByCustomerId(1L)).thenReturn(Optional.of(cart)); // for return getCart

        ShoppingCart result = cartService.addItem(1L, 2L, 3);

        assertEquals(1, result.getItems().size());
        assertEquals(3, result.getItems().get(0).getQuantity());
        verify(cartItemRepo).save(any(CartItem.class));
    }

    @Test
    void testAddItem_existingItem() {
        Customer customer = new Customer();
        customer.setId(1L);
        ShoppingCart cart = new ShoppingCart();
        cart.setId(10L);
        cart.setCustomer(customer);
        cart.setItems(new ArrayList<>());

        Product product = new Product();
        product.setId(2L);
        product.setPrice(50.0);

        CartItem existingItem = new CartItem();
        existingItem.setCart(cart);
        existingItem.setProduct(product);
        existingItem.setQuantity(2);
        cart.getItems().add(existingItem);

        when(cartRepo.findByCustomerId(1L)).thenReturn(Optional.of(cart));
        when(productRepo.findById(2L)).thenReturn(Optional.of(product));
        when(cartItemRepo.findByCartIdAndProductId(10L, 2L)).thenReturn(Optional.of(existingItem));
        when(cartItemRepo.save(existingItem)).thenReturn(existingItem);

        ShoppingCart result = cartService.addItem(1L, 2L, 3);

        assertEquals(5, result.getItems().get(0).getQuantity());
        verify(cartItemRepo).save(existingItem);
    }

    @Test
    void testAddItem_productNotFound() {
        Customer customer = new Customer();
        customer.setId(1L);
        ShoppingCart cart = new ShoppingCart();
        cart.setId(10L);
        cart.setCustomer(customer);

        when(cartRepo.findByCustomerId(1L)).thenReturn(Optional.of(cart));
        when(productRepo.findById(2L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> cartService.addItem(1L, 2L, 1));
    }

    // ---------------- removeItem ----------------
    @Test
    void testRemoveItem_existingItem() {
        Customer customer = new Customer();
        customer.setId(1L);
        ShoppingCart cart = new ShoppingCart();
        cart.setId(10L);
        cart.setCustomer(customer);
        cart.setItems(new ArrayList<>());

        Product product = new Product();
        product.setId(2L);

        CartItem item = new CartItem();
        item.setCart(cart);
        item.setProduct(product);
        item.setQuantity(1);
        cart.getItems().add(item);

        when(cartRepo.findByCustomerId(1L)).thenReturn(Optional.of(cart));
        when(cartItemRepo.findByCartIdAndProductId(10L, 2L)).thenReturn(Optional.of(item));

        cartService.removeItem(1L, 2L);

        assertTrue(cart.getItems().isEmpty());
        verify(cartItemRepo).delete(item);
    }

    @Test
    void testRemoveItem_itemNotFound() {
        Customer customer = new Customer();
        customer.setId(1L);
        ShoppingCart cart = new ShoppingCart();
        cart.setId(10L);
        cart.setCustomer(customer);

        when(cartRepo.findByCustomerId(1L)).thenReturn(Optional.of(cart));
        when(cartItemRepo.findByCartIdAndProductId(10L, 2L)).thenReturn(Optional.empty());

        cartService.removeItem(1L, 2L);

        verify(cartItemRepo, never()).delete(any());
    }
}
