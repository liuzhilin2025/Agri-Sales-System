package com.practice.agrimall.common.config;

import cn.dev33.satoken.stp.StpInterface;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.practice.agrimall.common.entity.Permission;
import com.practice.agrimall.common.entity.Role;
import com.practice.agrimall.common.entity.RolePermission;
import com.practice.agrimall.common.entity.UserRole;
import com.practice.agrimall.common.mapper.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


/**
 * @Author: 沃淇淋
 * @Date: 2026/12/10
 * @Version: v1.0.0
 * @Description: 自定义权限验证接口扩展
 **/
@Slf4j
@Component
@RequiredArgsConstructor
public class SaPermissionProvider implements StpInterface {

    /** 超管角色代码 */
    private static final String ROLE_SUPER_ADMIN = "admin_super";

    /** 缓存 5 分钟，避免每个请求查 4 次库 */
    private static final long CACHE_TTL_MILLIS = 5 * 60 * 1000L;

    private final UserRoleMapper userRoleMapper;
    private final RolePermissionMapper rolePermissionMapper;
    private final RoleMapper roleMapper;
    private final PermissionMapper permissionMapper;

    private final Map<Long, CacheEntry> cache = new ConcurrentHashMap<>();

    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        return load(toUserId(loginId)).perms();
    }

    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        return load(toUserId(loginId)).roles();
    }

    /** 角色/权限分配变更后必须调用，否则最长 5 分钟不生效 */
    public void evict(Long userId) {
        cache.remove(userId);
    }

    public void evictAll() {
        cache.clear();
    }

    private CacheEntry load(Long userId) {
        if (userId == null) {
            return CacheEntry.EMPTY;
        }
        CacheEntry entry = cache.get(userId);
        if (entry != null && entry.expireAt() > System.currentTimeMillis()) {
            return entry;
        }
        CacheEntry fresh = query(userId);
        cache.put(userId, fresh);
        return fresh;
    }

    private CacheEntry query(Long userId) {
        long expireAt = System.currentTimeMillis() + CACHE_TTL_MILLIS;

        // 1. 用户 → 角色 ID
        List<Long> roleIds = userRoleMapper.selectList(
                        Wrappers.<UserRole>lambdaQuery().eq(UserRole::getUserId, userId))
                .stream().map(UserRole::getRoleId).distinct().toList();
        if (roleIds.isEmpty()) {
            return new CacheEntry(Collections.emptyList(), Collections.emptyList(), expireAt);
        }

        // 2. 角色 ID → 角色码（只认启用状态）
        List<String> roleCodes = roleMapper.selectList(
                        Wrappers.<Role>lambdaQuery()
                                .select(Role::getRoleCode)
                                .in(Role::getId, roleIds)
                                .eq(Role::getStatus, 1))
                .stream().map(Role::getRoleCode)
                .filter(StringUtils::hasText)
                .distinct().toList();
        if (roleCodes.isEmpty()) {
            return new CacheEntry(Collections.emptyList(), Collections.emptyList(), expireAt);
        }

        // 3. 超级管理员：通配符，不再查后两张表
        if (roleCodes.contains(ROLE_SUPER_ADMIN)) {
            return new CacheEntry(roleCodes, List.of("*"), expireAt);
        }

        // 4. 角色 → 权限 ID
        List<Long> permissionIds = rolePermissionMapper.selectList(
                        Wrappers.<RolePermission>lambdaQuery().in(RolePermission::getRoleId, roleIds))
                .stream().map(RolePermission::getPermissionId).distinct().toList();
        if (permissionIds.isEmpty()) {
            return new CacheEntry(roleCodes, Collections.emptyList(), expireAt);
        }

        // 5. 权限 ID → 权限码（目录/菜单的 perms 为 NULL，过滤掉）
        List<String> perms = permissionMapper.selectList(
                        Wrappers.<Permission>lambdaQuery()
                                .select(Permission::getPerms)
                                .in(Permission::getId, permissionIds))
                .stream().map(Permission::getPerms)
                .filter(StringUtils::hasText)
                .distinct().toList();

        return new CacheEntry(roleCodes, perms, expireAt);
    }

    private Long toUserId(Object loginId) {
        if (loginId == null) {
            return null;
        }
        try {
            return Long.valueOf(loginId.toString());
        } catch (NumberFormatException e) {
            log.warn("无法将登录 ID 解析为 userId: {}", loginId);
            return null;
        }
    }

    private record CacheEntry(List<String> roles, List<String> perms, long expireAt) {
        static final CacheEntry EMPTY =
                new CacheEntry(Collections.emptyList(), Collections.emptyList(), 0L);
    }

    /** 授予角色（幂等），roleCode 见 sys_role */
    public void grantRole(Long userId, String roleCode) {
        Role role = roleMapper.selectOne(Wrappers.<Role>lambdaQuery()
                .select(Role::getId)
                .eq(Role::getRoleCode, roleCode)
                .eq(Role::getStatus, 1));
        if (role == null) {
            log.warn("角色不存在或已禁用, roleCode: {}", roleCode);
            return;
        }
        Long count = userRoleMapper.selectCount(Wrappers.<UserRole>lambdaQuery()
                .eq(UserRole::getUserId, userId)
                .eq(UserRole::getRoleId, role.getId()));
        if (count == 0) {
            userRoleMapper.insert(UserRole.builder()
                    .userId(userId)
                    .roleId(role.getId())
                    .createTime(LocalDateTime.now())
                    .build());
        }
        evict(userId);
    }

    /** 收回角色 */
    public void revokeRole(Long userId, String roleCode) {
        Role role = roleMapper.selectOne(Wrappers.<Role>lambdaQuery()
                .select(Role::getId)
                .eq(Role::getRoleCode, roleCode));
        if (role == null) {
            return;
        }
        userRoleMapper.delete(Wrappers.<UserRole>lambdaQuery()
                .eq(UserRole::getUserId, userId)
                .eq(UserRole::getRoleId, role.getId()));
        evict(userId);
    }

}
