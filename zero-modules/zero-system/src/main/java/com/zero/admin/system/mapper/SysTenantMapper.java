package com.zero.admin.system.mapper;

import com.zero.admin.base.mybatis.core.mapper.BaseMapperPlus;
import com.zero.admin.system.domain.SysTenant;
import com.zero.admin.system.domain.vo.SysTenantOptionVo;
import com.zero.admin.system.domain.vo.SysTenantVo;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 租户Mapper接口
 *
 * @author Akai
 */
public interface SysTenantMapper extends BaseMapperPlus<SysTenant, SysTenantVo> {

    @Select("""
        select tenant_id as tenantId, company_name as companyName
        from sys_tenant
        where del_flag = '0'
          and (#{keyword} = ''
               or tenant_id ilike concat('%', #{keyword}, '%')
               or company_name ilike concat('%', #{keyword}, '%'))
        order by case when tenant_id = #{keyword} then 0
                      when tenant_id ilike concat(#{keyword}, '%') then 1
                      else 2 end,
                 tenant_id
        limit 20
        """)
    List<SysTenantOptionVo> searchOptions(@Param("keyword") String keyword);

}
