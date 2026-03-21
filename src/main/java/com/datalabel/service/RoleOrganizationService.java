package com.datalabel.service;

import com.datalabel.annotation.OperationLog;
import com.datalabel.entity.RoleOrganization;
import com.datalabel.mapper.RoleOrganizationMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoleOrganizationService {

    @Autowired
    private RoleOrganizationMapper roleOrganizationMapper;

    public List<RoleOrganization> findByRoleId(Long roleId) {
        return roleOrganizationMapper.findByRoleId(roleId);
    }

    public List<Long> findOrgIdsByRoleId(Long roleId) {
        return roleOrganizationMapper.findOrgIdsByRoleId(roleId);
    }

    @OperationLog(value = "角色绑定组织机构", type = "绑定")
    public boolean bindOrgToRole(Long roleId, Long orgId) {
        RoleOrganization existing = roleOrganizationMapper.findByRoleIdAndOrgId(roleId, orgId);
        if (existing != null) {
            return true;
        }
        RoleOrganization roleOrg = new RoleOrganization();
        roleOrg.setRoleId(roleId);
        roleOrg.setOrganizationId(orgId);
        return roleOrganizationMapper.insert(roleOrg) > 0;
    }

    @OperationLog(value = "角色解绑组织机构", type = "解绑")
    public boolean unbindOrgFromRole(Long roleId, Long orgId) {
        RoleOrganization roleOrg = roleOrganizationMapper.findByRoleIdAndOrgId(roleId, orgId);
        if (roleOrg != null) {
            return roleOrganizationMapper.deleteById(roleOrg.getId()) > 0;
        }
        return false;
    }

    @OperationLog(value = "批量绑定角色组织机构", type = "绑定")
    public boolean bindOrgsToRole(Long roleId, List<Long> orgIds) {
        roleOrganizationMapper.deleteByRoleId(roleId);
        for (Long orgId : orgIds) {
            RoleOrganization roleOrg = new RoleOrganization();
            roleOrg.setRoleId(roleId);
            roleOrg.setOrganizationId(orgId);
            roleOrganizationMapper.insert(roleOrg);
        }
        return true;
    }

    @OperationLog(value = "删除角色组织机构绑定", type = "删除")
    public boolean deleteByRoleId(Long roleId) {
        return roleOrganizationMapper.deleteByRoleId(roleId) >= 0;
    }

    @OperationLog(value = "删除组织机构角色绑定", type = "删除")
    public boolean deleteByOrganizationId(Long orgId) {
        return roleOrganizationMapper.deleteByOrganizationId(orgId) >= 0;
    }
}
