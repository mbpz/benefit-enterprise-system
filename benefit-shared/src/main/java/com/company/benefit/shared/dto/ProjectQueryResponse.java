package com.company.benefit.shared.dto;

import lombok.Data;
import java.io.Serializable;
import java.util.List;

/**
 * 项目查询响应DTO
 */
@Data
public class ProjectQueryResponse implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 项目列表
     */
    private List<Object> projects;
    
    /**
     * 总数
     */
    private Long total;
    
    /**
     * 页码
     */
    private Integer pageNum;
    
    /**
     * 页大小
     */
    private Integer pageSize;
}
