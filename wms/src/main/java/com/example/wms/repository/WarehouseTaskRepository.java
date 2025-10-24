package com.example.wms.repository;

import com.example.wms.domain.WarehouseTask;

import java.util.List;
import java.util.Optional;

/**
 * Repository for warehouse tasks.
 */
public interface WarehouseTaskRepository {
    void save(WarehouseTask task);

    Optional<WarehouseTask> findById(String taskId);

    List<WarehouseTask> findAll();
}
