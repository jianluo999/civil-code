package com.civilcode.scenario.controller;

import com.civilcode.common.result.Result;
import com.civilcode.scenario.dto.UserLocationDto;
import com.civilcode.scenario.entity.Scenario;
import com.civilcode.scenario.entity.VirtualCity;
import com.civilcode.scenario.service.ScenarioTriggerService;
import com.civilcode.scenario.service.VirtualCityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

/**
 * 虚拟城市控制器
 * 如法律世界的城市规划师，管理着每一个虚拟法律城市的运行
 */
@Slf4j
@RestController
@RequestMapping("/api/virtual-city")
@RequiredArgsConstructor
@Validated
@Tag(name = "虚拟城市管理", description = "虚拟法律城市的创建、管理和交互功能")
public class VirtualCityController {
    
    private final VirtualCityService virtualCityService;
    private final ScenarioTriggerService scenarioTriggerService;
    
    /**
     * 获取所有可用城市
     * 如查看所有开放的法律学习城市
     */
    @GetMapping("/cities")
    @Operation(summary = "获取所有可用城市", description = "查看所有开放的虚拟法律城市")
    public Result<List<VirtualCity>> getAllCities() {
        log.info("获取所有可用城市");
        
        List<VirtualCity> cities = virtualCityService.getAllAvailableCities();
        
        return Result.success("获取城市列表成功", cities);
    }
    
    /**
     * 获取城市详情
     * 如查看特定法律城市的详细信息
     */
    @GetMapping("/cities/{cityId}")
    @Operation(summary = "获取城市详情", description = "查看指定城市的详细信息")
    public Result<VirtualCity> getCityDetails(@PathVariable @NotNull Long cityId) {
        log.info("获取城市详情: {}", cityId);
        
        VirtualCity city = virtualCityService.getCityById(String.valueOf(cityId));
        
        return Result.success("获取城市详情成功", city);
    }
    
    /**
     * 进入城市
     * 如用户进入虚拟法律城市开始学习
     */
    @PostMapping("/cities/{cityId}/enter")
    @Operation(summary = "进入城市", description = "用户进入指定的虚拟法律城市")
    @PreAuthorize("hasAuthority('LEARNING:ACCESS')")
    public Result<UserLocationDto> enterCity(@PathVariable @NotNull Long cityId,
                                            @Parameter(hidden = true) @RequestAttribute("userId") Long userId) {
        log.info("用户进入城市: 用户ID={}, 城市ID={}", userId, cityId);
        
        UserLocationDto location = virtualCityService.enterCity(String.valueOf(userId), String.valueOf(cityId));
        
        // 触发进入城市的场景
        List<Scenario> triggeredScenarios = scenarioTriggerService.triggerScenariosByLocation(String.valueOf(userId), location);
        
        return Result.success("成功进入城市，欢迎来到法律学习的世界！", location);
    }
    
    /**
     * 离开城市
     * 如用户离开虚拟法律城市
     */
    @PostMapping("/cities/{cityId}/leave")
    @Operation(summary = "离开城市", description = "用户离开指定的虚拟法律城市")
    @PreAuthorize("hasAuthority('LEARNING:ACCESS')")
    public Result<Void> leaveCity(@PathVariable @NotNull Long cityId,
                                 @Parameter(hidden = true) @RequestAttribute("userId") Long userId) {
        log.info("用户离开城市: 用户ID={}, 城市ID={}", userId, cityId);
        
        virtualCityService.leaveCity(String.valueOf(userId), String.valueOf(cityId));
        
        return Result.success("已离开城市，期待您的再次光临！", null);
    }
    
    /**
     * 获取城市区域列表
     * 如查看城市内的各个法律功能区域
     */
    @GetMapping("/cities/{cityId}/districts")
    @Operation(summary = "获取城市区域列表", description = "查看城市内的所有区域")
    public Result<List<Object>> getCityDistricts(@PathVariable @NotNull Long cityId) {
        log.info("获取城市区域列表: {}", cityId);
        
        List<Object> districts = virtualCityService.getCityDistricts(String.valueOf(cityId));
        
        return Result.success("获取区域列表成功", districts);
    }
    
    /**
     * 进入区域
     * 如用户进入特定的法律功能区域
     */
    @PostMapping("/districts/{districtId}/enter")
    @Operation(summary = "进入区域", description = "用户进入指定的城市区域")
    @PreAuthorize("hasAuthority('LEARNING:ACCESS')")
    public Result<UserLocationDto> enterDistrict(@PathVariable @NotNull String districtId,
                                                @Parameter(hidden = true) @RequestAttribute("userId") Long userId) {
        log.info("用户进入区域: 用户ID={}, 区域ID={}", userId, districtId);
        
        UserLocationDto location = virtualCityService.enterDistrict(String.valueOf(userId), districtId);
        
        // 触发进入区域的场景
        List<Scenario> triggeredScenarios = scenarioTriggerService.triggerScenariosByLocation(String.valueOf(userId), location);
        
        return Result.success("成功进入区域", location);
    }
    
    /**
     * 获取区域建筑列表
     * 如查看区域内的各种法律相关建筑
     */
    @GetMapping("/districts/{districtId}/buildings")
    @Operation(summary = "获取区域建筑列表", description = "查看区域内的所有建筑")
    public Result<List<Object>> getDistrictBuildings(@PathVariable @NotNull String districtId) {
        log.info("获取区域建筑列表: {}", districtId);
        
        List<Object> buildings = virtualCityService.getDistrictBuildings(districtId);
        
        return Result.success("获取建筑列表成功", buildings);
    }
    
    /**
     * 进入建筑
     * 如用户进入法院、律师事务所等具体建筑
     */
    @PostMapping("/buildings/{buildingId}/enter")
    @Operation(summary = "进入建筑", description = "用户进入指定的建筑")
    @PreAuthorize("hasAuthority('LEARNING:ACCESS')")
    public Result<UserLocationDto> enterBuilding(@PathVariable @NotNull String buildingId,
                                               @Parameter(hidden = true) @RequestAttribute("userId") Long userId) {
        log.info("用户进入建筑: 用户ID={}, 建筑ID={}", userId, buildingId);
        
        UserLocationDto location = virtualCityService.enterBuilding(String.valueOf(userId), buildingId);
        
        // 触发进入建筑的场景
        List<Scenario> triggeredScenarios = scenarioTriggerService.triggerScenariosByAction(
            String.valueOf(userId), "enter_building", Map.of("buildingId", buildingId));
        
        return Result.success("成功进入建筑", location);
    }
    
    /**
     * 更新用户位置
     * 如用户在城市中移动时更新位置信息
     */
    @PutMapping("/location")
    @Operation(summary = "更新用户位置", description = "更新用户在虚拟城市中的位置")
    @PreAuthorize("hasAuthority('LEARNING:ACCESS')")
    public Result<UserLocationDto> updateLocation(@Valid @RequestBody UserLocationDto locationDto,
                                                 @Parameter(hidden = true) @RequestAttribute("userId") Long userId) {
        log.info("更新用户位置: 用户ID={}", userId);
        
        locationDto.setUserId(String.valueOf(userId));
        UserLocationDto updatedLocation = virtualCityService.updateUserLocation(locationDto);
        
        // 检查位置变化是否触发新场景
        List<Scenario> triggeredScenarios = scenarioTriggerService.triggerScenariosByLocation(String.valueOf(userId), updatedLocation);
        
        return Result.success("位置更新成功", updatedLocation);
    }
    
    /**
     * 获取用户当前位置
     * 如查看用户在虚拟城市中的当前位置
     */
    @GetMapping("/location")
    @Operation(summary = "获取用户当前位置", description = "查看用户在虚拟城市中的当前位置")
    @PreAuthorize("hasAuthority('LEARNING:ACCESS')")
    public Result<UserLocationDto> getCurrentLocation(@Parameter(hidden = true) @RequestAttribute("userId") Long userId) {
        log.info("获取用户当前位置: 用户ID={}", userId);
        
        UserLocationDto location = virtualCityService.getUserLocation(String.valueOf(userId));
        
        return Result.success("获取位置信息成功", location);
    }
    
    /**
     * 获取附近的用户
     * 如查看附近的其他法律学习者
     */
    @GetMapping("/nearby-users")
    @Operation(summary = "获取附近的用户", description = "查看附近的其他用户")
    @PreAuthorize("hasAuthority('LEARNING:ACCESS')")
    public Result<List<UserLocationDto>> getNearbyUsers(@Parameter(hidden = true) @RequestAttribute("userId") Long userId,
                                                       @RequestParam(defaultValue = "100") Double radius) {
        log.info("获取附近用户: 用户ID={}, 半径={}", userId, radius);
        
        List<UserLocationDto> nearbyUsers = virtualCityService.getNearbyUsers(String.valueOf(userId), radius);
        
        return Result.success("获取附近用户成功", nearbyUsers);
    }
    
    /**
     * 获取可用场景
     * 如查看当前位置可以参与的法律学习场景
     */
    @GetMapping("/available-scenarios")
    @Operation(summary = "获取可用场景", description = "查看当前位置可以参与的场景")
    @PreAuthorize("hasAuthority('LEARNING:SCENARIO:PARTICIPATE')")
    public Result<List<Scenario>> getAvailableScenarios(@Parameter(hidden = true) @RequestAttribute("userId") Long userId) {
        log.info("获取可用场景: 用户ID={}", userId);
        
        UserLocationDto location = virtualCityService.getUserLocation(String.valueOf(userId));
        List<Scenario> scenarios = scenarioTriggerService.getAvailableScenarios(String.valueOf(userId), location);
        
        return Result.success("获取可用场景成功", scenarios);
    }
    
    /**
     * 获取推荐场景
     * 如根据用户特点推荐最适合的法律学习场景
     */
    @GetMapping("/recommended-scenarios")
    @Operation(summary = "获取推荐场景", description = "根据用户特点推荐适合的场景")
    @PreAuthorize("hasAuthority('LEARNING:SCENARIO:PARTICIPATE')")
    public Result<List<Scenario>> getRecommendedScenarios(@Parameter(hidden = true) @RequestAttribute("userId") Long userId,
                                                         @RequestParam(defaultValue = "5") int limit) {
        log.info("获取推荐场景: 用户ID={}, 限制数量={}", userId, limit);
        
        List<Scenario> scenarios = scenarioTriggerService.getRecommendedScenarios(String.valueOf(userId), limit);
        
        return Result.success("获取推荐场景成功", scenarios);
    }
    
    /**
     * 手动触发场景
     * 如用户主动选择参与某个法律学习场景
     */
    @PostMapping("/scenarios/{scenarioId}/trigger")
    @Operation(summary = "手动触发场景", description = "用户主动参与指定的场景")
    @PreAuthorize("hasAuthority('LEARNING:SCENARIO:PARTICIPATE')")
    public Result<Scenario> triggerScenario(@PathVariable @NotNull String scenarioId,
                                           @Parameter(hidden = true) @RequestAttribute("userId") Long userId) {
        log.info("手动触发场景: 用户ID={}, 场景ID={}", userId, scenarioId);
        
        Scenario scenario = scenarioTriggerService.triggerScenarioManually(String.valueOf(userId), scenarioId);
        
        return Result.success("场景触发成功，开始您的法律学习之旅！", scenario);
    }
    
    /**
     * 获取城市统计信息
     * 如查看城市的运行状态和用户活跃度
     */
    @GetMapping("/cities/{cityId}/statistics")
    @Operation(summary = "获取城市统计信息", description = "查看城市的运行统计数据")
    @PreAuthorize("hasAuthority('CONTENT:SCENARIO:VIEW')")
    public Result<Map<String, Object>> getCityStatistics(@PathVariable @NotNull String cityId) {
        log.info("获取城市统计信息: {}", cityId);
        
        Map<String, Object> statistics = virtualCityService.getCityStatistics(cityId);
        
        return Result.success("获取城市统计信息成功", statistics);
    }
    
    /**
     * 创建城市（管理员功能）
     * 如创建新的虚拟法律城市
     */
    @PostMapping("/cities")
    @Operation(summary = "创建城市", description = "管理员创建新的虚拟法律城市")
    @PreAuthorize("hasAuthority('CONTENT:SCENARIO:CREATE')")
    public Result<VirtualCity> createCity(@Valid @RequestBody VirtualCity city,
                                         @Parameter(hidden = true) @RequestAttribute("userId") Long userId) {
        log.info("创建城市: 创建者ID={}", userId);
        
        city.setCreatorId(String.valueOf(userId));
        VirtualCity createdCity = virtualCityService.createCity(city);
        
        return Result.success("城市创建成功", createdCity);
    }
    
    /**
     * 更新城市（管理员功能）
     * 如修改虚拟法律城市的配置
     */
    @PutMapping("/cities/{cityId}")
    @Operation(summary = "更新城市", description = "管理员更新城市信息")
    @PreAuthorize("hasAuthority('CONTENT:SCENARIO:UPDATE')")
    public Result<VirtualCity> updateCity(@PathVariable @NotNull String cityId,
                                         @Valid @RequestBody VirtualCity city) {
        log.info("更新城市: 城市ID={}", cityId);
        
        city.setId(cityId);
        VirtualCity updatedCity = virtualCityService.updateCity(city);
        
        return Result.success("城市更新成功", updatedCity);
    }
}