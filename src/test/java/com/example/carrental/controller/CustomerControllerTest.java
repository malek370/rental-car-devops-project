package com.example.carrental.controller;

import com.example.carrental.dto.CustomerDTO;
import com.example.carrental.exception.ResourceNotFoundException;
import com.example.carrental.service.CustomerService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CustomerController.class)
class CustomerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CustomerService customerService;

    @Autowired
    private ObjectMapper objectMapper;

    private CustomerDTO customerDTO;

    @BeforeEach
    void setUp() {
        customerDTO = new CustomerDTO();
        customerDTO.setId(1L);
        customerDTO.setFullName("John Doe");
        customerDTO.setEmail("john.doe@example.com");
        customerDTO.setPhone("123-456-7890");
    }

    @Test
    @DisplayName("Should return all customers")
    void getAllCustomers_ShouldReturnAllCustomers() throws Exception {
        CustomerDTO customerDTO2 = new CustomerDTO();
        customerDTO2.setId(2L);
        customerDTO2.setFullName("Jane Smith");
        customerDTO2.setEmail("jane.smith@example.com");
        customerDTO2.setPhone("098-765-4321");

        List<CustomerDTO> customers = Arrays.asList(customerDTO, customerDTO2);
        when(customerService.getAllCustomers()).thenReturn(customers);

        mockMvc.perform(get("/api/customers"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].fullName", is("John Doe")))
                .andExpect(jsonPath("$[1].fullName", is("Jane Smith")));

        verify(customerService, times(1)).getAllCustomers();
    }

    @Test
    @DisplayName("Should return customer by ID")
    void getCustomerById_ShouldReturnCustomer_WhenCustomerExists() throws Exception {
        when(customerService.getCustomerById(1L)).thenReturn(customerDTO);

        mockMvc.perform(get("/api/customers/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.fullName", is("John Doe")))
                .andExpect(jsonPath("$.email", is("john.doe@example.com")));

        verify(customerService, times(1)).getCustomerById(1L);
    }

    @Test
    @DisplayName("Should return 404 when customer not found")
    void getCustomerById_ShouldReturn404_WhenCustomerNotFound() throws Exception {
        when(customerService.getCustomerById(99L))
                .thenThrow(new ResourceNotFoundException("Customer not found with id: 99"));

        mockMvc.perform(get("/api/customers/99"))
                .andExpect(status().isNotFound());

        verify(customerService, times(1)).getCustomerById(99L);
    }

    @Test
    @DisplayName("Should create a new customer")
    void createCustomer_ShouldCreateCustomer() throws Exception {
        CustomerDTO inputDTO = new CustomerDTO();
        inputDTO.setFullName("Alice Brown");
        inputDTO.setEmail("alice.brown@example.com");
        inputDTO.setPhone("555-123-4567");

        CustomerDTO savedDTO = new CustomerDTO();
        savedDTO.setId(1L);
        savedDTO.setFullName("Alice Brown");
        savedDTO.setEmail("alice.brown@example.com");
        savedDTO.setPhone("555-123-4567");

        when(customerService.createCustomer(any(CustomerDTO.class))).thenReturn(savedDTO);

        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inputDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.fullName", is("Alice Brown")))
                .andExpect(jsonPath("$.email", is("alice.brown@example.com")));

        verify(customerService, times(1)).createCustomer(any(CustomerDTO.class));
    }

    @Test
    @DisplayName("Should update an existing customer")
    void updateCustomer_ShouldUpdateCustomer_WhenCustomerExists() throws Exception {
        CustomerDTO updateDTO = new CustomerDTO();
        updateDTO.setFullName("John Updated");
        updateDTO.setEmail("john.updated@example.com");
        updateDTO.setPhone("111-222-3333");

        CustomerDTO updatedDTO = new CustomerDTO();
        updatedDTO.setId(1L);
        updatedDTO.setFullName("John Updated");
        updatedDTO.setEmail("john.updated@example.com");
        updatedDTO.setPhone("111-222-3333");

        when(customerService.updateCustomer(eq(1L), any(CustomerDTO.class))).thenReturn(updatedDTO);

        mockMvc.perform(put("/api/customers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName", is("John Updated")))
                .andExpect(jsonPath("$.email", is("john.updated@example.com")));

        verify(customerService, times(1)).updateCustomer(eq(1L), any(CustomerDTO.class));
    }

    @Test
    @DisplayName("Should return 404 when updating non-existent customer")
    void updateCustomer_ShouldReturn404_WhenCustomerNotFound() throws Exception {
        when(customerService.updateCustomer(eq(99L), any(CustomerDTO.class)))
                .thenThrow(new ResourceNotFoundException("Customer not found with id: 99"));

        mockMvc.perform(put("/api/customers/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(customerDTO)))
                .andExpect(status().isNotFound());

        verify(customerService, times(1)).updateCustomer(eq(99L), any(CustomerDTO.class));
    }

    @Test
    @DisplayName("Should delete a customer")
    void deleteCustomer_ShouldDeleteCustomer_WhenCustomerExists() throws Exception {
        doNothing().when(customerService).deleteCustomer(1L);

        mockMvc.perform(delete("/api/customers/1"))
                .andExpect(status().isNoContent());

        verify(customerService, times(1)).deleteCustomer(1L);
    }

    @Test
    @DisplayName("Should return 404 when deleting non-existent customer")
    void deleteCustomer_ShouldReturn404_WhenCustomerNotFound() throws Exception {
        doThrow(new ResourceNotFoundException("Customer not found with id: 99"))
                .when(customerService).deleteCustomer(99L);

        mockMvc.perform(delete("/api/customers/99"))
                .andExpect(status().isNotFound());

        verify(customerService, times(1)).deleteCustomer(99L);
    }
}
