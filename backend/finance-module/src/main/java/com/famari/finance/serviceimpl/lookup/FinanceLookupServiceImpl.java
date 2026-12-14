package com.famari.finance.serviceimpl.lookup;

import com.famari.common.dto.LookupDto;
import com.famari.customer.entity.order.CustomerOrder;
import com.famari.customer.enums.order.CustomerOrderStatus;
import com.famari.customer.repository.order.CustomerOrderRepository;
import com.famari.finance.mapper.related.RelatedRecordMapper;
import com.famari.finance.service.lookup.FinanceLookupService;
import com.famari.trip.entity.trip.Trip;
import com.famari.trip.enums.trip.TripStatus;
import com.famari.trip.repository.trip.TripRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FinanceLookupServiceImpl implements FinanceLookupService {

    /** Most recent records offered in a dropdown. */
    private static final int MAX_ITEMS = 500;

    private final TripRepository tripRepository;
    private final CustomerOrderRepository orderRepository;

    @Override
    @Transactional(readOnly = true)
    public List<LookupDto> trips(TripStatus status, Long includeId) {
        Specification<Trip> spec = (root, query, cb) -> status == null ? null : cb.equal(root.get("status"), status);
        List<LookupDto> items = tripRepository.findAll(spec, recentFirst()).stream()
                .map(toTripLookup())
                .collect(Collectors.toCollection(ArrayList::new));
        if (includeId != null && items.stream().noneMatch(i -> includeId.equals(i.getId()))) {
            tripRepository.findById(includeId).map(toTripLookup()).ifPresent(i -> items.add(0, i));
        }
        return items;
    }

    @Override
    @Transactional(readOnly = true)
    public List<LookupDto> orders(CustomerOrderStatus status, Long includeId) {
        Specification<CustomerOrder> spec = (root, query, cb) ->
                status == null ? null : cb.equal(root.get("status"), status);
        List<LookupDto> items = orderRepository.findAll(spec, recentFirst()).stream()
                .map(toOrderLookup())
                .collect(Collectors.toCollection(ArrayList::new));
        if (includeId != null && items.stream().noneMatch(i -> includeId.equals(i.getId()))) {
            orderRepository.findById(includeId).map(toOrderLookup()).ifPresent(i -> items.add(0, i));
        }
        return items;
    }

    private static Pageable recentFirst() {
        return PageRequest.of(0, MAX_ITEMS, Sort.by(Sort.Direction.DESC, "id"));
    }

    private static Function<Trip, LookupDto> toTripLookup() {
        return trip -> new LookupDto(trip.getId(), RelatedRecordMapper.tripLabel(trip),
                trip.getStatus() != null ? trip.getStatus().name() : null);
    }

    private static Function<CustomerOrder, LookupDto> toOrderLookup() {
        return order -> new LookupDto(order.getId(), order.getOrderNumber(),
                order.getStatus() != null ? order.getStatus().name() : null);
    }
}
