package com.example.carrental.service;

import com.example.carrental.dto.CustomerDTO;
import com.example.carrental.entity.Customer;
import com.example.carrental.exception.ResourceNotFoundException;
import com.example.carrental.repository.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerService customerService;

    private Customer customer;
    private CustomerDTO customerDTO;

    @BeforeEach
    void setUp() {
        customer = new Customer();
        customer.setId(1L);
        customer.setFullName("John Doe");
        customer.setEmail("john.doe@example.com");
        customer.setPhone("123-456-7890");

        customerDTO = new CustomerDTO();
        customerDTO.setId(1L);
        customerDTO.setFullName("John Doe");
        customerDTO.setEmail("john.doe@example.com");
        customerDTO.setPhone("123-456-7890");
    }

    @Test
    @DisplayName("Should return all customers")
    void getAllCustomers_ShouldReturnAllCustomers() {
        Customer customer2 = new Customer();
        customer2.setId(2L);
        customer2.setFullName("Jane Smith");
        customer2.setEmail("jane.smith@example.com");
        customer2.setPhone("098-765-4321");

        when(customerRepository.findAll()).thenReturn(Arrays.asList(customer, customer2));

        List<CustomerDTO> result = customerService.getAllCustomers();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getFullName()).isEqualTo("John Doe");
        assertThat(result.get(1).getFullName()).isEqualTo("Jane Smith");
        verify(customerRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should return empty list when no customers exist")
    void getAllCustomers_ShouldReturnEmptyList_WhenNoCustomersExist() {
        when(customerRepository.findAll()).thenReturn(List.of());

        List<CustomerDTO> result = customerService.getAllCustomers();

        assertThat(result).isEmpty();
        verify(customerRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should return customer by id")
    void getCustomerById_ShouldReturnCustomer_WhenCustomerExists() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));

        CustomerDTO result = customerService.getCustomerById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getFullName()).isEqualTo("John Doe");
        assertThat(result.getEmail()).isEqualTo("john.doe@example.com");
        verify(customerRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when customer not found")
    void getCustomerById_ShouldThrowException_WhenCustomerNotFound() {
        when(customerRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.getCustomerById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Customer not found with id: 99");

        verify(customerRepository, times(1)).findById(99L);
    }

    @Test
    @DisplayName("Should create a new customer")
    void createCustomer_ShouldCreateCustomer_WhenEmailIsUnique() {
        CustomerDTO inputDTO = new CustomerDTO();
        inputDTO.setFullName("Alice Brown");
        inputDTO.setEmail("alice.brown@example.com");
        inputDTO.setPhone("555-123-4567");

        Customer savedCustomer = new Customer();
        savedCustomer.setId(1L);
        savedCustomer.setFullName("Alice Brown");
        savedCustomer.setEmail("alice.brown@example.com");
        savedCustomer.setPhone("555-123-4567");

        when(customerRepository.existsByEmail("alice.brown@example.com")).thenReturn(false);
        when(customerRepository.save(any(Customer.class))).thenReturn(savedCustomer);

        CustomerDTO result = customerService.createCustomer(inputDTO);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getFullName()).isEqualTo("Alice Brown");
        assertThat(result.getEmail()).isEqualTo("alice.brown@example.com");
        verify(customerRepository, times(1)).existsByEmail("alice.brown@example.com");
        verify(customerRepository, times(1)).save(any(Customer.class));
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when email already exists")
    void createCustomer_ShouldThrowException_WhenEmailAlreadyExists() {
        when(customerRepository.existsByEmail("john.doe@example.com")).thenReturn(true);

        assertThatThrownBy(() -> customerService.createCustomer(customerDTO))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Email already in use");

        verify(customerRepository, times(1)).existsByEmail("john.doe@example.com");
        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    @DisplayName("Should update an existing customer")
    void updateCustomer_ShouldUpdateCustomer_WhenCustomerExists() {
        CustomerDTO updateDTO = new CustomerDTO();
        updateDTO.setFullName("John Updated");
        updateDTO.setEmail("john.doe@example.com");
        updateDTO.setPhone("111-222-3333");

        Customer updatedCustomer = new Customer();
        updatedCustomer.setId(1L);
        updatedCustomer.setFullName("John Updated");
        updatedCustomer.setEmail("john.doe@example.com");
        updatedCustomer.setPhone("111-222-3333");

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(customerRepository.save(any(Customer.class))).thenReturn(updatedCustomer);

        CustomerDTO result = customerService.updateCustomer(1L, updateDTO);

        assertThat(result).isNotNull();
        assertThat(result.getFullName()).isEqualTo("John Updated");
        assertThat(result.getPhone()).isEqualTo("111-222-3333");
        verify(customerRepository, times(1)).findById(1L);
        verify(customerRepository, times(1)).save(any(Customer.class));
    }

    @Test
    @DisplayName("Should update customer with new email when email is not in use")
    void updateCustomer_ShouldUpdateEmail_WhenNewEmailIsNotInUse() {
        CustomerDTO updateDTO = new CustomerDTO();
        updateDTO.setFullName("John Doe");
        updateDTO.setEmail("new.email@example.com");
        updateDTO.setPhone("123-456-7890");

        Customer updatedCustomer = new Customer();
        updatedCustomer.setId(1L);
        updatedCustomer.setFullName("John Doe");
        updatedCustomer.setEmail("new.email@example.com");
        updatedCustomer.setPhone("123-456-7890");

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(customerRepository.existsByEmail("new.email@example.com")).thenReturn(false);
        when(customerRepository.save(any(Customer.class))).thenReturn(updatedCustomer);

        CustomerDTO result = customerService.updateCustomer(1L, updateDTO);

        assertThat(result).isNotNull();
        assertThat(result.getEmail()).isEqualTo("new.email@example.com");
        verify(customerRepository, times(1)).existsByEmail("new.email@example.com");
        verify(customerRepository, times(1)).save(any(Customer.class));
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when updating with existing email")
    void updateCustomer_ShouldThrowException_WhenNewEmailAlreadyExists() {
        CustomerDTO updateDTO = new CustomerDTO();
        updateDTO.setFullName("John Doe");
        updateDTO.setEmail("existing@example.com");
        updateDTO.setPhone("123-456-7890");

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(customerRepository.existsByEmail("existing@example.com")).thenReturn(true);

        assertThatThrownBy(() -> customerService.updateCustomer(1L, updateDTO))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Email already in use");

        verify(customerRepository, times(1)).findById(1L);
        verify(customerRepository, times(1)).existsByEmail("existing@example.com");
        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when updating non-existent customer")
    void updateCustomer_ShouldThrowException_WhenCustomerNotFound() {
        when(customerRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.updateCustomer(99L, customerDTO))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Customer not found with id: 99");

        verify(customerRepository, times(1)).findById(99L);
        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    @DisplayName("Should delete a customer")
    void deleteCustomer_ShouldDeleteCustomer_WhenCustomerExists() {
        when(customerRepository.existsById(1L)).thenReturn(true);
        doNothing().when(customerRepository).deleteById(1L);

        customerService.deleteCustomer(1L);

        verify(customerRepository, times(1)).existsById(1L);
        verify(customerRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when deleting non-existent customer")
    void deleteCustomer_ShouldThrowException_WhenCustomerNotFound() {
        when(customerRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> customerService.deleteCustomer(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Customer not found with id: 99");

        verify(customerRepository, times(1)).existsById(99L);
        verify(customerRepository, never()).deleteById(any());
    }
}
