package com.mckl.roastcraft.service;

import com.mckl.roastcraft.exception.BusinessRuleException;
import com.mckl.roastcraft.exception.DuplicateResourceException;
import com.mckl.roastcraft.model.Customer;
import com.mckl.roastcraft.repository.CustomerRepository;
import com.mckl.roastcraft.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class CustomerService extends AbstractCrudService<Customer, Long, CustomerRepository> {

    private final OrderRepository orderRepository;

    public CustomerService(CustomerRepository repository, OrderRepository orderRepository) {
        super(repository);
        this.orderRepository = orderRepository;
    }

    @Override
    protected String getEntityName() {
        return "Customer";
    }

    @Override
    @Transactional(readOnly = true)
    public List<Customer> findAll() {
        return repository.findAllByOrderByFullNameAsc();
    }

    @Transactional(readOnly = true)
    public List<Customer> search(String keyword) {
        String clean = (keyword != null && !keyword.trim().isEmpty()) ? keyword.trim() : null;
        return repository.search(clean);
    }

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

    @Override
    protected void validateBeforeDelete(Long id) {
        if (orderRepository.existsByCustomerId(id)) {
            throw new BusinessRuleException(
                    "Cannot delete this customer because they have existing orders on record.");
        }
    }
}
