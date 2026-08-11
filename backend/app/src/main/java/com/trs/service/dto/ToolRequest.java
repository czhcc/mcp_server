package com.trs.service.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

/**
 * 创建/更新工具请求 DTO
 *
 * @author czh
 * @since 2026-08-11
 */
@Data
public class ToolRequest {

    @NotBlank(message = "工具名称不能为空")
    private String name;

    @NotBlank(message = "工具描述不能为空")
    private String description;

    private String scriptContent;

    @Valid
    private List<ToolParamRequest> params;

    @Data
    public static class ToolParamRequest {

        @NotBlank(message = "参数名不能为空")
        private String name;

        private String description;

        private String dataType;

        private Boolean required;

        private Integer sortOrder;
    }
}
