import com.fasterxml.jackson.databind.ObjectMapper;
import com.yash.EcomApplication;
import com.yash.dto.CreateOrderRequest;
import com.yash.dto.UpdateStatusRequest;
import com.yash.entity.Customer;
import com.yash.entity.Order;
import com.yash.entity.OrderItem;
import com.yash.entity.Product;
import com.yash.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

//@WebMvcTest(OrderController.class)
@SpringBootTest(classes = EcomApplication.class)
@AutoConfigureMockMvc
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrderService orderService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testCreateOrder_success() throws Exception {
        CreateOrderRequest req = new CreateOrderRequest();
        req.setCustomerId(1L);
        req.setProductQuantities(Map.of(2L, 3));

        Customer customer = new Customer();
        customer.setId(1L);
        Product product = new Product();
        product.setId(2L);
        OrderItem item = new OrderItem();
        item.setProduct(product);
        item.setQuantity(3);

        Order order = new Order();
        order.setId(100L);
        order.setCustomer(customer);
        order.setItems(List.of(item));

        when(orderService.createOrder(1L, req.getProductQuantities())).thenReturn(order);

        mockMvc.perform(post("/api/orders/createOrder")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(100))
                .andExpect(jsonPath("$.customerId").value(1))
                .andExpect(jsonPath("$.items[0].productId").value(2))
                .andExpect(jsonPath("$.items[0].quantity").value(3));
    }


    @Test
    void testUpdateStatus_success() throws Exception {
        UpdateStatusRequest req = new UpdateStatusRequest();
        req.setStatus(Order.Status.CONFIRMED);

        Customer customer = new Customer();
        customer.setId(1L);

        OrderItem item = new OrderItem();

        item.setQuantity(2);
        Product product = new Product();
        product.setId(10L);
        item.setProduct(product);

        Order order = new Order();
        order.setId(100L);
        order.setStatus(Order.Status.CONFIRMED);
        order.setCustomer(customer);
        order.setItems(List.of(item));

        when(orderService.updateStatus(100L, Order.Status.CONFIRMED)).thenReturn(order);

        mockMvc.perform(patch("/api/orders/100/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(100))
                .andExpect(jsonPath("$.status").value("CONFIRMED"))
                .andExpect(jsonPath("$.customerId").value(1));
    }


    @Test
    void testGetOrder_found() throws Exception {
        Customer customer = new Customer();
        customer.setId(1L);

        Product product = new Product();
        product.setId(10L);

        OrderItem item = new OrderItem();
        item.setProduct(product);
        item.setQuantity(2);

        Order order = new Order();
        order.setId(100L);
        order.setCustomer(customer);
        order.setItems(List.of(item));

        when(orderService.getOrder(100L)).thenReturn(Optional.of(order));

        mockMvc.perform(get("/api/orders/100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(100))
                .andExpect(jsonPath("$.customerId").value(1))
                .andExpect(jsonPath("$.items[0].productId").value(10))
                .andExpect(jsonPath("$.items[0].quantity").value(2));
    }

    @Test
    void testGetOrder_notFound() throws Exception {
        when(orderService.getOrder(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/orders/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testSearchOrders_success() throws Exception {
        Customer customer = new Customer();
        customer.setId(1L);

        Product product = new Product();
        product.setId(10L);

        OrderItem item1 = new OrderItem();
        item1.setProduct(product);
        item1.setQuantity(2);

        Order order1 = new Order();
        order1.setId(100L);
        order1.setCustomer(customer);
        order1.setItems(List.of(item1));

        OrderItem item2 = new OrderItem();
        item2.setProduct(product);
        item2.setQuantity(5);

        Order order2 = new Order();
        order2.setId(101L);
        order2.setCustomer(customer);
        order2.setItems(List.of(item2));

        when(orderService.findOrders(1L, null)).thenReturn(List.of(order1, order2));

        mockMvc.perform(get("/api/orders/fetchById")
                        .param("customerId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(100))
                .andExpect(jsonPath("$[0].customerId").value(1))
                .andExpect(jsonPath("$[1].id").value(101))
                .andExpect(jsonPath("$[1].customerId").value(1));
    }

}
