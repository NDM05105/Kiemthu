package com.backend.travelgo.security.service;

import com.backend.travelgo.config.APIResponse;
import com.backend.travelgo.repository.SettingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SettingService {
    private final SettingRepository settingRepository;
}
