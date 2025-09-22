package com.company.benefit.model;

import lombok.Data;

import java.util.List;

@Data
public class OrderCreateRequest {
    private String userId;
    private Long addressId;
    private List<OrderItemRequest> items;
    private String remark;
    private Long projectId; // 项目ID
    private String phone; // 电话号码
    private String address; // 地址信息
    
    // 手动添加getter/setter方法以确保编译通过
    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
}
