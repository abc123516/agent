package com.tuan.javaailangchain4j.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tuan.javaailangchain4j.mapper.QueueRecordMapper;
import com.tuan.javaailangchain4j.pojo.QueueRecord;
import com.tuan.javaailangchain4j.service.QueueRecordService;
import org.springframework.stereotype.Service;

@Service
public class QueueRecordServiceImpl extends ServiceImpl<QueueRecordMapper, QueueRecord>
        implements QueueRecordService {
}
