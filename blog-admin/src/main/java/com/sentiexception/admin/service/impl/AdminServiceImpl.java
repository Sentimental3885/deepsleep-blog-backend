package com.sentiexception.admin.service.impl;

import com.sentiexception.admin.mapper.AdminMapper;
import com.sentiexception.admin.mapper.AdminOperationLogMapper;
import com.sentiexception.admin.service.AdminService;
import com.sentiexception.admin.vo.OverviewVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final AdminMapper adminMapper;
    private final AdminOperationLogMapper adminOperationLogMapper;

    @Override
    public OverviewVO overview() {
        LocalDate today = LocalDate.now();

        return adminMapper.selectOverview(
                today.atStartOfDay(),
                today.plusDays(1).atStartOfDay()
        );
    }


}
