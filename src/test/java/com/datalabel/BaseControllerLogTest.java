package com.datalabel;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.AppenderBase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import com.alibaba.fastjson.JSON;
import com.datalabel.entity.User;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@ExtendWith(SpringExtension.class)
@SpringBootTest
@AutoConfigureMockMvc
public abstract class BaseControllerLogTest {

    @Autowired
    protected MockMvc mockMvc;

    protected MockHttpSession session;

    protected List<String> logMessages = new CopyOnWriteArrayList<>();

    private ch.qos.logback.core.Appender<ILoggingEvent> testAppender;

    @BeforeEach
    public void setUp() throws Exception {
        logMessages.clear();
        setupLogCollector();
        session = new MockHttpSession();
        loginAsAdmin();
    }

    private void setupLogCollector() {
        Logger logger = (Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
        testAppender = new AppenderBase<ILoggingEvent>() {
            @Override
            protected void append(ILoggingEvent event) {
                String message = event.getFormattedMessage();
                logMessages.add(message);
                System.out.println("[TEST-LOG] " + message);
            }
        };
        testAppender.setContext((LoggerContext) LoggerFactory.getILoggerFactory());
        testAppender.start();
        logger.addAppender(testAppender);

        Logger aspectLogger = (Logger) LoggerFactory.getLogger("com.datalabel.aspect");
        aspectLogger.setLevel(Level.INFO);
        aspectLogger.addAppender(testAppender);
    }

    protected void loginAsAdmin() throws Exception {
        User adminUser = new User();
        adminUser.setId(1L);
        adminUser.setUsername("admin");
        adminUser.setPassword("admin123");
        adminUser.setUserType(1);
        adminUser.setRoleId(1L);
        session.setAttribute("currentUser", adminUser);
    }

    protected void printLogs() {
        System.out.println("\n==================== 捕获到的日志 ====================");
        for (String log : logMessages) {
            System.out.println(log);
        }
        System.out.println("====================================================\n");
    }

    protected boolean hasOperationLog(String operationDesc) {
        return logMessages.stream()
                .anyMatch(log -> log.contains("[操作日志]"));
    }

    protected boolean hasOperationLogContaining(String content) {
        return logMessages.stream()
                .anyMatch(log -> log.contains("[操作日志]") && log.contains(content));
    }

    protected boolean hasApiTimeLog(String uri) {
        return logMessages.stream()
                .anyMatch(log -> log.contains("[API耗时]") && log.contains(uri));
    }

    protected boolean hasApiTimeLogContaining(String content) {
        return logMessages.stream()
                .anyMatch(log -> log.contains("[API耗时]") && log.contains(content));
    }

    protected void assertOperationLogExists() {
        boolean hasOpLog = hasOperationLog("");
        System.out.println("操作日志检查: " + (hasOpLog ? "存在" : "不存在"));
        assert hasOpLog : "操作日志未打印";
    }

    protected void assertApiTimeLogExists(String uri) {
        boolean hasTimeLog = hasApiTimeLog(uri);
        System.out.println("API耗时日志检查: " + (hasTimeLog ? "存在" : "不存在"));
        assert hasTimeLog : "API耗时日志未打印，期望URI: " + uri;
    }

    protected String asJsonString(final Object obj) {
        try {
            return JSON.toJSONString(obj);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
