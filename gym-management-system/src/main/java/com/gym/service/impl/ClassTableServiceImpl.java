package com.gym.service.impl;

import com.gym.mapper.ClassTableMapper;
import com.gym.pojo.ClassTable;
import com.gym.service.ClassTableService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ClassTableServiceImpl implements ClassTableService {

    @Autowired
    private ClassTableMapper classTableMapper;

    // 查询所有课程 —— 放入缓存
    @Override
    @Cacheable(value = "classTables")
    public List<ClassTable> findAll() {
        return classTableMapper.findAll();
    }

    // 添加课程 —— 清除缓存
    @Override
    @CacheEvict(value = "classTables", allEntries = true)
    public Boolean insertClass(ClassTable classTable) {
        return classTableMapper.insertClass(classTable);
    }

    // 单独删除课程 —— 清除缓存
    @Override
    @CacheEvict(value = "classTables", allEntries = true)
    public Boolean deleteClassByClassId(Integer classId) {
        return classTableMapper.deleteClassByClassId(classId);
    }

    // 根据 id 查询单个课程 —— 不缓存
    @Override
    public ClassTable selectByClassId(Integer classId) {
        return classTableMapper.selectByClassId(classId);
    }

    @Override
    public Boolean deleteOrderByClassId(Integer classId) {
        return classTableMapper.deleteOrderByClassId(classId);
    }

    // 合并事务删除课程和订单 —— 同时清除缓存
    @Override
    @Transactional
    @CacheEvict(value = "classTables", allEntries = true)
    public Boolean deleteClassAndOrders(Integer classId) {
        classTableMapper.deleteOrderByClassId(classId);  // 先删订单
        return classTableMapper.deleteClassByClassId(classId); // 再删课程
    }
}