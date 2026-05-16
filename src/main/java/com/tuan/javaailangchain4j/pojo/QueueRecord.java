package com.tuan.javaailangchain4j.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@TableName(value = "queue_record")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class QueueRecord {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String username;

    private String idCard;

    private Long appointmentId;

    private String department;

    private String doctorName;

    private String date;

    private String timePeriod;

    private Integer queueNumber;

    /** WAITING-等候中, CALLED-已叫号, VISITING-就诊中, COMPLETED-已完成, SKIPPED-已过号, CANCELLED-已取消 */
    private String status;

    private LocalDateTime createTime;
}
