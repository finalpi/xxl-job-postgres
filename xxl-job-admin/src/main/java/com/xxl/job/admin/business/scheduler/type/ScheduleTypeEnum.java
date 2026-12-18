package com.xxl.job.admin.business.scheduler.type;

import com.xxl.job.admin.business.scheduler.type.strategy.CronScheduleType;
import com.xxl.job.admin.business.scheduler.type.strategy.FixRateScheduleType;
import com.xxl.job.admin.business.scheduler.type.strategy.NoneScheduleType;
import com.xxl.job.admin.framework.util.I18nUtil;

/**
 * @author xuxueli 2020-10-29 21:11:23
 */
public enum ScheduleTypeEnum {

    NONE("schedule_type_none", new NoneScheduleType()),

    /**
     * schedule by cron
     */
    CRON("schedule_type_cron", new CronScheduleType()),

    /**
     * schedule by fixed rate (in seconds)
     */
    FIX_RATE("schedule_type_fix_rate", new FixRateScheduleType()),

    /**
     * schedule by fix delay (in seconds)， after the last time
     */
    /*FIX_DELAY("schedule_type_fix_delay")*/;

    private final String titleKey;
    private final ScheduleType scheduleType;

    ScheduleTypeEnum(String titleKey, ScheduleType scheduleType) {
        this.titleKey = titleKey;
        this.scheduleType = scheduleType;
    }

    /**
     * 按需解析国际化标题，避免枚举在 I18nUtil 初始化前加载导致标题永久固化为 null
     */
    public String getTitle() {
        String title = I18nUtil.getString(titleKey);
        return title != null ? title : name();
    }

    public ScheduleType getScheduleType() {
        return scheduleType;
    }

    /**
     * match by name
     *
     * @param name          name of ScheduleTypeEnum
     * @param defaultItem   default item
     * @return ScheduleTypeEnum
     */
    public static ScheduleTypeEnum match(String name, ScheduleTypeEnum defaultItem){
        for (ScheduleTypeEnum item: ScheduleTypeEnum.values()) {
            if (item.name().equals(name)) {
                return item;
            }
        }
        return defaultItem;
    }

}
