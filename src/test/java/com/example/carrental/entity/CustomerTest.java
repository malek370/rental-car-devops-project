package com.example.carrental.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CustomerTest {

    private Customer customer;

    @BeforeEach
    void setUp() {
        customer = new Customer();
    }

    @Test
    @DisplayName("Should create customer with no-args constructor")
    void noArgsConstructor_ShouldCreateCustomer() {
        Customer newCustomer = new Customer();
        
        assertThat(newCustomer).isNotNull();
        assertThat(newCustomer.getId()).isNull();
        assertThat(newCustomer.getFullName()).isNull();
    }

    @Test
    @DisplayName("Should create customer with all-args constructor")
    void allArgsConstructor_ShouldCreateCustomerWithAllFields() {
        Customer newCustomer = new Customer(1L, "John Doe", "john.doe@example.com", "123-456-7890");
        
        assertThat(newCustomer.getId()).isEqualTo(1L);
        assertThat(newCustomer.getFullName()).isEqualTo("John Doe");
        assertThat(newCustomer.getEmail()).isEqualTo("john.doe@example.com");
        assertThat(newCustomer.getPhone()).isEqualTo("123-456-7890");
    }

    @Test
    @DisplayName("Should set and get id")
    void setAndGetId_ShouldWork() {
        customer.setId(1L);
        
        assertThat(customer.getId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("Should set and get full name")
    void setAndGetFullName_ShouldWork() {
        customer.setFullName("Jane Smith");
        
        assertThat(customer.getFullName()).isEqualTo("Jane Smith");
    }

    @Test
    @DisplayName("Should set and get email")
    void setAndGetEmail_ShouldWork() {
        customer.setEmail("jane.smith@example.com");
        
        assertThat(customer.getEmail()).isEqualTo("jane.smith@example.com");
    }

    @Test
    @DisplayName("Should set and get phone")
    void setAndGetPhone_ShouldWork() {
        customer.setPhone("098-765-4321");
        
        assertThat(customer.getPhone()).isEqualTo("098-765-4321");
    }

    @Test
    @DisplayName("Should implement equals correctly")
    void equals_ShouldWorkCorrectly() {
        Customer customer1 = new Customer(1L, "John Doe", "john@example.com", "123-456-7890");
        Customer customer2 = new Customer(1L, "John Doe", "john@example.com", "123-456-7890");
        Customer customer3 = new Customer(2L, "Jane Smith", "jane@example.com", "098-765-4321");
        
        assertThat(customer1).isEqualTo(customer2);
        assertThat(customer1).isNotEqualTo(customer3);
    }

    @Test
    @DisplayName("Should implement hashCode correctly")
    void hashCode_ShouldWorkCorrectly() {
        Customer customer1 = new Customer(1L, "John Doe", "john@example.com", "123-456-7890");
        Customer customer2 = new Customer(1L, "John Doe", "john@example.com", "123-456-7890");
        
        assertThat(customer1.hashCode()).isEqualTo(customer2.hashCode());
    }

    @Test
    @DisplayName("Should implement toString correctly")
    void toString_ShouldContainAllFields() {
        customer.setId(1L);
        customer.setFullName("John Doe");
        customer.setEmail("john.doe@example.com");
        customer.setPhone("123-456-7890");
        
        String toString = customer.toString();
        
        assertThat(toString).contains("1");
        assertThat(toString).contains("John Doe");
        assertThat(toString).contains("john.doe@example.com");
        assertThat(toString).contains("123-456-7890");
    }
}
