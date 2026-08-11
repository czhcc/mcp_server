package com.trs.entity;

/**
 * 工具状态枚举
 * <ul>
 *   <li>DRAFT: 新建，从未发布</li>
 *   <li>PUBLISHED: 当前已发布某个版本</li>
 *   <li>UPDATED: 已发布但有新的未发布版本</li>
 * </ul>
 *
 * @author czh
 * @since 2026-08-11
 */
public enum ToolStatus {
    DRAFT,
    PUBLISHED,
    UPDATED
}
