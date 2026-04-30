package com.example.session15_ex03.controller;

import com.example.session15_ex03.model.Order;
import com.example.session15_ex03.service.OrderService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Controller
@RequestMapping("/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @GetMapping("/history")
    public String getOrderHistory(
            @RequestParam(value = "userId", required = false) Long userId,
            @RequestParam(value = "status", required = false, defaultValue = "") String status,
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "10") Integer size,
            @RequestParam(value = "sortBy", required = false, defaultValue = "createdAt") String sortBy,
            @RequestParam(value = "sortDir", required = false, defaultValue = "DESC") String sortDir,

            Model model,
            HttpSession session) {

        try {
            if (userId == null) {
                userId = (Long) session.getAttribute("userId");
                if (userId == null) {
                    model.addAttribute("error", "Vui lòng đăng nhập để xem lịch sử đơn hàng");
                    model.addAttribute("orderPage", Page.empty());
                    return "error-page";
                }
            }

            if (userId <= 0) {
                model.addAttribute("error", "Mã người dùng không hợp lệ");
                model.addAttribute("orderPage", Page.empty());
                return "error-page";
            }

            String[] validStatuses = orderService.getValidStatuses();
            boolean isValidStatus = false;
            for (String validStatus : validStatuses) {
                if (validStatus.equals(status)) {
                    isValidStatus = true;
                    break;
                }
            }
            if (!isValidStatus && status != null && !status.isEmpty()) {
                status = "";
            }

            Page<Order> orderPage = orderService.getOrderHistory(
                    userId, status, page, size, sortBy, sortDir
            );

            model.addAttribute("orderPage", orderPage);
            model.addAttribute("currentStatus", status == null ? "ALL" :
                    (status.isEmpty() ? "ALL" : status));
            model.addAttribute("currentSortBy", sortBy);
            model.addAttribute("currentSortDir", sortDir);
            model.addAttribute("currentPage", orderPage.getNumber());
            model.addAttribute("totalPages", orderPage.getTotalPages());
            model.addAttribute("totalElements", orderPage.getTotalElements());
            model.addAttribute("pageSize", size);

            List<Integer> pageNumbers = new ArrayList<>();
            int totalPages = orderPage.getTotalPages();
            int currentPage = orderPage.getNumber();

            if (totalPages > 0) {
                int start = Math.max(0, currentPage - 2);
                int end = Math.min(totalPages - 1, currentPage + 2);
                pageNumbers = IntStream.rangeClosed(start, end)
                        .boxed()
                        .collect(Collectors.toList());
            }
            model.addAttribute("pageNumbers", pageNumbers);
            model.addAttribute("statuses", orderService.getValidStatuses());
            model.addAttribute("sortColumns", new String[]{"createdAt", "totalAmount"});
            return "order-history";

        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("error", "Có lỗi xảy ra khi tải lịch sử đơn hàng: " + e.getMessage());
            model.addAttribute("orderPage", Page.empty());
            return "error-page";
        }
    }
}
