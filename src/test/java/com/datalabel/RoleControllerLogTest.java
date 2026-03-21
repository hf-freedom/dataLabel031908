package com.datalabel;

import com.datalabel.entity.Role;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class RoleControllerLogTest extends BaseControllerLogTest {

    @Test
    @DisplayName("测试角色新增接口 - 验证操作日志和API耗时")
    public void testSaveRoleLog() throws Exception {
        System.out.println("\n=== 测试角色新增接口测试开始 ===");

        Role role = new Role();
        role.setName("测试角色_" + System.currentTimeMillis());
        role.setCode("TEST_ROLE_" + System.currentTimeMillis());
        role.setDescription("测试角色描述");

        mockMvc.perform(post("/api/role/save")
                .session(session)
                .contentType("application/json")
                .content(asJsonString(role)))
                .andExpect(status().isOk());

        printLogs();

        assertOperationLogExists();
        assertApiTimeLogExists("/api/role/save");

        System.out.println("=== 角色新增接口测试结束 ===\n");
    }

    @Test
    @DisplayName("测试角色删除接口 - 验证API耗时")
    public void testDeleteRoleLog() throws Exception {
        System.out.println("\n=== 测试角色删除接口测试开始 ===");

        mockMvc.perform(delete("/api/role/999")
                .session(session))
                .andExpect(status().isOk());

        printLogs();

        assertApiTimeLogExists("/api/role/999");

        System.out.println("=== 角色删除接口测试结束 ===\n");
    }

    @Test
    @DisplayName("测试角色查询接口 - 验证API耗时")
    public void testListRoleLog() throws Exception {
        System.out.println("\n=== 测试角色查询接口测试开始 ===");

        mockMvc.perform(get("/api/role/list")
                .session(session))
                .andExpect(status().isOk());

        printLogs();

        assertApiTimeLogExists("/api/role/list");

        System.out.println("=== 角色查询接口测试结束 ===\n");
    }

    @Test
    @DisplayName("测试角色绑定菜单接口 - 验证API耗时")
    public void testBindMenusLog() throws Exception {
        System.out.println("\n=== 测试角色绑定菜单接口测试开始 ===");

        mockMvc.perform(post("/api/role/1/menus")
                .session(session)
                .contentType("application/json")
                .content("[1,2,3]"))
                .andExpect(status().isOk());

        printLogs();

        assertApiTimeLogExists("/api/role/1/menus");

        System.out.println("=== 角色绑定菜单接口测试结束 ===\n");
    }
}
