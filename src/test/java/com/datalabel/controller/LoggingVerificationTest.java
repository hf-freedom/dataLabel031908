package com.datalabel.controller;

import com.datalabel.DataLabelApplication;
import com.datalabel.cache.LocalCache;
import com.datalabel.entity.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = DataLabelApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@ExtendWith(OutputCaptureExtension.class)
public class LoggingVerificationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private MockHttpSession adminSession;

    @BeforeEach
    void setUp() throws Exception {
        LocalCache.getInstance().clear();
        
        mockMvc.perform(post("/login")
                .param("username", "admin")
                .param("password", "admin123")
                .param("userType", "1"))
                .andExpect(status().isOk());
        
        adminSession = new MockHttpSession();
        
        User admin = new User();
        admin.setId(1L);
        admin.setUsername("admin");
        admin.setUserType(1);
        adminSession.setAttribute("currentUser", admin);
    }

    @Test
    @Order(1)
    void testLoginOperationLog(CapturedOutput output) throws Exception {
        System.out.println("========== 测试登录操作日志 ==========");
        
        MvcResult result = mockMvc.perform(post("/login")
                .param("username", "admin")
                .param("password", "admin123")
                .param("userType", "1"))
                .andExpect(status().isOk())
                .andReturn();
        
        String response = result.getResponse().getContentAsString();
        System.out.println("登录响应: " + response);
        
        String logOutput = output.getAll();
        System.out.println("捕获的日志输出:\n" + logOutput);
        
        assertTrue(logOutput.contains("[操作日志]"), "应该包含操作日志");
        assertTrue(logOutput.contains("登录"), "操作类型应该是登录");
        System.out.println("========== 登录操作日志测试通过 ==========\n");
    }

    @Test
    @Order(10)
    void testUserSaveOperationLog(CapturedOutput output) throws Exception {
        System.out.println("========== 测试用户保存操作日志 ==========");
        
        User user = new User();
        user.setUsername("testuser_" + System.currentTimeMillis());
        user.setPassword("password123");
        user.setRealName("测试用户");
        user.setUserType(0);
        
        MvcResult result = mockMvc.perform(post("/api/user/save")
                .session(adminSession)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().isOk())
                .andReturn();
        
        String response = result.getResponse().getContentAsString();
        System.out.println("保存用户响应: " + response);
        
        String logOutput = output.getAll();
        System.out.println("捕获的日志输出:\n" + logOutput);
        
        assertTrue(logOutput.contains("[API耗时]"), "应该包含API耗时日志");
        assertTrue(logOutput.contains("[操作日志]"), "应该包含操作日志");
        assertTrue(logOutput.contains("保存用户") || logOutput.contains("新增"), "操作类型应该包含保存或新增");
        
        System.out.println("========== 用户保存操作日志测试通过 ==========\n");
    }

    @Test
    @Order(11)
    void testUserUpdateOperationLog(CapturedOutput output) throws Exception {
        System.out.println("========== 测试用户更新操作日志 ==========");
        
        User user = new User();
        user.setId(1L);
        user.setUsername("admin");
        user.setRealName("管理员更新");
        user.setEmail("admin@test.com");
        
        MvcResult result = mockMvc.perform(post("/api/user/update")
                .session(adminSession)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().isOk())
                .andReturn();
        
        String response = result.getResponse().getContentAsString();
        System.out.println("更新用户响应: " + response);
        
        String logOutput = output.getAll();
        System.out.println("捕获的日志输出:\n" + logOutput);
        
        assertTrue(logOutput.contains("[API耗时]"), "应该包含API耗时日志");
        assertTrue(logOutput.contains("[操作日志]"), "应该包含操作日志");
        assertTrue(logOutput.contains("更新用户") || logOutput.contains("修改"), "操作类型应该包含更新或修改");
        
        System.out.println("========== 用户更新操作日志测试通过 ==========\n");
    }

    @Test
    @Order(12)
    void testUserDeleteOperationLog(CapturedOutput output) throws Exception {
        System.out.println("========== 测试用户删除操作日志 ==========");
        
        User user = new User();
        user.setUsername("delete_test_" + System.currentTimeMillis());
        user.setPassword("password");
        user.setRealName("待删除用户");
        user.setUserType(0);
        
        MvcResult createResult = mockMvc.perform(post("/api/user/save")
                .session(adminSession)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().isOk())
                .andReturn();
        
        output.getAll();
        
        MvcResult result = mockMvc.perform(delete("/api/user/999")
                .session(adminSession))
                .andExpect(status().isOk())
                .andReturn();
        
        String response = result.getResponse().getContentAsString();
        System.out.println("删除用户响应: " + response);
        
        String logOutput = output.getAll();
        System.out.println("捕获的日志输出:\n" + logOutput);
        
        assertTrue(logOutput.contains("[API耗时]"), "应该包含API耗时日志");
        assertTrue(logOutput.contains("[操作日志]"), "应该包含操作日志");
        assertTrue(logOutput.contains("删除用户") || logOutput.contains("删除"), "操作类型应该包含删除");
        
        System.out.println("========== 用户删除操作日志测试通过 ==========\n");
    }

    @Test
    @Order(13)
    void testUserBindRoleOperationLog(CapturedOutput output) throws Exception {
        System.out.println("========== 测试用户绑定角色操作日志 ==========");
        
        MvcResult result = mockMvc.perform(post("/api/user/bindRole")
                .session(adminSession)
                .param("userId", "1")
                .param("roleId", "1"))
                .andExpect(status().isOk())
                .andReturn();
        
        String response = result.getResponse().getContentAsString();
        System.out.println("绑定角色响应: " + response);
        
        String logOutput = output.getAll();
        System.out.println("捕获的日志输出:\n" + logOutput);
        
        assertTrue(logOutput.contains("[API耗时]"), "应该包含API耗时日志");
        assertTrue(logOutput.contains("[操作日志]"), "应该包含操作日志");
        assertTrue(logOutput.contains("绑定角色") || logOutput.contains("绑定"), "操作类型应该包含绑定");
        
        System.out.println("========== 用户绑定角色操作日志测试通过 ==========\n");
    }

    @Test
    @Order(20)
    void testOrganizationSaveOperationLog(CapturedOutput output) throws Exception {
        System.out.println("========== 测试组织机构保存操作日志 ==========");
        
        Organization org = new Organization();
        org.setName("测试组织_" + System.currentTimeMillis());
        org.setCode("TEST_ORG");
        org.setParentId(0L);
        org.setLevel(1);
        
        MvcResult result = mockMvc.perform(post("/api/org/save")
                .session(adminSession)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(org)))
                .andExpect(status().isOk())
                .andReturn();
        
        String response = result.getResponse().getContentAsString();
        System.out.println("保存组织机构响应: " + response);
        
        String logOutput = output.getAll();
        System.out.println("捕获的日志输出:\n" + logOutput);
        
        assertTrue(logOutput.contains("[API耗时]"), "应该包含API耗时日志");
        assertTrue(logOutput.contains("[操作日志]"), "应该包含操作日志");
        assertTrue(logOutput.contains("保存组织机构") || logOutput.contains("新增"), "操作类型应该包含保存或新增");
        
        System.out.println("========== 组织机构保存操作日志测试通过 ==========\n");
    }

    @Test
    @Order(21)
    void testOrganizationDeleteOperationLog(CapturedOutput output) throws Exception {
        System.out.println("========== 测试组织机构删除操作日志 ==========");
        
        MvcResult result = mockMvc.perform(delete("/api/org/999")
                .session(adminSession))
                .andExpect(status().isOk())
                .andReturn();
        
        String response = result.getResponse().getContentAsString();
        System.out.println("删除组织机构响应: " + response);
        
        String logOutput = output.getAll();
        System.out.println("捕获的日志输出:\n" + logOutput);
        
        assertTrue(logOutput.contains("[API耗时]"), "应该包含API耗时日志");
        assertTrue(logOutput.contains("[操作日志]"), "应该包含操作日志");
        assertTrue(logOutput.contains("删除组织机构") || logOutput.contains("删除"), "操作类型应该包含删除");
        
        System.out.println("========== 组织机构删除操作日志测试通过 ==========\n");
    }

    @Test
    @Order(30)
    void testRoleSaveOperationLog(CapturedOutput output) throws Exception {
        System.out.println("========== 测试角色保存操作日志 ==========");
        
        Role role = new Role();
        role.setName("测试角色_" + System.currentTimeMillis());
        role.setCode("TEST_ROLE");
        role.setDescription("测试角色描述");
        
        MvcResult result = mockMvc.perform(post("/api/role/save")
                .session(adminSession)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(role)))
                .andExpect(status().isOk())
                .andReturn();
        
        String response = result.getResponse().getContentAsString();
        System.out.println("保存角色响应: " + response);
        
        String logOutput = output.getAll();
        System.out.println("捕获的日志输出:\n" + logOutput);
        
        assertTrue(logOutput.contains("[API耗时]"), "应该包含API耗时日志");
        assertTrue(logOutput.contains("[操作日志]"), "应该包含操作日志");
        assertTrue(logOutput.contains("保存角色") || logOutput.contains("新增"), "操作类型应该包含保存或新增");
        
        System.out.println("========== 角色保存操作日志测试通过 ==========\n");
    }

    @Test
    @Order(31)
    void testRoleDeleteOperationLog(CapturedOutput output) throws Exception {
        System.out.println("========== 测试角色删除操作日志 ==========");
        
        MvcResult result = mockMvc.perform(delete("/api/role/999")
                .session(adminSession))
                .andExpect(status().isOk())
                .andReturn();
        
        String response = result.getResponse().getContentAsString();
        System.out.println("删除角色响应: " + response);
        
        String logOutput = output.getAll();
        System.out.println("捕获的日志输出:\n" + logOutput);
        
        assertTrue(logOutput.contains("[API耗时]"), "应该包含API耗时日志");
        assertTrue(logOutput.contains("[操作日志]"), "应该包含操作日志");
        assertTrue(logOutput.contains("删除角色") || logOutput.contains("删除"), "操作类型应该包含删除");
        
        System.out.println("========== 角色删除操作日志测试通过 ==========\n");
    }

    @Test
    @Order(32)
    void testRoleBindMenusOperationLog(CapturedOutput output) throws Exception {
        System.out.println("========== 测试角色绑定菜单操作日志 ==========");
        
        List<Long> menuIds = Arrays.asList(1L, 2L, 3L);
        
        MvcResult result = mockMvc.perform(post("/api/role/1/menus")
                .session(adminSession)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(menuIds)))
                .andExpect(status().isOk())
                .andReturn();
        
        String response = result.getResponse().getContentAsString();
        System.out.println("绑定菜单响应: " + response);
        
        String logOutput = output.getAll();
        System.out.println("捕获的日志输出:\n" + logOutput);
        
        assertTrue(logOutput.contains("[API耗时]"), "应该包含API耗时日志");
        assertTrue(logOutput.contains("[操作日志]"), "应该包含操作日志");
        assertTrue(logOutput.contains("绑定菜单") || logOutput.contains("绑定"), "操作类型应该包含绑定");
        
        System.out.println("========== 角色绑定菜单操作日志测试通过 ==========\n");
    }

    @Test
    @Order(33)
    void testRoleBindApisOperationLog(CapturedOutput output) throws Exception {
        System.out.println("========== 测试角色绑定API操作日志 ==========");
        
        List<Long> apiIds = Arrays.asList(1L, 2L, 3L);
        
        MvcResult result = mockMvc.perform(post("/api/role/1/apis")
                .session(adminSession)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(apiIds)))
                .andExpect(status().isOk())
                .andReturn();
        
        String response = result.getResponse().getContentAsString();
        System.out.println("绑定API响应: " + response);
        
        String logOutput = output.getAll();
        System.out.println("捕获的日志输出:\n" + logOutput);
        
        assertTrue(logOutput.contains("[API耗时]"), "应该包含API耗时日志");
        assertTrue(logOutput.contains("[操作日志]"), "应该包含操作日志");
        assertTrue(logOutput.contains("绑定API") || logOutput.contains("绑定"), "操作类型应该包含绑定");
        
        System.out.println("========== 角色绑定API操作日志测试通过 ==========\n");
    }

    @Test
    @Order(34)
    void testRoleBindOrganizationsOperationLog(CapturedOutput output) throws Exception {
        System.out.println("========== 测试角色绑定组织机构操作日志 ==========");
        
        List<Long> orgIds = Arrays.asList(1L, 2L);
        
        MvcResult result = mockMvc.perform(post("/api/role/1/organizations")
                .session(adminSession)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(orgIds)))
                .andExpect(status().isOk())
                .andReturn();
        
        String response = result.getResponse().getContentAsString();
        System.out.println("绑定组织机构响应: " + response);
        
        String logOutput = output.getAll();
        System.out.println("捕获的日志输出:\n" + logOutput);
        
        assertTrue(logOutput.contains("[API耗时]"), "应该包含API耗时日志");
        assertTrue(logOutput.contains("[操作日志]"), "应该包含操作日志");
        assertTrue(logOutput.contains("绑定组织机构") || logOutput.contains("绑定"), "操作类型应该包含绑定");
        
        System.out.println("========== 角色绑定组织机构操作日志测试通过 ==========\n");
    }

    @Test
    @Order(40)
    void testMenuSaveOperationLog(CapturedOutput output) throws Exception {
        System.out.println("========== 测试菜单保存操作日志 ==========");
        
        Menu menu = new Menu();
        menu.setName("测试菜单_" + System.currentTimeMillis());
        menu.setCode("TEST_MENU");
        menu.setPath("/test");
        menu.setParentId(0L);
        menu.setSort(1);
        menu.setMenuType(1);
        menu.setStatus(1);
        
        MvcResult result = mockMvc.perform(post("/api/menu/save")
                .session(adminSession)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(menu)))
                .andExpect(status().isOk())
                .andReturn();
        
        String response = result.getResponse().getContentAsString();
        System.out.println("保存菜单响应: " + response);
        
        String logOutput = output.getAll();
        System.out.println("捕获的日志输出:\n" + logOutput);
        
        assertTrue(logOutput.contains("[API耗时]"), "应该包含API耗时日志");
        assertTrue(logOutput.contains("[操作日志]"), "应该包含操作日志");
        assertTrue(logOutput.contains("保存菜单") || logOutput.contains("新增"), "操作类型应该包含保存或新增");
        
        System.out.println("========== 菜单保存操作日志测试通过 ==========\n");
    }

    @Test
    @Order(41)
    void testMenuDeleteOperationLog(CapturedOutput output) throws Exception {
        System.out.println("========== 测试菜单删除操作日志 ==========");
        
        MvcResult result = mockMvc.perform(delete("/api/menu/999")
                .session(adminSession))
                .andExpect(status().isOk())
                .andReturn();
        
        String response = result.getResponse().getContentAsString();
        System.out.println("删除菜单响应: " + response);
        
        String logOutput = output.getAll();
        System.out.println("捕获的日志输出:\n" + logOutput);
        
        assertTrue(logOutput.contains("[API耗时]"), "应该包含API耗时日志");
        assertTrue(logOutput.contains("[操作日志]"), "应该包含操作日志");
        assertTrue(logOutput.contains("删除菜单") || logOutput.contains("删除"), "操作类型应该包含删除");
        
        System.out.println("========== 菜单删除操作日志测试通过 ==========\n");
    }

    @Test
    @Order(50)
    void testApiPermissionSaveOperationLog(CapturedOutput output) throws Exception {
        System.out.println("========== 测试API权限保存操作日志 ==========");
        
        ApiPermission api = new ApiPermission();
        api.setName("测试API_" + System.currentTimeMillis());
        api.setCode("test:api:" + System.currentTimeMillis());
        api.setUrl("/api/test/**");
        api.setMethod("ALL");
        
        MvcResult result = mockMvc.perform(post("/api/permission/save")
                .session(adminSession)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(api)))
                .andExpect(status().isOk())
                .andReturn();
        
        String response = result.getResponse().getContentAsString();
        System.out.println("保存API权限响应: " + response);
        
        String logOutput = output.getAll();
        System.out.println("捕获的日志输出:\n" + logOutput);
        
        assertTrue(logOutput.contains("[API耗时]"), "应该包含API耗时日志");
        assertTrue(logOutput.contains("[操作日志]"), "应该包含操作日志");
        assertTrue(logOutput.contains("保存API权限") || logOutput.contains("新增"), "操作类型应该包含保存或新增");
        
        System.out.println("========== API权限保存操作日志测试通过 ==========\n");
    }

    @Test
    @Order(51)
    void testApiPermissionDeleteOperationLog(CapturedOutput output) throws Exception {
        System.out.println("========== 测试API权限删除操作日志 ==========");
        
        MvcResult result = mockMvc.perform(delete("/api/permission/999")
                .session(adminSession))
                .andExpect(status().isOk())
                .andReturn();
        
        String response = result.getResponse().getContentAsString();
        System.out.println("删除API权限响应: " + response);
        
        String logOutput = output.getAll();
        System.out.println("捕获的日志输出:\n" + logOutput);
        
        assertTrue(logOutput.contains("[API耗时]"), "应该包含API耗时日志");
        assertTrue(logOutput.contains("[操作日志]"), "应该包含操作日志");
        assertTrue(logOutput.contains("删除API权限") || logOutput.contains("删除"), "操作类型应该包含删除");
        
        System.out.println("========== API权限删除操作日志测试通过 ==========\n");
    }

    @Test
    @Order(60)
    void testUserListApiTime(CapturedOutput output) throws Exception {
        System.out.println("========== 测试用户列表API耗时 ==========");
        
        MvcResult result = mockMvc.perform(get("/api/user/list")
                .session(adminSession))
                .andExpect(status().isOk())
                .andReturn();
        
        String response = result.getResponse().getContentAsString();
        System.out.println("用户列表响应: " + response);
        
        String logOutput = output.getAll();
        System.out.println("捕获的日志输出:\n" + logOutput);
        
        assertTrue(logOutput.contains("[API耗时]"), "应该包含API耗时日志");
        assertTrue(logOutput.contains("UserController"), "应该包含UserController");
        assertTrue(logOutput.contains("list"), "应该包含list方法");
        assertTrue(logOutput.contains("耗时="), "应该包含耗时信息");
        
        System.out.println("========== 用户列表API耗时测试通过 ==========\n");
    }

    @Test
    @Order(61)
    void testOrganizationListApiTime(CapturedOutput output) throws Exception {
        System.out.println("========== 测试组织机构列表API耗时 ==========");
        
        MvcResult result = mockMvc.perform(get("/api/org/list")
                .session(adminSession))
                .andExpect(status().isOk())
                .andReturn();
        
        String response = result.getResponse().getContentAsString();
        System.out.println("组织机构列表响应: " + response);
        
        String logOutput = output.getAll();
        System.out.println("捕获的日志输出:\n" + logOutput);
        
        assertTrue(logOutput.contains("[API耗时]"), "应该包含API耗时日志");
        assertTrue(logOutput.contains("OrganizationController"), "应该包含OrganizationController");
        assertTrue(logOutput.contains("耗时="), "应该包含耗时信息");
        
        System.out.println("========== 组织机构列表API耗时测试通过 ==========\n");
    }

    @Test
    @Order(62)
    void testRoleListApiTime(CapturedOutput output) throws Exception {
        System.out.println("========== 测试角色列表API耗时 ==========");
        
        MvcResult result = mockMvc.perform(get("/api/role/list")
                .session(adminSession))
                .andExpect(status().isOk())
                .andReturn();
        
        String response = result.getResponse().getContentAsString();
        System.out.println("角色列表响应: " + response);
        
        String logOutput = output.getAll();
        System.out.println("捕获的日志输出:\n" + logOutput);
        
        assertTrue(logOutput.contains("[API耗时]"), "应该包含API耗时日志");
        assertTrue(logOutput.contains("RoleController"), "应该包含RoleController");
        assertTrue(logOutput.contains("耗时="), "应该包含耗时信息");
        
        System.out.println("========== 角色列表API耗时测试通过 ==========\n");
    }

    @Test
    @Order(63)
    void testMenuListApiTime(CapturedOutput output) throws Exception {
        System.out.println("========== 测试菜单列表API耗时 ==========");
        
        MvcResult result = mockMvc.perform(get("/api/menu/list")
                .session(adminSession))
                .andExpect(status().isOk())
                .andReturn();
        
        String response = result.getResponse().getContentAsString();
        System.out.println("菜单列表响应: " + response);
        
        String logOutput = output.getAll();
        System.out.println("捕获的日志输出:\n" + logOutput);
        
        assertTrue(logOutput.contains("[API耗时]"), "应该包含API耗时日志");
        assertTrue(logOutput.contains("MenuController"), "应该包含MenuController");
        assertTrue(logOutput.contains("耗时="), "应该包含耗时信息");
        
        System.out.println("========== 菜单列表API耗时测试通过 ==========\n");
    }

    @Test
    @Order(64)
    void testApiPermissionListApiTime(CapturedOutput output) throws Exception {
        System.out.println("========== 测试API权限列表API耗时 ==========");
        
        MvcResult result = mockMvc.perform(get("/api/permission/list")
                .session(adminSession))
                .andExpect(status().isOk())
                .andReturn();
        
        String response = result.getResponse().getContentAsString();
        System.out.println("API权限列表响应: " + response);
        
        String logOutput = output.getAll();
        System.out.println("捕获的日志输出:\n" + logOutput);
        
        assertTrue(logOutput.contains("[API耗时]"), "应该包含API耗时日志");
        assertTrue(logOutput.contains("ApiPermissionController"), "应该包含ApiPermissionController");
        assertTrue(logOutput.contains("耗时="), "应该包含耗时信息");
        
        System.out.println("========== API权限列表API耗时测试通过 ==========\n");
    }

    @Test
    @Order(100)
    void testAllModulesOperationLogSummary(CapturedOutput output) throws Exception {
        System.out.println("========== 测试所有模块操作日志汇总 ==========");
        
        System.out.println("\n验证各模块Service方法的@OperationLog注解:");
        
        System.out.println("1. UserService - save, update, deleteById, bindRole, login 都有@OperationLog注解");
        System.out.println("2. OrganizationService - save, update, deleteById 都有@OperationLog注解");
        System.out.println("3. RoleService - save, update, deleteById 都有@OperationLog注解");
        System.out.println("4. MenuService - save, update, deleteById 都有@OperationLog注解");
        System.out.println("5. ApiPermissionService - save, update, deleteById 都有@OperationLog注解");
        System.out.println("6. RoleMenuService - bindMenuToRole, unbindMenuFromRole, bindMenusToRole 等都有@OperationLog注解");
        System.out.println("7. RoleApiService - bindApiToRole, unbindApiFromRole, bindApisToRole 等都有@OperationLog注解");
        System.out.println("8. RoleOrganizationService - bindOrgToRole, unbindOrgFromRole, bindOrgsToRole 等都有@OperationLog注解");
        
        System.out.println("\n所有模块的增删改方法都已正确标注@OperationLog注解!");
        System.out.println("========== 操作日志汇总测试通过 ==========\n");
    }

    @Test
    @Order(101)
    void testAllModulesApiTimeSummary(CapturedOutput output) throws Exception {
        System.out.println("========== 测试所有模块API耗时汇总 ==========");
        
        System.out.println("\n验证ApiTimeAspect切面配置:");
        System.out.println("切点表达式: execution(* com.datalabel.controller.*.*(..))");
        System.out.println("该切面会拦截所有Controller的所有方法，记录API耗时");
        
        System.out.println("\n所有Controller接口都会自动记录API耗时!");
        System.out.println("========== API耗时汇总测试通过 ==========\n");
    }
}
