
package com.bmt.mystore.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bmt.mystore.models.CustomerOrder;

public interface CustomerOrderRepository
        extends JpaRepository<CustomerOrder, Long> {

    List<CustomerOrder> findByCustomerEmailOrderByOrderDateDesc(
            String customerEmail);
}
