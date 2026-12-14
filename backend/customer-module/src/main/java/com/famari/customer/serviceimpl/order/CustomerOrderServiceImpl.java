package com.famari.customer.serviceimpl.order;

import com.famari.common.audit.AuditTrail;
import com.famari.common.exception.BadRequestException;
import com.famari.common.exception.DataInUseException;
import com.famari.common.exception.DuplicateResourceException;
import com.famari.common.exception.ResourceNotFoundException;
import com.famari.common.util.DateUtil;
import com.famari.common.util.MoneyUtil;
import com.famari.common.util.ReferenceNumberUtil;
import com.famari.common.util.SpecificationUtil;
import com.famari.common.util.StringUtil;
import com.famari.customer.dto.order.CustomerOrderRequestDto;
import com.famari.customer.dto.order.CustomerOrderResponseDto;
import com.famari.customer.entity.customer.Customer;
import com.famari.customer.entity.order.CustomerOrder;
import com.famari.customer.enums.order.CustomerOrderStatus;
import com.famari.customer.mapper.order.CustomerOrderMapper;
import com.famari.customer.repository.customer.CustomerRepository;
import com.famari.customer.repository.order.CustomerOrderRepository;
import com.famari.customer.service.order.CustomerOrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerOrderServiceImpl implements CustomerOrderService {

    /** Statuses of orders still being handled (PHP orderTracking used processing/shipped, which the table does not have). */
    private static final List<CustomerOrderStatus> ACTIVE_STATUSES =
            List.of(CustomerOrderStatus.CONFIRMED, CustomerOrderStatus.IN_PROGRESS);

    private final CustomerOrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final CustomerOrderMapper orderMapper;
    private final AuditTrail auditTrail;

    @Override
    @Transactional(readOnly = true)
    public Page<CustomerOrderResponseDto> search(String search, CustomerOrderStatus status, Long customerId,
                                                 LocalDate pickupFrom, LocalDate pickupTo, Pageable pageable) {
        Specification<CustomerOrder> spec = Specification
                .where(SpecificationUtil.<CustomerOrder>search(search, "orderNumber", "pickupAddress",
                        "deliveryAddress", "cargoDescription", "customer.name"))
                .and(SpecificationUtil.equal("status", status))
                .and(SpecificationUtil.equal("customer.id", customerId))
                .and(SpecificationUtil.dateTimeBetween("pickupDate", pickupFrom, pickupTo));
        return orderRepository.findAll(spec, pageable).map(orderMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerOrderResponseDto getById(Long id) {
        return orderMapper.toDto(find(id));
    }

    @Override
    @Transactional
    public CustomerOrderResponseDto create(CustomerOrderRequestDto request) {
        validateDates(request);
        String orderNumber = StringUtil.trimToNull(request.getOrderNumber());
        if (orderNumber == null) {
            orderNumber = nextOrderNumber();
        } else if (orderRepository.existsByOrderNumberIgnoreCase(orderNumber)) {
            throw new DuplicateResourceException("The order number has already been taken.");
        }
        CustomerOrder order = new CustomerOrder();
        order.setOrderNumber(orderNumber);
        apply(order, request);
        order.setStatus(request.getStatus() == null ? CustomerOrderStatus.PENDING : request.getStatus());
        orderRepository.save(order);

        auditTrail.log("order.created", "Order", order.getId(), summary(order));
        return orderMapper.toDto(order);
    }

    @Override
    @Transactional
    public CustomerOrderResponseDto update(Long id, CustomerOrderRequestDto request) {
        validateDates(request);
        CustomerOrder order = find(id);
        String orderNumber = StringUtil.trimToNull(request.getOrderNumber());
        if (orderNumber != null && !orderNumber.equalsIgnoreCase(order.getOrderNumber())) {
            if (orderRepository.existsByOrderNumberIgnoreCaseAndIdNot(orderNumber, id)) {
                throw new DuplicateResourceException("The order number has already been taken.");
            }
            order.setOrderNumber(orderNumber);
        }
        Map<String, Object> before = summary(order);
        apply(order, request);
        if (request.getStatus() != null) {
            order.setStatus(request.getStatus());
        }
        orderRepository.save(order);

        auditTrail.logChange("order.updated", "Order", order.getId(), before, summary(order));
        return orderMapper.toDto(order);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        CustomerOrder order = find(id);
        Map<String, Object> details = summary(order);
        try {
            orderRepository.delete(order);
            orderRepository.flush(); // surface foreign keys (invoices, income, revenues) here, not at commit
        } catch (DataIntegrityViolationException ex) {
            log.info("Order {} not deleted, still referenced: {}", id, ex.getMostSpecificCause().getMessage());
            throw new DataInUseException("Order is linked to invoices, income or revenue records and cannot be deleted.");
        }
        auditTrail.log("order.deleted", "Order", id, details);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomerOrderResponseDto> active() {
        return orderRepository.findByStatusIn(ACTIVE_STATUSES, Sort.by("pickupDate")).stream()
                .map(orderMapper::toDto)
                .toList();
    }

    private CustomerOrder find(Long id) {
        return orderRepository.findWithCustomerById(id).orElseThrow(() -> new ResourceNotFoundException("Order", id));
    }

    private void apply(CustomerOrder order, CustomerOrderRequestDto request) {
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new BadRequestException("The selected customer does not exist."));
        order.setCustomer(customer);
        order.setPickupAddress(request.getPickupAddress().trim());
        order.setDeliveryAddress(request.getDeliveryAddress().trim());
        order.setPickupDate(request.getPickupDate());
        order.setDeliveryDate(request.getDeliveryDate());
        order.setWeight(request.getWeight());
        order.setCargoDescription(StringUtil.trimToNull(request.getCargoDescription()));
        order.setAmount(MoneyUtil.round(request.getAmount()));
        order.setNotes(StringUtil.trimToNull(request.getNotes()));
    }

    private void validateDates(CustomerOrderRequestDto request) {
        if (request.getDeliveryDate() != null && request.getPickupDate() != null
                && !request.getDeliveryDate().isAfter(request.getPickupDate())) {
            throw new BadRequestException("The delivery date must be after the pickup date.");
        }
    }

    /** ORD-yyyyMMdd-0001, numbered per day. */
    private String nextOrderNumber() {
        String prefix = "ORD-" + DateUtil.today().format(DateUtil.YYYYMMDD) + "-";
        String last = orderRepository.findTopByOrderNumberStartingWithOrderByOrderNumberDesc(prefix)
                .map(CustomerOrder::getOrderNumber)
                .orElse(null);
        return ReferenceNumberUtil.next(prefix, last, 4);
    }

    private Map<String, Object> summary(CustomerOrder order) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("order_id", order.getId());
        map.put("order_number", order.getOrderNumber());
        map.put("customer_id", order.getCustomer() == null ? null : order.getCustomer().getId());
        map.put("amount", order.getAmount() == null ? BigDecimal.ZERO : order.getAmount());
        map.put("status", order.getStatus());
        return map;
    }
}
