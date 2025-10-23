package com.example.SistemaChiclayapa.Repository;

import com.example.SistemaChiclayapa.Model.Order;
import com.example.SistemaChiclayapa.Model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUserOrderByOrderDateDesc(User user);
    List<Order> findByOrderNumber(String orderNumber);
}