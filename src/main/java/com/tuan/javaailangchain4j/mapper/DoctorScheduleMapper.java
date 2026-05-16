package com.tuan.javaailangchain4j.mapper;

import com.tuan.javaailangchain4j.pojo.DoctorSchedule;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
* @author 86159
* @description 针对表【doctor_schedule(医生排班表)】的数据库操作Mapper
* @createDate 2026-05-08 10:51:04
* @Entity com.tuan.javaailangchain4j.pojo.DoctorSchedule
*/
@Mapper
public interface DoctorScheduleMapper extends BaseMapper<DoctorSchedule> {

}




