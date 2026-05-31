package com.example.mental_health.service.impl;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.mental_health.entity.SysAppointment;
import com.example.mental_health.mapper.SysAppointmentMapper;
import com.example.mental_health.service.ISysAppointmentService;
import org.springframework.stereotype.Service;

@Service
public class SysAppointmentServiceImpl extends ServiceImpl<SysAppointmentMapper, SysAppointment> implements ISysAppointmentService {}