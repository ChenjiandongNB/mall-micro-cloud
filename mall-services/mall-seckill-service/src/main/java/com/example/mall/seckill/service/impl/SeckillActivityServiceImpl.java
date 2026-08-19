package com.example.mall.seckill.service.impl;

import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.mall.common.util.JsonUtils;
import com.example.mall.seckill.entity.SeckillActivity;
import com.example.mall.api.seckill.dto.SeckillActivityDTO;
import com.example.mall.seckill.mapper.SeckillActivityMapper;
import com.example.mall.seckill.service.ISeckillActivityService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author zhangsan
 * @since 2026-08-14
 */
@Service
public class SeckillActivityServiceImpl extends ServiceImpl<SeckillActivityMapper, SeckillActivity> implements ISeckillActivityService {
    @Override
    public List<SeckillActivityDTO> listActivity() {
        LambdaQueryChainWrapper<SeckillActivity> wrapper = new LambdaQueryChainWrapper<>(baseMapper);
        List<SeckillActivity> list = wrapper
                // 展示未结束的活动
                .gt(SeckillActivity::getEndTime, LocalDateTime.now())
                .orderByAsc(SeckillActivity::getStartTime)
                .last("limit 5") // 最多显示5条
                .list();
        return JsonUtils.toList(list, SeckillActivityDTO.class);
    }
    @Override
    public List<SeckillActivityDTO> listAllByToday() {
        LambdaQueryChainWrapper<SeckillActivity> wrapper = new LambdaQueryChainWrapper<>(baseMapper);
        // 当天的一天的起止时间
        LocalDateTime startTime = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        LocalDateTime endTime = LocalDateTime.now().withHour(23).withMinute(59).withSecond(59);
        List<SeckillActivity> list = wrapper
                .between(SeckillActivity::getStartTime,
                        startTime, endTime)
                .list();
        return JsonUtils.toList(list, SeckillActivityDTO.class);
    }

}
