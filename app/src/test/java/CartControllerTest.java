import com.fasterxml.jackson.databind.ObjectMapper;
import com.yash.EcomApplication;
import com.yash.controller.CartController;


import com.yash.dto.AddItemRequest;
import com.yash.entity.Customer;
import com.yash.entity.ShoppingCart;
import com.yash.service.ShoppingCartService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

//@WebMvcTest(CartController.class)
//@ContextConfiguration(classes = EcomApplication.class)
@SpringBootTest(classes = EcomApplication.class)
@AutoConfigureMockMvc
class CartControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ShoppingCartService cartService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testGetCart_success() throws Exception {
        Customer customer = new Customer();
        customer.setId(1L);

        ShoppingCart cart = new ShoppingCart();
        cart.setId(1L);
        cart.setCustomer(customer);

        when(cartService.getCart(1L)).thenReturn(cart);

        mockMvc.perform(get("/api/carts/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.customerId").value(1));
    }


    @Test
    void testAddItem_success() throws Exception {
        AddItemRequest req = new AddItemRequest();
        req.setProductId(2L);
        req.setQuantity(3);

        Customer customer = new Customer();
        customer.setId(1L);

        ShoppingCart cart = new ShoppingCart();
        cart.setId(1L);
        cart.setCustomer(customer);

        when(cartService.addItem(1L, 2L, 3)).thenReturn(cart);

        mockMvc.perform(post("/api/carts/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.customerId").value(1));
    }


    @Test
    void testDeleteItem_success() throws Exception {
        doNothing().when(cartService).removeItem(1L, 2L);

        mockMvc.perform(delete("/api/carts/1/items/2"))
                .andExpect(status().isOk())
                .andExpect(content().string("Item deleted successfully"));
    }
}
