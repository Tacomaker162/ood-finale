package com.mckl.roastcraft.service;

import com.mckl.roastcraft.exception.BusinessRuleException;
import com.mckl.roastcraft.exception.DuplicateResourceException;
import com.mckl.roastcraft.model.Customer;
import com.mckl.roastcraft.repository.CustomerRepository;
import com.mckl.roastcraft.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/**
 * Service handling {@link Customer} CRUD operations, keyword search, unique email
 * validation, and deletion safeguards when orders already reference the customer.
 */
@Service
public class CustomerService extends AbstractCrudService<Customer, Long, CustomerRepository> {

    private final OrderRepository orderRepository;

    /** Injects CustomerRepository and OrderRepository for referential-integrity checks. */
    public CustomerService(CustomerRepository repository, OrderRepository orderRepository) {
        super(repository);
        this.orderRepository = orderRepository;
    }

    /** Returns entity name for consistent 404 messages. */
    @Override
    protected String getEntityName() {
        return "Customer";
    }

    /** Returns all customers ordered alphabetically by full name. */
    @Override
    @Transactional(readOnly = true)
    public List<Customer> findAll() {
        return repository.findAllByOrderByFullNameAsc();
    }

    /**
     * Searches customers by name, email, or city keyword.
     * Blank input returns the complete alphabetical customer list.
     */
    @Transactional(readOnly = true)
    public List<Customer> search(String keyword) {
        String clean = (keyword != null && !keyword.trim().isEmpty()) ? keyword.trim() : null;
        return repository.search(clean);
    }

    /** Enforces case-insensitive email uniqueness across customer accounts. */
    @Override
    protected void validateBeforeSave(Customer customer) {
        boolean dupEmail = (customer.getId() == null)
                ? repository.findByEmailIgnoreCase(customer.getEmail()).isPresent()
                : repository.existsByEmailIgnoreCaseAndIdNot(customer.getEmail(), customer.getId());
        if (dupEmail) {
            throw new DuplicateResourceException(
                    "A customer account with email '" + customer.getEmail() + "' already exists.");
        }
    }

    /** Blocks deleting customers who have historical or active orders on file. */
    @Override
    protected void validateBeforeDelete(Long id) {
        if (orderRepository.existsByCustomerId(id)) {
            throw new BusinessRuleException(
                    "Cannot delete this customer because they have existing orders on record.");
        }
    }
}
