package com.datalabel;

import com.datalabel.entity.ApiPermission;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class ApiPermissionControllerLogTest extends BaseControllerLogTest {

    @Test
    @DisplayName("测试API权限新增接口 - 验证操作日志和API耗时")
    public void testSaveApiPermissionLog() throws Exception {
        System.out.println("\n=== 测试API权限新增接口测试开始 ===");

        ApiPermission api = new ApiPermission();
        api.setName("测试API权限_" + System.currentTimeMillis());
        api.setCode("api:test:" + System.currentTimeMillis());
        api.setDescription("测试API权限描述");
        api.setMenuId(1L);

        mockMvc.perform(post("/api/permission/save")
                .session(session)
                .contentType("application/json")
                .content(asJsonString(api)))
                .andExpect(status().isOk());

        printLogs();

        assertOperationLogExists();
        assertApiTimeLogExists("/api/permission/save");

        System.out.println("=== API权限新增接口测试结束 ===\n");
    }

    @Test
    @DisplayName("测试API权限删除接口 - 验证API耗时")
    public void testDeleteApiPermissionLog() throws Exception {
        System.out.println("\n=== 测试API权限删除接口测试开始 ===");

        mockMvc.perform(delete("/api/permission/999")
                .session(session))
                .andExpect(status().isOk());

        printLogs();

        assertApiTimeLogExists("/api/permission/999");

        System.out.println("=== API权限删除接口测试结束 ===\n");
    }

    @Test
    @DisplayName("测试API权限查询接口 - 验证API耗时")
    public void testListApiPermissionLog() throws Exception {
        System.out.println("\n=== 测试API权限查询接口测试开始 ===");

        mockMvc.perform(get("/api/permission/list")
                .session(session))
                .andExpect(status().isOk());

        printLogs();

        assertApiTimeLogExists("/api/permission/list");

        System.out.println("=== API权限查询接口测试结束 ===\n");
    }

    @Test
    @DisplayName("测试API权限按菜单查询接口 - 验证API耗时")
    public void testGetByMenuIdLog() throws Exception {
        System.out.println("\n=== 测试API权限按菜单查询接口测试开始 ===");

        mockMvc.perform(get("/api/permission/menu/1")
                .session(session))
                .andExpect(status().isOk());

        printLogs();

        assertApiTimeLogExists("/api/permission/menu/1");

        System.out.println("=== API权限按菜单查询接口测试结束 ===\n");
    }
}
