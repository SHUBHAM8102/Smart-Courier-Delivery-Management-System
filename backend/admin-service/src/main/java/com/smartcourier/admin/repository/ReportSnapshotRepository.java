package com.smartcourier.admin.repository;

import com.smartcourier.admin.entity.ReportSnapshot;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReportSnapshotRepository extends JpaRepository<ReportSnapshot, String> {

    List<ReportSnapshot> findAllByOrderByGeneratedAtDesc();
}
