package com.tuan.javaailangchain4j.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * @TableName doctor_schedule
 */
@TableName(value ="doctor_schedule")
@Data
public class DoctorSchedule {
    @TableId(type=IdType.AUTO)
    private Long id;

    private String department;

    private String doctorName;

    private String date;

    private String time;

    private Integer maxCapacity;//号源总数
}