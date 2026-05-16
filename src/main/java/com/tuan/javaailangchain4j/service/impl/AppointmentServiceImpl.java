package com.tuan.javaailangchain4j.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tuan.javaailangchain4j.pojo.Appointment;
import com.tuan.javaailangchain4j.service.AppointmentService;
import com.tuan.javaailangchain4j.mapper.AppointmentMapper;
import org.springframework.stereotype.Service;

/**
* @author 86159
* @description 针对表【appointment】的数据库操作Service实现
* @createDate 2026-05-08 09:55:37
*/
@Service
public class AppointmentServiceImpl extends ServiceImpl<AppointmentMapper, Appointment>
    implements AppointmentService{
    /**
     * 查询是否已预约
     * @param appointment
     * @return
     */

    @Override
    public Appointment getOne(Appointment appointment) {
        LambdaQueryWrapper<Appointment> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Appointment::getUsername,appointment.getUsername());
        queryWrapper.eq(Appointment::getDepartment,appointment.getDepartment());
        queryWrapper.eq(Appointment::getDate,appointment.getDate());
        queryWrapper.eq(Appointment::getTime,appointment.getTime());
        Appointment appointmentDB = baseMapper.selectOne(queryWrapper);
        return appointmentDB;


    }
}




