import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.yash.entity.*;
import com.yash.exception.NotFoundException;
import com.yash.repository.*;
import com.yash.service.OrderService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.*;

class OrderServiceTest {

    private OrderRepository orderRepo;
    private CustomerRepository customerRepo;
    private ProductRepository productRepo;
    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderRepo = mock(OrderRepository.class);
        customerRepo = mock(CustomerRepository.class);
        productRepo = mock(ProductRepository.class);
        orderService = new OrderService(orderRepo, customerRepo, productRepo);
    }

    @Test
    void testCreateOrder_success() {
        Customer customer = new Customer();
        customer.setId(1L);

        Product product = new Product();
        product.setId(2L);
        product.setPrice(100.0);

        when(customerRepo.findById(1L)).thenReturn(Optional.of(customer));
        when(productRepo.findById(2L)).thenReturn(Optional.of(product));
        when(orderRepo.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        Map<Long, Integer> productQty = Map.of(2L, 3);

        Order order = orderService.createOrder(1L, productQty);

        assertEquals(customer, order.getCustomer());
        assertEquals(1, order.getItems().size());
        assertEquals(300.0, order.getTotalAmount());
        verify(orderRepo, times(1)).save(order);
    }

    @Test
    void testCreateOrder_customerNotFound() {
        when(customerRepo.findById(99L)).thenReturn(Optional.empty());

        Map<Long, Integer> productQty = Map.of(2L, 1);

        assertThrows(NotFoundException.class, () -> orderService.createOrder(99L, productQty));
    }

    @Test
    void testCreateOrder_productNotFound() {
        Customer customer = new Customer();
        customer.setId(1L);

        when(customerRepo.findById(1L)).thenReturn(Optional.of(customer));
        when(productRepo.findById(2L)).thenReturn(Optional.empty());

        Map<Long, Integer> productQty = Map.of(2L, 1);

        assertThrows(NotFoundException.class, () -> orderService.createOrder(1L, productQty));
    }

    @Test
    void testUpdateStatus_success() {
        Order order = new Order();
        order.setId(1L);
        order.setStatus(Order.Status.CREATED);

        when(orderRepo.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepo.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        Order updated = orderService.updateStatus(1L, Order.Status.CONFIRMED);

        assertEquals(Order.Status.CONFIRMED, updated.getStatus());
        verify(orderRepo).save(order);
    }

    @Test
    void testUpdateStatus_orderNotFound() {
        when(orderRepo.findById(1L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> orderService.updateStatus(1L, Order.Status.CONFIRMED));
    }

    @Test
    void testFindOrders_byCustomerAndProduct() {
        Order order = new Order();
        when(orderRepo.findByCustomerIdAndItemsProductId(1L, 2L)).thenReturn(List.of(order));

        List<Order> result = orderService.findOrders(1L, 2L);

        assertEquals(1, result.size());
        verify(orderRepo).findByCustomerIdAndItemsProductId(1L, 2L);
    }

    @Test
    void testFindOrders_byCustomerOnly() {
        Order order = new Order();
        when(orderRepo.findByCustomerId(1L)).thenReturn(List.of(order));

        List<Order> result = orderService.findOrders(1L, null);

        assertEquals(1, result.size());
        verify(orderRepo).findByCustomerId(1L);
    }

    @Test
    void testFindOrders_byProductOnly() {
        Order order = new Order();
        when(orderRepo.findByItemsProductId(2L)).thenReturn(List.of(order));

        List<Order> result = orderService.findOrders(null, 2L);

        assertEquals(1, result.size());
        verify(orderRepo).findByItemsProductId(2L);
    }

    @Test
    void testFindOrders_noFilters() {
        Order order = new Order();
        when(orderRepo.findAll()).thenReturn(List.of(order));

        List<Order> result = orderService.findOrders(null, null);

        assertEquals(1, result.size());
        verify(orderRepo).findAll();
    }

    @Test
    void testGetOrder_success() {
        Order order = new Order();
        when(orderRepo.findById(1L)).thenReturn(Optional.of(order));

        Optional<Order> result = orderService.getOrder(1L);

        assertTrue(result.isPresent());
        assertEquals(order, result.get());
    }

    @Test
    void testGetOrder_notFound() {
        when(orderRepo.findById(1L)).thenReturn(Optional.empty());

        Optional<Order> result = orderService.getOrder(1L);

        assertTrue(result.isEmpty());
    }
}
