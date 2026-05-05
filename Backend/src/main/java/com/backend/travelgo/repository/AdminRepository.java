package com.backend.travelgo.repository;

import com.backend.travelgo.entity.Setting;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdminRepository extends JpaRepository<Setting, Integer> {
}
