package com.datalabel;

import com.datalabel.entity.Menu;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class MenuControllerLogTest extends BaseControllerLogTest {

    @Test
    @DisplayName("测试菜单新增接口 - 验证操作日志和API耗时")
    public void testSaveMenuLog() throws Exception {
        System.out.println("\n=== 测试菜单新增接口测试开始 ===");

        Menu menu = new Menu();
        menu.setName("测试菜单_" + System.currentTimeMillis());
        menu.setCode("TEST_MENU_" + System.currentTimeMillis());
        menu.setPath("/test/path");
        menu.setIcon("test-icon");
        menu.setParentId(0L);
        menu.setSort(1);

        mockMvc.perform(post("/api/menu/save")
                .session(session)
                .contentType("application/json")
                .content(asJsonString(menu)))
                .andExpect(status().isOk());

        printLogs();

        assertOperationLogExists();
        assertApiTimeLogExists("/api/menu/save");

        System.out.println("=== 菜单新增接口测试结束 ===\n");
    }

    @Test
    @DisplayName("测试菜单删除接口 - 验证API耗时")
    public void testDeleteMenuLog() throws Exception {
        System.out.println("\n=== 测试菜单删除接口测试开始 ===");

        mockMvc.perform(delete("/api/menu/999")
                .session(session))
                .andExpect(status().isOk());

        printLogs();

        assertApiTimeLogExists("/api/menu/999");

        System.out.println("=== 菜单删除接口测试结束 ===\n");
    }

    @Test
    @DisplayName("测试菜单查询接口 - 验证API耗时")
    public void testListMenuLog() throws Exception {
        System.out.println("\n=== 测试菜单查询接口测试开始 ===");

        mockMvc.perform(get("/api/menu/list")
                .session(session))
                .andExpect(status().isOk());

        printLogs();

        assertApiTimeLogExists("/api/menu/list");

        System.out.println("=== 菜单查询接口测试结束 ===\n");
    }

    @Test
    @DisplayName("测试菜单树接口 - 验证API耗时")
    public void testTreeMenuLog() throws Exception {
        System.out.println("\n=== 测试菜单树接口测试开始 ===");

        mockMvc.perform(get("/api/menu/tree")
                .session(session))
                .andExpect(status().isOk());

        printLogs();

        assertApiTimeLogExists("/api/menu/tree");

        System.out.println("=== 菜单树接口测试结束 ===\n");
    }
}
