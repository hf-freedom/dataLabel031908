package com.datalabel;

import com.datalabel.entity.Organization;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class OrganizationControllerLogTest extends BaseControllerLogTest {

    @Test
    @DisplayName("测试组织机构新增接口 - 验证操作日志和API耗时")
    public void testSaveOrganizationLog() throws Exception {
        System.out.println("\n=== 测试组织机构新增接口测试开始 ===");

        Organization org = new Organization();
        org.setName("测试组织机构_" + System.currentTimeMillis());
        org.setCode("TEST_ORG_" + System.currentTimeMillis());
        org.setParentId(0L);
        org.setLevel(1);
        org.setDescription("测试描述");

        mockMvc.perform(post("/api/org/save")
                .session(session)
                .contentType("application/json")
                .content(asJsonString(org)))
                .andExpect(status().isOk());

        printLogs();

        assertOperationLogExists();
        assertApiTimeLogExists("/api/org/save");

        System.out.println("=== 组织机构新增接口测试结束 ===\n");
    }

    @Test
    @DisplayName("测试组织机构删除接口 - 验证API耗时")
    public void testDeleteOrganizationLog() throws Exception {
        System.out.println("\n=== 测试组织机构删除接口测试开始 ===");

        mockMvc.perform(delete("/api/org/999")
                .session(session))
                .andExpect(status().isOk());

        printLogs();

        assertApiTimeLogExists("/api/org/999");

        System.out.println("=== 组织机构删除接口测试结束 ===\n");
    }

    @Test
    @DisplayName("测试组织机构查询接口 - 验证API耗时")
    public void testListOrganizationLog() throws Exception {
        System.out.println("\n=== 测试组织机构查询接口测试开始 ===");

        mockMvc.perform(get("/api/org/list")
                .session(session))
                .andExpect(status().isOk());

        printLogs();

        assertApiTimeLogExists("/api/org/list");

        System.out.println("=== 组织机构查询接口测试结束 ===\n");
    }

    @Test
    @DisplayName("测试组织机构树接口 - 验证API耗时")
    public void testTreeOrganizationLog() throws Exception {
        System.out.println("\n=== 测试组织机构树接口测试开始 ===");

        mockMvc.perform(get("/api/org/tree")
                .session(session))
                .andExpect(status().isOk());

        printLogs();

        assertApiTimeLogExists("/api/org/tree");

        System.out.println("=== 组织机构树接口测试结束 ===\n");
    }
}
