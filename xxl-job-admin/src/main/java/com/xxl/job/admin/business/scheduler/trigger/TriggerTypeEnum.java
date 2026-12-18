package com.xxl.job.admin.business.scheduler.trigger;

import com.xxl.job.admin.framework.util.I18nUtil;

/**
 * trigger type enum
 *
 * @author xuxueli 2018-09-16 04:56:41
 */
public enum TriggerTypeEnum {

    MANUAL("jobconf_trigger_type_manual"),
    CRON("jobconf_trigger_type_cron"),
    RETRY("jobconf_trigger_type_retry"),
    PARENT("jobconf_trigger_type_parent"),
    API("jobconf_trigger_type_api"),
    MISFIRE("jobconf_trigger_type_misfire");

    private TriggerTypeEnum(String titleKey){
        this.titleKey = titleKey;
    }
    private final String titleKey;

    /**
     * 按需解析国际化标题，避免枚举在 I18nUtil 初始化前加载导致标题永久固化为 null
     */
    public String getTitle() {
        String title = I18nUtil.getString(titleKey);
        return title != null ? title : name();
    }

}
