package com.tuan.javaailangchain4j.service;

import com.tuan.javaailangchain4j.pojo.Appointment;
import com.baomidou.mybatisplus.extension.service.IService;

/**
* @author 86159
* @description 针对表【appointment】的数据库操作Service
* @createDate 2026-05-08 09:55:37
*/
public interface AppointmentService extends IService<Appointment> {
      Appointment getOne(Appointment appointment);
}
