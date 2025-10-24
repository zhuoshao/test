package com.example.wms.repository;

import com.example.wms.domain.WarehouseTask;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Simple in-memory implementation of the task repository.
 */
public class InMemoryWarehouseTaskRepository implements WarehouseTaskRepository {

    private final Map<String, WarehouseTask> tasks = new ConcurrentHashMap<>();

    @Override
    public void save(WarehouseTask task) {
        tasks.put(task.getTaskId(), task);
    }

    @Override
    public Optional<WarehouseTask> findById(String taskId) {
        return Optional.ofNullable(tasks.get(taskId));
    }

    @Override
    public List<WarehouseTask> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(tasks.values()));
    }
}
