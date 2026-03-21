package com.datalabel;

import com.alibaba.fastjson.JSON;
import com.datalabel.entity.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;

@SpringBootTest
@AutoConfigureMockMvc
public class ModuleLogAndTimeTest {

    @Autowired
    private MockMvc mockMvc;

    private MockHttpSession session;
    private ListAppender<ILoggingEvent> listAppender;

    @BeforeEach
    void setUp() {
        // 设置日志捕获器
        LoggerContext loggerContext = (LoggerContext) LoggerFactory.getILoggerFactory();
        Logger rootLogger = loggerContext.getLogger("com.datalabel");
        listAppender = new ListAppender<>();
        listAppender.setContext(loggerContext);
        listAppender.start();
        rootLogger.addAppender(listAppender);

        // 创建模拟用户会话 - 使用管理员用户
        session = new MockHttpSession();
        User adminUser = new User();
        adminUser.setId(1L);
        adminUser.setUsername("admin");
        adminUser.setPassword("admin");
        adminUser.setRealName("管理员");
        adminUser.setUserType(1); // 管理员类型
        adminUser.setRoleId(1L);
        adminUser.setOrganizationId(1L);
        session.setAttribute("currentUser", adminUser);
    }

    // ==================== 辅助方法 ====================

    /**
     * 检查日志中是否包含操作日志
     */
    private boolean containsOperationLog(String operationType, String description) {
        List<ILoggingEvent> logsList = listAppender.list;
        for (ILoggingEvent event : logsList) {
            String message = event.getFormattedMessage();
            if (message.contains("[操作日志]") && 
                message.contains("操作类型=" + operationType) &&
                message.contains("操作描述=" + description)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 检查日志中是否包含API耗时日志
     */
    private boolean containsApiTimeLog(String uri) {
        List<ILoggingEvent> logsList = listAppender.list;
        for (ILoggingEvent event : logsList) {
            String message = event.getFormattedMessage();
            if (message.contains("[API耗时]") && message.contains("URI=" + uri)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 清空日志列表
     */
    private void clearLogs() {
        listAppender.list.clear();
    }

    // ==================== 用户模块测试 ====================

    @Test
    @DisplayName("用户模块-保存用户接口：验证操作日志和API耗时")
    void testUserSaveLogsApiTime() throws Exception {
        clearLogs();

        User user = new User();
        user.setUsername("testuser" + System.currentTimeMillis());
        user.setPassword("password");
        user.setRealName("测试用户");
        user.setEmail("test@test.com");
        user.setPhone("13800138000");
        user.setUserType(0);
        user.setOrganizationId(1L);

        MvcResult result = mockMvc.perform(post("/api/user/save")
                .session(session)
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON.toJSONString(user)))
                .andExpect(status().isOk())
                .andReturn();

        // 验证API耗时日志
        assertTrue(containsApiTimeLog("/api/user/save"), 
            "用户保存接口应该记录API耗时日志");

        // 验证操作日志
        assertTrue(containsOperationLog("新增/修改", "保存用户"), 
            "用户保存操作应该记录操作日志");

        System.out.println("=== 用户保存接口测试通过 ===");
        System.out.println("API耗时日志: " + containsApiTimeLog("/api/user/save"));
        System.out.println("操作日志: " + containsOperationLog("新增/修改", "保存用户"));
    }

    @Test
    @DisplayName("用户模块-更新用户接口：验证操作日志和API耗时")
    void testUserUpdateLogsApiTime() throws Exception {
        clearLogs();

        User user = new User();
        user.setId(1L);
        user.setUsername("admin");
        user.setRealName("管理员更新");
        user.setEmail("admin@updated.com");
        user.setPhone("13900139000");

        MvcResult result = mockMvc.perform(post("/api/user/update")
                .session(session)
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON.toJSONString(user)))
                .andExpect(status().isOk())
                .andReturn();

        // 验证API耗时日志
        assertTrue(containsApiTimeLog("/api/user/update"), 
            "用户更新接口应该记录API耗时日志");

        // 验证操作日志
        assertTrue(containsOperationLog("修改", "更新用户"), 
            "用户更新操作应该记录操作日志");

        System.out.println("=== 用户更新接口测试通过 ===");
    }

    @Test
    @DisplayName("用户模块-删除用户接口：验证操作日志和API耗时")
    void testUserDeleteLogsApiTime() throws Exception {
        clearLogs();

        // 先创建一个用户，然后删除
        User user = new User();
        user.setUsername("deleteuser" + System.currentTimeMillis());
        user.setPassword("password");
        user.setRealName("待删除用户");
        user.setUserType(0);

        MvcResult saveResult = mockMvc.perform(post("/api/user/save")
                .session(session)
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON.toJSONString(user)))
                .andExpect(status().isOk())
                .andReturn();

        clearLogs();

        // 删除用户
        MvcResult result = mockMvc.perform(delete("/api/user/999")
                .session(session))
                .andExpect(status().isOk())
                .andReturn();

        // 验证API耗时日志
        assertTrue(containsApiTimeLog("/api/user/999"), 
            "用户删除接口应该记录API耗时日志");

        // 验证操作日志
        assertTrue(containsOperationLog("删除", "删除用户"), 
            "用户删除操作应该记录操作日志");

        System.out.println("=== 用户删除接口测试通过 ===");
    }

    @Test
    @DisplayName("用户模块-查询用户列表接口：验证API耗时")
    void testUserListApiTime() throws Exception {
        clearLogs();

        MvcResult result = mockMvc.perform(get("/api/user/list")
                .session(session))
                .andExpect(status().isOk())
                .andReturn();

        // 验证API耗时日志
        assertTrue(containsApiTimeLog("/api/user/list"), 
            "用户列表接口应该记录API耗时日志");

        System.out.println("=== 用户列表接口测试通过 ===");
    }

    // ==================== 组织机构模块测试 ====================

    @Test
    @DisplayName("组织机构模块-保存组织机构接口：验证操作日志和API耗时")
    void testOrgSaveLogsApiTime() throws Exception {
        clearLogs();

        Organization org = new Organization();
        org.setName("测试机构" + System.currentTimeMillis());
        org.setCode("TEST_ORG_" + System.currentTimeMillis());
        org.setParentId(0L);
        org.setLevel(1);
        org.setDescription("测试组织机构");

        MvcResult result = mockMvc.perform(post("/api/org/save")
                .session(session)
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON.toJSONString(org)))
                .andExpect(status().isOk())
                .andReturn();

        // 验证API耗时日志
        assertTrue(containsApiTimeLog("/api/org/save"), 
            "组织机构保存接口应该记录API耗时日志");

        // 验证操作日志
        assertTrue(containsOperationLog("新增/修改", "保存组织机构"), 
            "组织机构保存操作应该记录操作日志");

        System.out.println("=== 组织机构保存接口测试通过 ===");
    }

    @Test
    @DisplayName("组织机构模块-删除组织机构接口：验证操作日志和API耗时")
    void testOrgDeleteLogsApiTime() throws Exception {
        clearLogs();

        MvcResult result = mockMvc.perform(delete("/api/org/999")
                .session(session))
                .andExpect(status().isOk())
                .andReturn();

        // 验证API耗时日志
        assertTrue(containsApiTimeLog("/api/org/999"), 
            "组织机构删除接口应该记录API耗时日志");

        // 验证操作日志
        assertTrue(containsOperationLog("删除", "删除组织机构"), 
            "组织机构删除操作应该记录操作日志");

        System.out.println("=== 组织机构删除接口测试通过 ===");
    }

    @Test
    @DisplayName("组织机构模块-查询组织机构列表接口：验证API耗时")
    void testOrgListApiTime() throws Exception {
        clearLogs();

        MvcResult result = mockMvc.perform(get("/api/org/list")
                .session(session))
                .andExpect(status().isOk())
                .andReturn();

        // 验证API耗时日志
        assertTrue(containsApiTimeLog("/api/org/list"), 
            "组织机构列表接口应该记录API耗时日志");

        System.out.println("=== 组织机构列表接口测试通过 ===");
    }

    // ==================== 角色模块测试 ====================

    @Test
    @DisplayName("角色模块-保存角色接口：验证操作日志和API耗时")
    void testRoleSaveLogsApiTime() throws Exception {
        clearLogs();

        Role role = new Role();
        role.setName("测试角色" + System.currentTimeMillis());
        role.setCode("TEST_ROLE_" + System.currentTimeMillis());
        role.setDescription("测试角色描述");

        MvcResult result = mockMvc.perform(post("/api/role/save")
                .session(session)
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON.toJSONString(role)))
                .andExpect(status().isOk())
                .andReturn();

        // 验证API耗时日志
        assertTrue(containsApiTimeLog("/api/role/save"), 
            "角色保存接口应该记录API耗时日志");

        // 验证操作日志
        assertTrue(containsOperationLog("新增/修改", "保存角色"), 
            "角色保存操作应该记录操作日志");

        System.out.println("=== 角色保存接口测试通过 ===");
    }

    @Test
    @DisplayName("角色模块-删除角色接口：验证操作日志和API耗时")
    void testRoleDeleteLogsApiTime() throws Exception {
        clearLogs();

        MvcResult result = mockMvc.perform(delete("/api/role/999")
                .session(session))
                .andExpect(status().isOk())
                .andReturn();

        // 验证API耗时日志
        assertTrue(containsApiTimeLog("/api/role/999"), 
            "角色删除接口应该记录API耗时日志");

        // 验证操作日志
        assertTrue(containsOperationLog("删除", "删除角色"), 
            "角色删除操作应该记录操作日志");

        System.out.println("=== 角色删除接口测试通过 ===");
    }

    @Test
    @DisplayName("角色模块-查询角色列表接口：验证API耗时")
    void testRoleListApiTime() throws Exception {
        clearLogs();

        MvcResult result = mockMvc.perform(get("/api/role/list")
                .session(session))
                .andExpect(status().isOk())
                .andReturn();

        // 验证API耗时日志
        assertTrue(containsApiTimeLog("/api/role/list"), 
            "角色列表接口应该记录API耗时日志");

        System.out.println("=== 角色列表接口测试通过 ===");
    }

    // ==================== 菜单模块测试 ====================

    @Test
    @DisplayName("菜单模块-保存菜单接口：验证操作日志和API耗时")
    void testMenuSaveLogsApiTime() throws Exception {
        clearLogs();

        Menu menu = new Menu();
        menu.setName("测试菜单" + System.currentTimeMillis());
        menu.setCode("TEST_MENU_" + System.currentTimeMillis());
        menu.setPath("/test/menu");
        menu.setParentId(0L);
        menu.setSort(1);
        menu.setMenuType(1);
        menu.setIcon("icon-test");
        menu.setStatus(1);

        MvcResult result = mockMvc.perform(post("/api/menu/save")
                .session(session)
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON.toJSONString(menu)))
                .andExpect(status().isOk())
                .andReturn();

        // 验证API耗时日志
        assertTrue(containsApiTimeLog("/api/menu/save"), 
            "菜单保存接口应该记录API耗时日志");

        // 验证操作日志
        assertTrue(containsOperationLog("新增/修改", "保存菜单"), 
            "菜单保存操作应该记录操作日志");

        System.out.println("=== 菜单保存接口测试通过 ===");
    }

    @Test
    @DisplayName("菜单模块-删除菜单接口：验证操作日志和API耗时")
    void testMenuDeleteLogsApiTime() throws Exception {
        clearLogs();

        MvcResult result = mockMvc.perform(delete("/api/menu/999")
                .session(session))
                .andExpect(status().isOk())
                .andReturn();

        // 验证API耗时日志
        assertTrue(containsApiTimeLog("/api/menu/999"), 
            "菜单删除接口应该记录API耗时日志");

        // 验证操作日志
        assertTrue(containsOperationLog("删除", "删除菜单"), 
            "菜单删除操作应该记录操作日志");

        System.out.println("=== 菜单删除接口测试通过 ===");
    }

    @Test
    @DisplayName("菜单模块-查询菜单列表接口：验证API耗时")
    void testMenuListApiTime() throws Exception {
        clearLogs();

        MvcResult result = mockMvc.perform(get("/api/menu/list")
                .session(session))
                .andExpect(status().isOk())
                .andReturn();

        // 验证API耗时日志
        assertTrue(containsApiTimeLog("/api/menu/list"), 
            "菜单列表接口应该记录API耗时日志");

        System.out.println("=== 菜单列表接口测试通过 ===");
    }

    // ==================== API权限模块测试 ====================

    @Test
    @DisplayName("API权限模块-保存API权限接口：验证操作日志和API耗时")
    void testApiPermissionSaveLogsApiTime() throws Exception {
        clearLogs();

        ApiPermission api = new ApiPermission();
        api.setName("测试API" + System.currentTimeMillis());
        api.setCode("TEST_API_" + System.currentTimeMillis());
        api.setUrl("/api/test");
        api.setMethod("GET");
        api.setMenuId(1L);
        api.setDescription("测试API权限");

        MvcResult result = mockMvc.perform(post("/api/permission/save")
                .session(session)
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON.toJSONString(api)))
                .andExpect(status().isOk())
                .andReturn();

        // 验证API耗时日志
        assertTrue(containsApiTimeLog("/api/permission/save"), 
            "API权限保存接口应该记录API耗时日志");

        // 验证操作日志
        assertTrue(containsOperationLog("新增/修改", "保存API权限"), 
            "API权限保存操作应该记录操作日志");

        System.out.println("=== API权限保存接口测试通过 ===");
    }

    @Test
    @DisplayName("API权限模块-删除API权限接口：验证操作日志和API耗时")
    void testApiPermissionDeleteLogsApiTime() throws Exception {
        clearLogs();

        MvcResult result = mockMvc.perform(delete("/api/permission/999")
                .session(session))
                .andExpect(status().isOk())
                .andReturn();

        // 验证API耗时日志
        assertTrue(containsApiTimeLog("/api/permission/999"), 
            "API权限删除接口应该记录API耗时日志");

        // 验证操作日志
        assertTrue(containsOperationLog("删除", "删除API权限"), 
            "API权限删除操作应该记录操作日志");

        System.out.println("=== API权限删除接口测试通过 ===");
    }

    @Test
    @DisplayName("API权限模块-查询API权限列表接口：验证API耗时")
    void testApiPermissionListApiTime() throws Exception {
        clearLogs();

        MvcResult result = mockMvc.perform(get("/api/permission/list")
                .session(session))
                .andExpect(status().isOk())
                .andReturn();

        // 验证API耗时日志
        assertTrue(containsApiTimeLog("/api/permission/list"), 
            "API权限列表接口应该记录API耗时日志");

        System.out.println("=== API权限列表接口测试通过 ===");
    }

    // ==================== 登录接口测试（验证操作日志） ====================

    @Test
    @DisplayName("登录接口-验证操作日志")
    void testLoginOperationLog() throws Exception {
        clearLogs();

        MvcResult result = mockMvc.perform(post("/login")
                .param("username", "admin")
                .param("password", "admin")
                .param("userType", "1"))
                .andExpect(status().isOk())
                .andReturn();

        // 验证API耗时日志
        assertTrue(containsApiTimeLog("/login"), 
            "登录接口应该记录API耗时日志");

        // 验证操作日志 - 登录操作
        assertTrue(containsOperationLog("登录", "用户登录"), 
            "登录操作应该记录操作日志");

        System.out.println("=== 登录接口测试通过 ===");
    }

    // ==================== 综合测试：打印所有捕获的日志 ====================

    @Test
    @DisplayName("打印所有捕获的日志信息")
    void printAllLogs() {
        System.out.println("\n========== 所有捕获的日志 ==========");
        List<ILoggingEvent> logsList = listAppender.list;
        for (ILoggingEvent event : logsList) {
            System.out.println("[" + event.getLevel() + "] " + event.getFormattedMessage());
        }
        System.out.println("========== 日志打印结束 ==========\n");
    }
}
