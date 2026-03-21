package com.datalabel;

import com.datalabel.entity.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class UserControllerLogTest extends BaseControllerLogTest {

    @Test
    @DisplayName("测试用户新增接口 - 验证操作日志和API耗时")
    public void testSaveUserLog() throws Exception {
        System.out.println("\n=== 测试用户新增接口测试开始 ===");

        User user = new User();
        user.setUsername("testuser_" + System.currentTimeMillis());
        user.setPassword("123456");
        user.setRealName("测试用户");
        user.setUserType(0);

        mockMvc.perform(post("/api/user/save")
                .session(session)
                .contentType("application/json")
                .content(asJsonString(user)))
                .andExpect(status().isOk());

        printLogs();

        assertOperationLogExists();
        assertApiTimeLogExists("/api/user/save");

        System.out.println("=== 用户新增接口测试结束 ===\n");
    }

    @Test
    @DisplayName("测试用户更新接口 - 验证操作日志和API耗时")
    public void testUpdateUserLog() throws Exception {
        System.out.println("\n=== 测试用户更新接口测试开始 ===");

        User user = new User();
        user.setId(1L);
        user.setUsername("admin");
        user.setPassword("admin123");
        user.setRealName("管理员更新");
        user.setUserType(1);

        mockMvc.perform(post("/api/user/update")
                .session(session)
                .contentType("application/json")
                .content(asJsonString(user)))
                .andExpect(status().isOk());

        printLogs();

        assertOperationLogExists();
        assertApiTimeLogExists("/api/user/update");

        System.out.println("=== 用户更新接口测试结束 ===\n");
    }

    @Test
    @DisplayName("测试用户删除接口 - 验证API耗时")
    public void testDeleteUserLog() throws Exception {
        System.out.println("\n=== 测试用户删除接口测试开始 ===");

        mockMvc.perform(delete("/api/user/999")
                .session(session))
                .andExpect(status().isOk());

        printLogs();

        assertApiTimeLogExists("/api/user/999");

        System.out.println("=== 用户删除接口测试结束 ===\n");
    }

    @Test
    @DisplayName("测试用户查询接口 - 验证API耗时")
    public void testListUserLog() throws Exception {
        System.out.println("\n=== 测试用户查询接口测试开始 ===");

        mockMvc.perform(get("/api/user/list")
                .session(session))
                .andExpect(status().isOk());

        printLogs();

        assertApiTimeLogExists("/api/user/list");

        System.out.println("=== 用户查询接口测试结束 ===\n");
    }

    @Test
    @DisplayName("测试用户绑定角色接口 - 验证操作日志和API耗时")
    public void testBindRoleLog() throws Exception {
        System.out.println("\n=== 测试用户绑定角色接口测试开始 ===");

        mockMvc.perform(post("/api/user/bindRole")
                .session(session)
                .param("userId", "1")
                .param("roleId", "1"))
                .andExpect(status().isOk());

        printLogs();

        assertOperationLogExists();
        assertApiTimeLogExists("/api/user/bindRole");

        System.out.println("=== 用户绑定角色接口测试结束 ===\n");
    }
}
