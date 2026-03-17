package com.Hqm.MyUser.mapper;

import com.Hqm.MyUser.bean.TUser;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 用户表 Mapper 接口
 * </p>
 *
 * @author Hqm
 * @since 2026-01-10
 */
@Mapper
public interface UserMapper extends BaseMapper<TUser> {

}
