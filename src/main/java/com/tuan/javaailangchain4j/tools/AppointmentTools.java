package com.tuan.javaailangchain4j.tools;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tuan.javaailangchain4j.pojo.Appointment;
import com.tuan.javaailangchain4j.pojo.DoctorSchedule;
import com.tuan.javaailangchain4j.pojo.QueueRecord;
import com.tuan.javaailangchain4j.service.AppointmentService;
import com.tuan.javaailangchain4j.service.DoctorScheduleService;
import com.tuan.javaailangchain4j.service.QueueRecordService;
import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Component
public class AppointmentTools {
    @Autowired
    private DoctorScheduleService doctorScheduleService;
    @Autowired
    private AppointmentService appointmentService;
    @Autowired
    private QueueRecordService queueRecordService;

    /**
     * 排班校验，复用 queryDepartment 逻辑
     */
    private boolean hasSchedule(String department, String date, String time, String doctorName) {
        if (!StringUtils.hasText(doctorName)) {
            LambdaQueryWrapper<DoctorSchedule> scheduleWrapper = new LambdaQueryWrapper<>();
            scheduleWrapper.eq(DoctorSchedule::getDepartment, department)
                    .eq(DoctorSchedule::getDate, date)
                    .eq(DoctorSchedule::getTime, time);
            List<DoctorSchedule> schedules = doctorScheduleService.list(scheduleWrapper);
            if (schedules == null || schedules.isEmpty()) {
                return false;
            }
            for (DoctorSchedule schedule : schedules) {
                long bookedCount = countBookedAppointments(department, date, time, schedule.getDoctorName());
                if (bookedCount < schedule.getMaxCapacity()) {
                    return true;
                }
            }
            return false;
        } else {
            LambdaQueryWrapper<DoctorSchedule> scheduleWrapper = new LambdaQueryWrapper<>();
            scheduleWrapper.eq(DoctorSchedule::getDepartment, department)
                    .eq(DoctorSchedule::getDoctorName, doctorName)
                    .eq(DoctorSchedule::getDate, date)
                    .eq(DoctorSchedule::getTime, time);
            DoctorSchedule schedule = doctorScheduleService.getOne(scheduleWrapper);
            if (schedule == null) {
                return false;
            }
            long bookedCount = countBookedAppointments(department, date, time, doctorName);
            return bookedCount < schedule.getMaxCapacity();
        }
    }

    //TODO 预约挂号
    @Tool(name = "预约挂号", value = "\"根据参数先执行queryDepartment查询是否可预约，如果可以预约再让用户确认所有信息，确认后调用本方法进行预约\"")
    public String bookAppointment(
            @P("用户姓名") String username,
            @P("身份证号") String idCard,
            @P("科室名称") String department,
            @P("预约日期，格式yyyy-MM-dd") String date,
            @P("预约时间：上午或下午") String time,
            @P(value = "医生姓名", required = false) String doctorName) {

        if (!StringUtils.hasText(username) || !StringUtils.hasText(idCard)
                || !StringUtils.hasText(department) || !StringUtils.hasText(date)
                || !StringUtils.hasText(time)) {
            return "预约信息不完整，请提供姓名、身份证号、科室、日期和时间";
        }
        if (!hasSchedule(department, date, time, doctorName)) {
            return "该时段没有可预约的号源，请选择其他日期或时段";
        }

        LambdaQueryWrapper<Appointment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Appointment::getUsername, username)
                .eq(Appointment::getIdCard, idCard)
                .eq(Appointment::getDepartment, department)
                .eq(Appointment::getDate, date)
                .eq(Appointment::getTime, time);
        Appointment appointmentDB = appointmentService.getOne(wrapper);

        if (appointmentDB != null) {
            return "您在" + date + " " + time + " " + department + "已有预约，请勿重复预约";
        }

        Appointment appointment = new Appointment();
        appointment.setUsername(username);
        appointment.setIdCard(idCard);
        appointment.setDepartment(department);
        appointment.setDate(date);
        appointment.setTime(time);
        appointment.setDoctorName(doctorName);
        boolean success = appointmentService.save(appointment);
        return success ? "预约成功" : "预约失败";
    }

    //TODO 取消预约挂号
    @Tool(name = "取消预约挂号", value = "根据用户提供的姓名、身份证号、科室、日期、时间取消对应的预约记录")
    public String cancelAppointment(
            @P("用户姓名") String username,
            @P("身份证号") String idCard,
            @P("科室名称") String department,
            @P("预约日期，格式yyyy-MM-dd") String date,
            @P("预约时间：上午或下午") String time) {

        if (!StringUtils.hasText(username) || !StringUtils.hasText(idCard)
                || !StringUtils.hasText(department) || !StringUtils.hasText(date)
                || !StringUtils.hasText(time)) {
            return "取消预约信息不完整，请提供姓名、身份证号、科室、日期和时间";
        }

        LambdaQueryWrapper<Appointment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Appointment::getUsername, username)
                .eq(Appointment::getIdCard, idCard)
                .eq(Appointment::getDepartment, department)
                .eq(Appointment::getDate, date)
                .eq(Appointment::getTime, time);
        Appointment appointmentDB = appointmentService.getOne(wrapper);

        if (appointmentDB != null) {
            boolean success = appointmentService.removeById(appointmentDB.getId());
            return success ? "取消预约成功" : "取消预约失败";
        } else {
            return "您在该时间段没有预约记录";
        }
    }
    //TODO 查询医生排班表
    @Tool(name = "查询排班表", value = "根据日期查询doctor_schedule表中的医生排班信息，返回完整的排班列表。当用户说\"查询某天的号源\"或\"查看排班\"时调用此工具")
    public String queryDoctorSchedule(
            @P("日期，格式yyyy-MM-dd") String date,
            @P(value = "科室名称", required = false) String department,
            @P(value = "时间，上午或下午", required = false) String time) {

        LambdaQueryWrapper<DoctorSchedule> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DoctorSchedule::getDate, date);
        if (StringUtils.hasText(department)) {
            wrapper.eq(DoctorSchedule::getDepartment, department);
        }
        if (StringUtils.hasText(time)) {
            wrapper.eq(DoctorSchedule::getTime, time);
        }

        List<DoctorSchedule> schedules = doctorScheduleService.list(wrapper);
        if (schedules == null || schedules.isEmpty()) {
            return date + " 没有医生排班记录";
        }

        StringBuilder result = new StringBuilder();
        result.append(date).append(" 医生排班表：\n");
        result.append(String.format("%-10s %-8s %-6s %-8s\n", "科室", "医生", "时段", "号源数"));
        for (DoctorSchedule s : schedules) {
            result.append(String.format("%-10s %-8s %-6s %-8d\n",
                    s.getDepartment(), s.getDoctorName(), s.getTime(), s.getMaxCapacity()));
        }
        return result.toString();
    }

    //TODO 查询是否有号源
    @Tool(name="查询号源",value = "根据参数查询号源情况，返回详细的排班和预约状态信息")
    public String queryDepartment(
            @P(value = "科室名称") String department,
           @P(value="日期") String date,
           @P(value="时间，可选：上午，下午") String time,
          @P(value="医生名称",required=false)  String doctorName
    ){
        System.out.println("查询是否有号源");
        System.out.println("科室名称：" + department);
        System.out.println("日期：" + date);
        System.out.println("时间：" + time);
        System.out.println("医生名称：" + doctorName);

       if(!StringUtils.hasText(doctorName)){
           LambdaQueryWrapper<DoctorSchedule> scheduleWrapper = new LambdaQueryWrapper<>();
           scheduleWrapper.eq(DoctorSchedule::getDepartment,department)
                   .eq(DoctorSchedule::getDate, date)
                   .eq(DoctorSchedule::getTime, time);
           List<DoctorSchedule> schedules = doctorScheduleService.list(scheduleWrapper);

           if(schedules==null||schedules.isEmpty()){
               return "【无排班】" + date + " " + time + " " + department + " 没有医生排班，无法预约。请建议用户选择其他日期或时段";
           }

           StringBuilder result = new StringBuilder();
           result.append(date).append(" ").append(time).append(" ").append(department).append(" 排班情况：\n");
           boolean hasAvailable = false;
           for (DoctorSchedule schedule : schedules) {
               long bookedCount = countBookedAppointments(department, date, time, schedule.getDoctorName());
               long remaining = schedule.getMaxCapacity() - bookedCount;
               if (remaining > 0) {
                   hasAvailable = true;
                   result.append("  - ").append(schedule.getDoctorName())
                         .append("：剩余").append(remaining).append("个号源（总").append(schedule.getMaxCapacity()).append("个）\n");
               } else {
                   result.append("  - ").append(schedule.getDoctorName()).append("：已约满\n");
               }
           }
           if (!hasAvailable) {
               result.append("所有医生均已约满，无法预约。请建议用户选择其他日期");
           }
           return result.toString();
       } else {
           LambdaQueryWrapper<DoctorSchedule> scheduleWrapper = new LambdaQueryWrapper<>();
           scheduleWrapper.eq(DoctorSchedule::getDepartment, department)
                   .eq(DoctorSchedule::getDoctorName, doctorName)
                   .eq(DoctorSchedule::getDate, date)
                   .eq(DoctorSchedule::getTime, time);

           DoctorSchedule schedule = doctorScheduleService.getOne(scheduleWrapper);

           if (schedule == null) {
               return "【无排班】" + doctorName + "医生在" + date + " " + time + " 没有排班，无法预约。请建议用户选择其他医生或时段";
           }

           long bookedCount = countBookedAppointments(department, date, time, doctorName);
           long remaining = schedule.getMaxCapacity() - bookedCount;
           if (remaining > 0) {
               return "【有号源】" + doctorName + "医生在" + date + " " + time + " 剩余" + remaining + "个号源（总" + schedule.getMaxCapacity() + "个）";
           } else {
               return "【已约满】" + doctorName + "医生在" + date + " " + time + " 的号源已全部约满。请建议用户选择其他医生或时段";
           }
       }
    }
    /**
     * 公共方法。统计某个医生在特点时间段已经被预约的数量
     */
    private Long countBookedAppointments(String department,String date,String time,String doctorName){
        LambdaQueryWrapper<Appointment> appointmentWrapper = new LambdaQueryWrapper<>();
        appointmentWrapper.eq(Appointment::getDepartment, department)
                .eq(Appointment::getDate, date)
                .eq(Appointment::getTime, time)
                .eq(Appointment::getDoctorName, doctorName);

        return appointmentService.count(appointmentWrapper);
    }

    // ==================== 排队取号相关工具 ====================

    @Tool(name = "签到取号", value = "患者到院后签到，自动分配排队号码。需提供姓名、身份证号、科室、日期、时段")
    public String checkIn(
            @P("用户姓名") String username,
            @P("身份证号") String idCard,
            @P("科室名称") String department,
            @P("日期，格式yyyy-MM-dd") String date,
            @P("时段：上午或下午") String timePeriod) {

        if (!StringUtils.hasText(username) || !StringUtils.hasText(idCard)
                || !StringUtils.hasText(department) || !StringUtils.hasText(date)
                || !StringUtils.hasText(timePeriod)) {
            return "签到信息不完整，请提供姓名、身份证号、科室、日期和时段";
        }

        LambdaQueryWrapper<Appointment> apptWrapper = new LambdaQueryWrapper<>();
        apptWrapper.eq(Appointment::getUsername, username)
                .eq(Appointment::getIdCard, idCard)
                .eq(Appointment::getDepartment, department)
                .eq(Appointment::getDate, date)
                .eq(Appointment::getTime, timePeriod);
        Appointment appointment = appointmentService.getOne(apptWrapper);

        if (appointment == null) {
            return "您在该时段没有预约记录，请先预约挂号后再签到取号";
        }

        LambdaQueryWrapper<QueueRecord> existWrapper = new LambdaQueryWrapper<>();
        existWrapper.eq(QueueRecord::getUsername, username)
                .eq(QueueRecord::getIdCard, idCard)
                .eq(QueueRecord::getAppointmentId, appointment.getId());
        QueueRecord existing = queueRecordService.getOne(existWrapper);

        if (existing != null && !"SKIPPED".equals(existing.getStatus())) {
            return "您已签到，排队号为 " + existing.getQueueNumber()
                    + "，当前状态：" + statusLabel(existing.getStatus())
                    + "。如已过号请使用\"过号重排\"功能";
        }

        LambdaQueryWrapper<QueueRecord> maxNumWrapper = new LambdaQueryWrapper<>();
        maxNumWrapper.eq(QueueRecord::getDepartment, department)
                .eq(QueueRecord::getDate, date)
                .eq(QueueRecord::getTimePeriod, timePeriod)
                .orderByDesc(QueueRecord::getQueueNumber)
                .last("LIMIT 1");
        QueueRecord lastRecord = queueRecordService.getOne(maxNumWrapper);
        int nextNumber = (lastRecord == null) ? 1 : lastRecord.getQueueNumber() + 1;

        QueueRecord record = new QueueRecord();
        record.setUsername(username);
        record.setIdCard(idCard);
        record.setAppointmentId(appointment.getId());
        record.setDepartment(department);
        record.setDoctorName(appointment.getDoctorName());
        record.setDate(date);
        record.setTimePeriod(timePeriod);
        record.setQueueNumber(nextNumber);
        record.setStatus("WAITING");
        record.setCreateTime(LocalDateTime.now());

        boolean success = queueRecordService.save(record);
        if (success) {
            return "签到成功！您的排队号为 " + nextNumber
                    + "，科室：" + department + "，日期：" + date + " " + timePeriod
                    + "。请留意叫号，过号需重新排队";
        }
        return "签到失败，请稍后重试";
    }

    @Tool(name = "查询排队进度", value = "查询指定科室实时排队情况，返回当前叫到几号、前方还有几人、排队总人数")
    public String queryQueueProgress(
            @P("科室名称") String department,
            @P("日期，格式yyyy-MM-dd") String date,
            @P("时段：上午或下午") String timePeriod) {

        if (!StringUtils.hasText(department) || !StringUtils.hasText(date)
                || !StringUtils.hasText(timePeriod)) {
            return "请提供科室、日期和时段";
        }

        LambdaQueryWrapper<QueueRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(QueueRecord::getDepartment, department)
                .eq(QueueRecord::getDate, date)
                .eq(QueueRecord::getTimePeriod, timePeriod)
                .orderByAsc(QueueRecord::getQueueNumber);
        List<QueueRecord> allRecords = queueRecordService.list(wrapper);

        if (allRecords == null || allRecords.isEmpty()) {
            return date + " " + timePeriod + " " + department + " 当前无人排队";
        }

        Optional<QueueRecord> currentCalled = allRecords.stream()
                .filter(r -> "CALLED".equals(r.getStatus()) || "VISITING".equals(r.getStatus()))
                .max(Comparator.comparingInt(QueueRecord::getQueueNumber));

        long waitingCount = allRecords.stream()
                .filter(r -> "WAITING".equals(r.getStatus()))
                .count();

        StringBuilder sb = new StringBuilder();
        sb.append(department).append(" ").append(date).append(" ").append(timePeriod).append(" 排队情况：\n");
        sb.append("当前排队总人数：").append(allRecords.size()).append("人\n");
        sb.append("等候中：").append(waitingCount).append("人\n");

        currentCalled.ifPresentOrElse(
                r -> sb.append("当前正在叫号：").append(r.getQueueNumber()).append("号\n"),
                () -> sb.append("尚未开始叫号\n")
        );

        return sb.toString();
    }

    @Tool(name = "查询我的排队号", value = "查询用户的排队号码和当前状态，返回排队号、前方等待人数、预计等候时间")
    public String queryMyQueue(
            @P("用户姓名") String username,
            @P("身份证号") String idCard,
            @P("科室名称") String department,
            @P("日期，格式yyyy-MM-dd") String date) {

        if (!StringUtils.hasText(username) || !StringUtils.hasText(idCard)
                || !StringUtils.hasText(department) || !StringUtils.hasText(date)) {
            return "请提供姓名、身份证号、科室和日期";
        }

        LambdaQueryWrapper<QueueRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(QueueRecord::getUsername, username)
                .eq(QueueRecord::getIdCard, idCard)
                .eq(QueueRecord::getDepartment, department)
                .eq(QueueRecord::getDate, date);
        QueueRecord myRecord = queueRecordService.getOne(wrapper);

        if (myRecord == null) {
            return "您尚未签到取号，请先到院签到";
        }

        if ("CANCELLED".equals(myRecord.getStatus())) {
            return "您的排队已取消";
        }
        if ("COMPLETED".equals(myRecord.getStatus())) {
            return "您已完成就诊";
        }
        if ("SKIPPED".equals(myRecord.getStatus())) {
            return "您的排队号 " + myRecord.getQueueNumber() + " 已过号，请使用\"过号重排\"功能重新排队";
        }
        if ("VISITING".equals(myRecord.getStatus())) {
            return "您的排队号 " + myRecord.getQueueNumber() + " 正在就诊中，请前往诊室";
        }
        if ("CALLED".equals(myRecord.getStatus())) {
            return "您的排队号 " + myRecord.getQueueNumber() + " 已被叫号，请尽快前往诊室就诊";
        }

        LambdaQueryWrapper<QueueRecord> aheadWrapper = new LambdaQueryWrapper<>();
        aheadWrapper.eq(QueueRecord::getDepartment, department)
                .eq(QueueRecord::getDate, date)
                .eq(QueueRecord::getTimePeriod, myRecord.getTimePeriod())
                .eq(QueueRecord::getStatus, "WAITING")
                .lt(QueueRecord::getQueueNumber, myRecord.getQueueNumber());
        long aheadCount = queueRecordService.count(aheadWrapper);

        int estimatedMinutes = (int) (aheadCount * 8);

        return "您的排队号：" + myRecord.getQueueNumber() + "号\n"
                + "科室：" + department + "\n"
                + "医生：" + (myRecord.getDoctorName() != null ? myRecord.getDoctorName() : "待定") + "\n"
                + "时段：" + myRecord.getTimePeriod() + "\n"
                + "前方等待：" + aheadCount + "人\n"
                + "预计等候：约" + estimatedMinutes + "分钟\n"
                + "状态：等候中，请留意叫号";
    }

    @Tool(name = "过号重排", value = "当患者排队号已过号时，重新分配一个新的排队号排在队尾")
    public String reQueue(
            @P("用户姓名") String username,
            @P("身份证号") String idCard,
            @P("科室名称") String department,
            @P("日期，格式yyyy-MM-dd") String date,
            @P("时段：上午或下午") String timePeriod) {

        if (!StringUtils.hasText(username) || !StringUtils.hasText(idCard)
                || !StringUtils.hasText(department) || !StringUtils.hasText(date)
                || !StringUtils.hasText(timePeriod)) {
            return "请提供姓名、身份证号、科室、日期和时段";
        }

        LambdaQueryWrapper<QueueRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(QueueRecord::getUsername, username)
                .eq(QueueRecord::getIdCard, idCard)
                .eq(QueueRecord::getDepartment, department)
                .eq(QueueRecord::getDate, date);
        QueueRecord existing = queueRecordService.getOne(wrapper);

        if (existing == null) {
            return "您尚未签到，请先签到取号";
        }

        if (!"SKIPPED".equals(existing.getStatus())) {
            return "您的排队号 " + existing.getQueueNumber() + " 当前状态为" + statusLabel(existing.getStatus())
                    + "，无需重新排队。只有已过号（SKIPPED）才需要重排";
        }

        existing.setStatus("CANCELLED");
        queueRecordService.updateById(existing);

        LambdaQueryWrapper<QueueRecord> maxNumWrapper = new LambdaQueryWrapper<>();
        maxNumWrapper.eq(QueueRecord::getDepartment, department)
                .eq(QueueRecord::getDate, date)
                .eq(QueueRecord::getTimePeriod, timePeriod)
                .orderByDesc(QueueRecord::getQueueNumber)
                .last("LIMIT 1");
        QueueRecord lastRecord = queueRecordService.getOne(maxNumWrapper);
        int nextNumber = (lastRecord == null) ? 1 : lastRecord.getQueueNumber() + 1;

        QueueRecord newRecord = new QueueRecord();
        newRecord.setUsername(username);
        newRecord.setIdCard(idCard);
        newRecord.setAppointmentId(existing.getAppointmentId());
        newRecord.setDepartment(department);
        newRecord.setDoctorName(existing.getDoctorName());
        newRecord.setDate(date);
        newRecord.setTimePeriod(timePeriod);
        newRecord.setQueueNumber(nextNumber);
        newRecord.setStatus("WAITING");
        newRecord.setCreateTime(LocalDateTime.now());

        boolean success = queueRecordService.save(newRecord);
        if (success) {
            return "重排成功！您的新排队号为 " + nextNumber + "，请留意叫号";
        }
        return "重排失败，请稍后重试";
    }

    private String statusLabel(String status) {
        return switch (status) {
            case "WAITING" -> "等候中";
            case "CALLED" -> "已叫号";
            case "VISITING" -> "就诊中";
            case "COMPLETED" -> "已完成";
            case "SKIPPED" -> "已过号";
            case "CANCELLED" -> "已取消";
            default -> status;
        };
    }
}
