package com.famari.customer.repository.order;

import com.famari.customer.entity.order.CustomerOrder;
import com.famari.customer.enums.order.CustomerOrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerOrderRepository extends JpaRepository<CustomerOrder, Long>, JpaSpecificationExecutor<CustomerOrder> {

    /** Paged search with the customer loaded in the same query (no N+1). */
    @Override
    @EntityGraph(attributePaths = "customer")
    Page<CustomerOrder> findAll(Specification<CustomerOrder> spec, Pageable pageable);

    @EntityGraph(attributePaths = "customer")
    Optional<CustomerOrder> findWithCustomerById(Long id);

    @EntityGraph(attributePaths = "customer")
    List<CustomerOrder> findByStatusIn(Collection<CustomerOrderStatus> statuses, Sort sort);

    boolean existsByOrderNumberIgnoreCase(String orderNumber);

    boolean existsByOrderNumberIgnoreCaseAndIdNot(String orderNumber, Long id);

    Optional<CustomerOrder> findTopByOrderNumberStartingWithOrderByOrderNumberDesc(String prefix);

    long countByCustomerId(Long customerId);
}
