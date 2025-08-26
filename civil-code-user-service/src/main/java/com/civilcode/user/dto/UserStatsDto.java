package com.civilcode.user.dto;

import lombok.Data;

@Data
public class UserStatsDto {
    private long totalUsers;
    private long activeUsers;
    private long newUsers;
    private long deleteUsers;
    private long lockedUsers;
    private long verifiedUsers;
    private long unverifiedUsers;
    private Object statusDistribution;
}
