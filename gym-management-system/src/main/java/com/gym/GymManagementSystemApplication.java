package com.gym;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication
@MapperScan("com.gym.mapper")               // MyBatis 扫描 Mapper
@EnableTransactionManagement                 // 开启事务支持
@EnableCaching                                // 开启缓存支持
public class GymManagementSystemApplication {
    public static void main(String[] args) {
        SpringApplication.run(GymManagementSystemApplication.class, args);
    }
}