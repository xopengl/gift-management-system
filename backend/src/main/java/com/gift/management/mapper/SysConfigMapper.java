package com.gift.management.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gift.management.entity.SysConfig;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 系统配置Mapper
 */
public interface SysConfigMapper extends BaseMapper<SysConfig> {

    /**
     * 根据配置键查询配置值
     */
    @Select("SELECT config_value FROM sys_config WHERE config_key = #{configKey}")
    String selectValueByKey(@Param("configKey") String configKey);
}
