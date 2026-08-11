package com.trs.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

/**
 * 工具参数实体类
 * <p>
 * 参数与脚本版本关联，不同版本可以有不同参数定义。
 *
 * @author czh
 * @since 2026-08-11
 */
@Entity
@Table(name = "tool_params")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ToolParam {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "version_id", nullable = false)
    private Long versionId;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(name = "data_type", nullable = false, length = 20)
    private String dataType;

    @Column(nullable = false)
    private Boolean required;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder;

    @PrePersist
    @PreUpdate
    protected void onPersist() {
        if (dataType == null) {
            dataType = "string";
        }
        if (required == null) {
            required = false;
        }
        if (sortOrder == null) {
            sortOrder = 0;
        }
    }
}
