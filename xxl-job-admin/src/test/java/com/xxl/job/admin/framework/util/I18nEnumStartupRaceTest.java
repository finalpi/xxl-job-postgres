package com.xxl.job.admin.framework.util;

import com.xxl.job.admin.business.model.XxlJobGroup;
import com.xxl.job.admin.business.scheduler.config.XxlJobAdminBootstrap;
import com.xxl.job.admin.business.scheduler.misfire.MisfireStrategyEnum;
import com.xxl.job.admin.business.scheduler.route.ExecutorRouteStrategyEnum;
import com.xxl.job.admin.business.scheduler.trigger.TriggerTypeEnum;
import com.xxl.job.admin.business.scheduler.type.ScheduleTypeEnum;
import com.xxl.job.core.constant.ExecutorBlockStrategyEnum;
import com.xxl.job.core.glue.GlueTypeEnum;
import freemarker.template.Configuration;
import freemarker.template.Template;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.AnnotatedGenericBeanDefinition;
import org.springframework.beans.factory.support.SimpleBeanDefinitionRegistry;
import org.springframework.context.annotation.AnnotationBeanNameGenerator;
import org.springframework.context.annotation.DependsOn;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.StringWriter;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 验证 I18nUtil 启动顺序与枚举标题延迟解析，防止枚举在 I18nUtil 就绪前加载导致标题永久为 null。
 */
class I18nEnumStartupRaceTest {

    @Test
    void bootstrapDependsOnI18nUtilWithMatchingBeanName() {
        String beanName = AnnotationBeanNameGenerator.INSTANCE.generateBeanName(
                new AnnotatedGenericBeanDefinition(I18nUtil.class),
                new SimpleBeanDefinitionRegistry()
        );
        assertEquals("i18nUtil", beanName);

        DependsOn dependsOn = XxlJobAdminBootstrap.class.getAnnotation(DependsOn.class);
        assertNotNull(dependsOn);
        List<String> deps = Arrays.asList(dependsOn.value());
        assertTrue(deps.contains("logPartitionManager"));
        assertTrue(deps.contains(beanName));
    }

    @Test
    void enumsResolveLocalizedTitlesEvenIfAccessedBeforeI18nInitAndRenderJobListTemplate() throws Exception {
        Object previousSingle = ReflectionTestUtils.getField(I18nUtil.class, "single");
        Object previousProp = ReflectionTestUtils.getField(I18nUtil.class, "prop");
        try {
            // 模拟启动竞态：在 I18nUtil 尚未初始化时提前访问全部调度枚举
            ReflectionTestUtils.setField(I18nUtil.class, "single", null);
            ReflectionTestUtils.setField(I18nUtil.class, "prop", null);

            for (ExecutorRouteStrategyEnum item : ExecutorRouteStrategyEnum.values()) {
                assertEquals(item.name(), item.getTitle());
            }
            for (ScheduleTypeEnum item : ScheduleTypeEnum.values()) {
                assertEquals(item.name(), item.getTitle());
            }
            for (MisfireStrategyEnum item : MisfireStrategyEnum.values()) {
                assertEquals(item.name(), item.getTitle());
            }
            for (TriggerTypeEnum item : TriggerTypeEnum.values()) {
                assertEquals(item.name(), item.getTitle());
            }

            // 模拟 Spring 完成 I18nUtil 初始化
            Configuration configuration = new Configuration(Configuration.VERSION_2_3_32);
            configuration.setClassLoaderForTemplateLoading(getClass().getClassLoader(), "templates");
            configuration.setDefaultEncoding("UTF-8");

            I18nUtil i18nUtil = new I18nUtil();
            ReflectionTestUtils.setField(i18nUtil, "i18n", "zh_CN");
            ReflectionTestUtils.setField(i18nUtil, "configuration", configuration);
            i18nUtil.afterPropertiesSet();

            // 枚举应动态解析出真实中文标题，不再永久停留在 null 或枚举名
            assertEquals("第一个", ExecutorRouteStrategyEnum.FIRST.getTitle());
            assertEquals("分片广播", ExecutorRouteStrategyEnum.SHARDING_BROADCAST.getTitle());
            for (ExecutorRouteStrategyEnum item : ExecutorRouteStrategyEnum.values()) {
                assertNotNull(item.getTitle());
                assertNotEquals(item.name(), item.getTitle());
            }

            assertEquals("无", ScheduleTypeEnum.NONE.getTitle());
            assertEquals("CRON", ScheduleTypeEnum.CRON.getTitle());
            assertEquals("固定速度", ScheduleTypeEnum.FIX_RATE.getTitle());

            assertEquals("忽略", MisfireStrategyEnum.DO_NOTHING.getTitle());
            assertEquals("立即执行一次", MisfireStrategyEnum.FIRE_ONCE_NOW.getTitle());

            assertEquals("Cron触发", TriggerTypeEnum.CRON.getTitle());
            assertEquals("调度过期补偿", TriggerTypeEnum.MISFIRE.getTitle());

            assertEquals("单机串行", ExecutorBlockStrategyEnum.SERIAL_EXECUTION.getTitle());

            // 使用真实模板 business/job.list.ftl 渲染验证，确保所有 ${item.title} 正常输出
            XxlJobGroup group = new XxlJobGroup();
            group.setId(1);
            group.setName("示例执行器");

            Map<String, Object> model = new HashMap<>();
            model.put("request", Map.of("contextPath", ""));
            model.put("ExecutorRouteStrategyEnum", ExecutorRouteStrategyEnum.values());
            model.put("GlueTypeEnum", GlueTypeEnum.values());
            model.put("ExecutorBlockStrategyEnum", ExecutorBlockStrategyEnum.values());
            model.put("ScheduleTypeEnum", ScheduleTypeEnum.values());
            model.put("MisfireStrategyEnum", MisfireStrategyEnum.values());
            model.put("JobGroupList", List.of(group));
            model.put("jobGroup", 1);

            Template template = configuration.getTemplate("business/job.list.ftl");
            StringWriter writer = new StringWriter();
            template.process(model, writer);
            String html = writer.toString();

            assertTrue(html.contains("<option value=\"FIRST\" >第一个</option>"));
            assertTrue(html.contains("<option value=\"SHARDING_BROADCAST\" >分片广播</option>"));
            assertTrue(html.contains("<option value=\"SERIAL_EXECUTION\" >单机串行</option>"));
        } finally {
            ReflectionTestUtils.setField(I18nUtil.class, "single", previousSingle);
            ReflectionTestUtils.setField(I18nUtil.class, "prop", previousProp);
        }
    }
}
