package com.civilcode.scenario.service;

import com.civilcode.scenario.dto.UserLocationDto;
import com.civilcode.scenario.entity.VirtualCity;

import java.util.List;
import java.util.Map;

/**
 * 虚拟城市服务接口
 * 如法律世界的城市管理局，负责虚拟法律城市的全面管理
 */
public interface VirtualCityService {
    
    /**
     * 获取所有可用城市
     * 如查看所有开放的法律学习城市
     */
    List<VirtualCity> getAllAvailableCities();
    
    /**
     * 根据ID获取城市
     * 如通过城市编号查找特定城市
     */
    VirtualCity getCityById(String cityId);
    
    /**
     * 创建城市
     * 如建立新的虚拟法律城市
     */
    VirtualCity createCity(VirtualCity city);
    
    /**
     * 更新城市
     * 如修改城市的配置和设置
     */
    VirtualCity updateCity(VirtualCity city);
    
    /**
     * 删除城市
     * 如关闭不再使用的虚拟城市
     */
    void deleteCity(String cityId);
    
    /**
     * 用户进入城市
     * 如用户进入虚拟法律城市开始学习
     */
    UserLocationDto enterCity(String userId, String cityId);
    
    /**
     * 用户离开城市
     * 如用户离开虚拟法律城市
     */
    void leaveCity(String userId, String cityId);
    
    /**
     * 获取城市区域列表
     * 如查看城市内的各个功能区域
     */
    List<Object> getCityDistricts(String cityId);
    
    /**
     * 用户进入区域
     * 如用户进入特定的法律功能区域
     */
    UserLocationDto enterDistrict(String userId, String districtId);
    
    /**
     * 获取区域建筑列表
     * 如查看区域内的各种建筑
     */
    List<Object> getDistrictBuildings(String districtId);
    
    /**
     * 用户进入建筑
     * 如用户进入法院、律师事务所等建筑
     */
    UserLocationDto enterBuilding(String userId, String buildingId);
    
    /**
     * 更新用户位置
     * 如用户在城市中移动时更新位置
     */
    UserLocationDto updateUserLocation(UserLocationDto locationDto);
    
    /**
     * 获取用户当前位置
     * 如查看用户在虚拟城市中的位置
     */
    UserLocationDto getUserLocation(String userId);
    
    /**
     * 获取附近的用户
     * 如查看附近的其他法律学习者
     */
    List<UserLocationDto> getNearbyUsers(String userId, Double radius);
    
    /**
     * 获取城市统计信息
     * 如查看城市的运行状态和用户活跃度
     */
    Map<String, Object> getCityStatistics(String cityId);
    
    /**
     * 检查城市容量
     * 如检查城市是否还能容纳更多用户
     */
    boolean checkCityCapacity(String cityId);
    
    /**
     * 获取城市热门区域
     * 如查看最受欢迎的法律学习区域
     */
    List<Object> getPopularDistricts(String cityId, int limit);
    
    /**
     * 获取城市热门建筑
     * 如查看最受欢迎的法律相关建筑
     */
    List<Object> getPopularBuildings(String cityId, int limit);
    
    /**
     * 批量更新离线用户状态
     * 如清理长时间未活动的用户位置信息
     */
    int batchUpdateOfflineUsers();
    
    /**
     * 获取城市实时数据
     * 如获取城市的实时人数、活跃度等信息
     */
    Map<String, Object> getCityRealTimeData(String cityId);
}