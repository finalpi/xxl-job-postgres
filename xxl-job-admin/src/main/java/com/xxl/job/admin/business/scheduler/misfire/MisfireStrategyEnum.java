package com.xxl.job.admin.business.scheduler.misfire;

import com.xxl.job.admin.business.scheduler.misfire.strategy.MisfireDoNothing;
import com.xxl.job.admin.business.scheduler.misfire.strategy.MisfireFireOnceNow;
import com.xxl.job.admin.framework.util.I18nUtil;

/**
 * @author xuxueli 2020-10-29 21:11:23
 */
public enum MisfireStrategyEnum {

    /**
     * do nothing
     */
    DO_NOTHING("misfire_strategy_do_nothing", new MisfireDoNothing()),

    /**
     * fire once now
     */
    FIRE_ONCE_NOW("misfire_strategy_fire_once_now", new MisfireFireOnceNow());

    private final String titleKey;
    private final MisfireHandler misfireHandler;

    MisfireStrategyEnum(String titleKey, MisfireHandler misfireHandler) {
        this.titleKey = titleKey;
        this.misfireHandler = misfireHandler;
    }

    /**
     * 按需解析国际化标题，避免枚举在 I18nUtil 初始化前加载导致标题永久固化为 null
     */
    public String getTitle() {
        String title = I18nUtil.getString(titleKey);
        return title != null ? title : name();
    }

    public MisfireHandler getMisfireHandler() {
        return misfireHandler;
    }

    /**
     * match misfire strategy
     *
     * @param name          name of misfire strategy
     * @param defaultItem   default misfire strategy
     * @return misfire strategy
     */
    public static MisfireStrategyEnum match(String name, MisfireStrategyEnum defaultItem){
        for (MisfireStrategyEnum item: MisfireStrategyEnum.values()) {
            if (item.name().equals(name)) {
                return item;
            }
        }
        return defaultItem;
    }

}
