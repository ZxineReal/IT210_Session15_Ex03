package com.example.session15_ex03.service;

import com.example.session15_ex03.model.Order;
import com.example.session15_ex03.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    private static final Set<String> ALLOWED_SORT_COLUMNS = new HashSet<>(Arrays.asList(
            "createdAt",    // Ngày tạo
            "totalAmount",  // Tổng giá trị
            "updatedAt",    // Ngày cập nhật
            "id"            // Mã đơn hàng
    ));

    private static final String DEFAULT_SORT_COLUMN = "createdAt";
    private static final Sort.Direction DEFAULT_SORT_DIRECTION = Sort.Direction.DESC;
    private static final int DEFAULT_PAGE_SIZE = 10;

    public Page<Order> getOrderHistory(Long userId, String status,
                                       Integer pageNum, Integer pageSize,
                                       String sortBy, String sortDir) {

        int page = (pageNum == null || pageNum < 0) ? 0 : pageNum;

        int size = (pageSize == null || pageSize <= 0) ? DEFAULT_PAGE_SIZE : pageSize;
        if (size > 100) size = 100; // Giới hạn tối đa 100 đơn/trang

        String validSortBy = ALLOWED_SORT_COLUMNS.contains(sortBy)
                ? sortBy
                : DEFAULT_SORT_COLUMN;

        Sort.Direction direction;
        try {
            direction = Sort.Direction.fromString(sortDir);
        } catch (IllegalArgumentException e) {
            direction = DEFAULT_SORT_DIRECTION;
        }

        Sort sort = Sort.by(direction, validSortBy);

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Order> orderPage;

        if (status != null && !status.isEmpty() && !"ALL".equals(status)) {
            orderPage = orderRepository.findByUserIdAndStatus(userId, status, pageable);
        } else {
            orderPage = orderRepository.findByUserId(userId, pageable);
        }
        if (orderPage.getTotalPages() > 0 && page >= orderPage.getTotalPages()) {
            pageable = PageRequest.of(orderPage.getTotalPages() - 1, size, sort);
            if (status != null && !status.isEmpty() && !"ALL".equals(status)) {
                orderPage = orderRepository.findByUserIdAndStatus(userId, status, pageable);
            } else {
                orderPage = orderRepository.findByUserId(userId, pageable);
            }
        }

        return orderPage;
    }
    public String[] getValidStatuses() {
        return new String[]{"ALL", "PROCESSING", "DELIVERING", "DELIVERED", "CANCELLED"};
    }
}
