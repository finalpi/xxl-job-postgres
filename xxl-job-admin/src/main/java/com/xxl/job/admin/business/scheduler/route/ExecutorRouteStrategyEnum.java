package com.xxl.job.admin.business.scheduler.route;

import com.xxl.job.admin.business.scheduler.route.strategy.*;
import com.xxl.job.admin.framework.util.I18nUtil;

/**
 * Created by xuxueli on 17/3/10.
 */
public enum ExecutorRouteStrategyEnum {

    FIRST("jobconf_route_first", new ExecutorRouteFirst()),
    LAST("jobconf_route_last", new ExecutorRouteLast()),
    ROUND("jobconf_route_round", new ExecutorRouteRound()),
    RANDOM("jobconf_route_random", new ExecutorRouteRandom()),
    CONSISTENT_HASH("jobconf_route_consistenthash", new ExecutorRouteConsistentHash()),
    LEAST_FREQUENTLY_USED("jobconf_route_lfu", new ExecutorRouteLFU()),
    LEAST_RECENTLY_USED("jobconf_route_lru", new ExecutorRouteLRU()),
    FAILOVER("jobconf_route_failover", new ExecutorRouteFailover()),
    BUSYOVER("jobconf_route_busyover", new ExecutorRouteBusyover()),
    SHARDING_BROADCAST("jobconf_route_shard", null);

    ExecutorRouteStrategyEnum(String titleKey, ExecutorRouter router) {
        this.titleKey = titleKey;
        this.router = router;
    }

    private final String titleKey;
    private final ExecutorRouter router;

    /**
     * 按需解析国际化标题，避免枚举在 I18nUtil 初始化前加载导致标题永久固化为 null
     */
    public String getTitle() {
        String title = I18nUtil.getString(titleKey);
        return title != null ? title : name();
    }
    public ExecutorRouter getRouter() {
        return router;
    }

    /**
     * match router
     */
    public static ExecutorRouteStrategyEnum match(String name, ExecutorRouteStrategyEnum defaultItem){
        if (name != null) {
            for (ExecutorRouteStrategyEnum item: ExecutorRouteStrategyEnum.values()) {
                if (item.name().equals(name)) {
                    return item;
                }
            }
        }
        return defaultItem;
    }

}
