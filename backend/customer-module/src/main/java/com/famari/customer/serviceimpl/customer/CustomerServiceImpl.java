package com.famari.customer.serviceimpl.customer;

import com.famari.common.audit.AuditTrail;
import com.famari.common.dto.LookupDto;
import com.famari.common.exception.DataInUseException;
import com.famari.common.exception.DuplicateResourceException;
import com.famari.common.exception.ResourceNotFoundException;
import com.famari.common.util.SpecificationUtil;
import com.famari.common.util.StringUtil;
import com.famari.customer.dto.customer.CustomerRequestDto;
import com.famari.customer.dto.customer.CustomerResponseDto;
import com.famari.customer.entity.customer.Customer;
import com.famari.customer.enums.customer.CustomerStatus;
import com.famari.customer.enums.customer.CustomerType;
import com.famari.customer.mapper.customer.CustomerMapper;
import com.famari.customer.repository.customer.CustomerRepository;
import com.famari.customer.repository.order.CustomerOrderRepository;
import com.famari.customer.service.customer.CustomerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    private static final String DEFAULT_COUNTRY = "Tanzania";

    private final CustomerRepository customerRepository;
    private final CustomerOrderRepository orderRepository;
    private final CustomerMapper customerMapper;
    private final AuditTrail auditTrail;

    @Override
    @Transactional(readOnly = true)
    public Page<CustomerResponseDto> search(String search, CustomerType type, CustomerStatus status, Pageable pageable) {
        Specification<Customer> spec = Specification
                .where(SpecificationUtil.<Customer>search(search, "name", "email", "phone", "address", "city"))
                .and(SpecificationUtil.equal("type", type))
                .and(SpecificationUtil.equal("status", status));
        return customerRepository.findAll(spec, pageable).map(customerMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LookupDto> lookup(String search, CustomerStatus status) {
        Specification<Customer> spec = Specification
                .where(SpecificationUtil.<Customer>search(search, "name", "email", "phone"))
                .and(SpecificationUtil.equal("status", status));
        return customerRepository.findAll(spec, Sort.by("name")).stream()
                .map(customerMapper::toLookup)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerResponseDto getById(Long id) {
        Customer customer = find(id);
        return customerMapper.toDetailDto(customer, orderRepository.countByCustomerId(id));
    }

    @Override
    @Transactional
    public CustomerResponseDto create(CustomerRequestDto request) {
        String email = normalizeEmail(request.getEmail());
        if (customerRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("The email has already been taken.");
        }
        Customer customer = new Customer();
        apply(customer, request, email);
        customer.setStatus(request.getStatus() == null ? CustomerStatus.ACTIVE : request.getStatus());
        customerRepository.save(customer);

        auditTrail.log("customer.created", "Customer", customer.getId(), summary(customer));
        return customerMapper.toDetailDto(customer, 0);
    }

    @Override
    @Transactional
    public CustomerResponseDto update(Long id, CustomerRequestDto request) {
        Customer customer = find(id);
        String email = normalizeEmail(request.getEmail());
        if (customerRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new DuplicateResourceException("The email has already been taken.");
        }
        Map<String, Object> before = summary(customer);
        apply(customer, request, email);
        if (request.getStatus() != null) {
            customer.setStatus(request.getStatus());
        }
        customerRepository.save(customer);

        auditTrail.logChange("customer.updated", "Customer", customer.getId(), before, summary(customer));
        return customerMapper.toDetailDto(customer, orderRepository.countByCustomerId(id));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Customer customer = find(id);
        long orders = orderRepository.countByCustomerId(id);
        if (orders > 0) {
            throw new DataInUseException("Customer has " + orders + " order(s) and cannot be deleted. "
                    + "Set the customer to inactive instead.");
        }
        Map<String, Object> details = summary(customer);
        try {
            customerRepository.delete(customer);
            customerRepository.flush(); // surface the trips foreign key here, not at commit
        } catch (DataIntegrityViolationException ex) {
            log.info("Customer {} not deleted, still referenced: {}", id, ex.getMostSpecificCause().getMessage());
            throw new DataInUseException("Customer has trips or other records and cannot be deleted. "
                    + "Set the customer to inactive instead.");
        }
        auditTrail.log("customer.deleted", "Customer", id, details);
    }

    private Customer find(Long id) {
        return customerRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Customer", id));
    }

    private void apply(Customer customer, CustomerRequestDto request, String email) {
        customer.setName(request.getName().trim());
        customer.setEmail(email);
        customer.setPhone(request.getPhone().trim());
        customer.setType(request.getType());
        customer.setAddress(StringUtil.trimToNull(request.getAddress()));
        customer.setNotes(StringUtil.trimToNull(request.getNotes()));
        customer.setCity(StringUtil.trimToNull(request.getCity()));
        customer.setPostalCode(StringUtil.trimToNull(request.getPostalCode()));
        String country = StringUtil.trimToNull(request.getCountry());
        customer.setCountry(country == null ? DEFAULT_COUNTRY : country);
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private Map<String, Object> summary(Customer customer) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("customer_id", customer.getId());
        map.put("name", customer.getName());
        map.put("email", customer.getEmail());
        map.put("phone", customer.getPhone());
        map.put("type", customer.getType());
        map.put("status", customer.getStatus());
        return map;
    }
}
