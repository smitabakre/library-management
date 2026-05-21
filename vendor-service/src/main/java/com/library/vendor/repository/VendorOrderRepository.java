package com.library.vendor.repository;

import com.library.vendor.model.VendorOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface VendorOrderRepository extends JpaRepository<VendorOrder, UUID> {
}
