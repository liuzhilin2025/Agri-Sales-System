package com.practice.agrimall.user.service.Impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.practice.agrimall.common.entity.User;
import com.practice.agrimall.common.enums.ResultCodeEnum;
import com.practice.agrimall.common.exception.BizException;
import com.practice.agrimall.common.mapper.UserMapper;
import com.practice.agrimall.user.enums.LoginTypeEnum;
import com.practice.agrimall.user.enums.UserStatusEnum;
import com.practice.agrimall.common.enums.UserTypesEnum;
import com.practice.agrimall.user.enums.VerifyCodeTypeEnum;
import com.practice.agrimall.user.model.*;
import com.practice.agrimall.user.service.UserService;
import com.practice.agrimall.user.utils.NicknameUtil;
import com.practice.agrimall.user.utils.UsernameUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Objects;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;

/**
 * @Author: 沃淇淋
 * @Date: 2026/11/24
 * @Version: v1.0.0
 * @Description:
 **/
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final Executor bizExecutor;
    private final StringRedisTemplate stringRedisTemplate;

    /**
     * 验证码校验 Lua 脚本
     */
    private final DefaultRedisScript<Long> checkAndDeleteVerifyCodeScript;

    /**
     * 登录失败次数校验 Lua 脚本
     */
    private final DefaultRedisScript<Long> checkAndIncrementLoginFailScript;

    /**
     * 验证码每日发送次数校验 Lua 脚本
     */
    private final DefaultRedisScript<Long> checkAndIncrementDailyLimitScript;

    // Redis 中验证码的 Key 前缀
    private static final String VERIFY_CODE_KEY_PREFIX = "verify_code:";
    // Redis 中发送频率限制的 Key 前缀
    private static final String VERIFY_CODE_LIMIT_KEY_PREFIX = "verify_code_limit:";
    // Redis 中每日发送次数限制的 Key 前缀
    private static final String VERIFY_CODE_DAILY_LIMIT_KEY_PREFIX = "verify_code_daily:";
    // Redis 中登录失败次数的 Key 前缀
    private static final String LOGIN_FAIL_COUNT_KEY_PREFIX = "login_fail_count:";

    // 登录失败次数上限（超过此值则临时锁定账号）
    private static final Integer LOGIN_FAIL_MAX_COUNT = 5;
    // 账号临时锁定时间（分钟）
    private static final Long LOGIN_LOCK_MINUTES = 30L;
    // 验证码每日发送次数上限
    private static final Integer VERIFY_CODE_DAILY_LIMIT = 10;
    // 验证码过期时间（分钟）
    private static final Long VERIFY_CODE_EXPIRE_MINUTES = 5L;
    // 发送频率限制时间（秒）
    private static final Long VERIFY_CODE_LIMIT_SECONDS = 60L;
    // 验证码长度
    private static final int VERIFY_CODE_LENGTH = 6;

    private String generateUniqueUsername() {
        for (int i = 0; i < 5; i++) {
            String username = UsernameUtil.generate();
            Long count = userMapper.selectCount(
                    new QueryWrapper<User>().eq("username", username)
            );
            if (count == null || count == 0) {
                return username;
            }
        }
        throw new BizException(ResultCodeEnum.SYSTEM_ERROR);
    }


    @Override
    @Transactional
    public void registerUser(RegisterUserReqVO vo) {
        String mobile = vo.getMobile();
        String password = vo.getPassword();
        UserTypesEnum type = UserTypesEnum.getByCode(vo.getUserType());
        if (type == null || type == UserTypesEnum.ADMIN) {
            throw new BizException(ResultCodeEnum.USER_TYPE_INVALID);
        }

        // 1. 校验短信验证码
        checkVerifyCode(vo.getVerifyCode(), vo.getMobile(), VerifyCodeTypeEnum.REGISTER.getPurpose());

        // 2. 手机号唯一性预检
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("mobile", vo.getMobile());
        Long count = userMapper.selectCount(wrapper);
        if (count != null && count > 0) {
            throw new BizException(ResultCodeEnum.USER_MOBILE_EXISTS);
        }

        // 3. 组装实体，密码 BCrypt 加密
        LocalDateTime now = LocalDateTime.now();
        String username = generateUniqueUsername();
        String nickname = NicknameUtil.generate();

        User user = User.builder()
                .username(username)
                .nickname(nickname)
                .userType(type.getCode())
                .mobile(mobile)
                .password(passwordEncoder.encode(password))
                .status(UserStatusEnum.ENABLED.getCode())
                .createTime(now)
                .updateTime(now)
                .build();

        try {
            userMapper.insert(user);
        } catch (DuplicateKeyException e) {
            if (userMapper.selectCount(new QueryWrapper<User>().eq("mobile", vo.getMobile())) > 0) {
                throw new BizException(ResultCodeEnum.USER_MOBILE_EXISTS);
            }
            if (userMapper.selectCount(new QueryWrapper<User>().eq("username", username)) > 0) {
                throw new BizException(ResultCodeEnum.USERNAME_EXISTS);
            }
            throw new BizException(ResultCodeEnum.SYSTEM_ERROR);
        }

        log.info("用户注册成功, userId={}, mobile={}", user.getId(), maskMobile(user.getMobile()));
    }

    @Override
    public LoginUserRspVO loginUser(LoginUserReqVO vo) {
        // 根据手机号查询用户
        User user = userMapper.selectOne(
                Wrappers.<User>lambdaQuery().eq(User::getMobile, vo.getMobile()));

        // 1. 判断用户是否存在
        if (user == null) {
            // 密码登录：返回模糊错误提示
            if (LoginTypeEnum.PASSWORD.getCode().equals(vo.getType())) {
                throw new BizException(ResultCodeEnum.USER_LOGIN_CREDENTIAL_ERROR);
            }
            throw new BizException(ResultCodeEnum.USER_MOBILE_NOT_REGISTERED);
        }

        // 2. 校验用户状态（是否被禁用）
        if (UserStatusEnum.DISABLED.getCode().equals(user.getStatus())) {
            throw new BizException(ResultCodeEnum.USER_STATUS_DISABLED);
        }

        // 3. 根据登录类型，进行身份验证
        if (LoginTypeEnum.PASSWORD.getCode().equals(vo.getType())) {
            // 检查登录失败次数
            checkLoginFailLimit(vo.getMobile());

            // 密码登录：校验密码是否正确
            checkPassword(vo.getPassword(), user.getPassword(), vo.getMobile());
        } else if (LoginTypeEnum.VERIFY_CODE.getCode().equals(vo.getType())) {
            // 验证码登录：校验验证码是否正确
            checkVerifyCode(vo.getVerifyCode(), vo.getMobile(), VerifyCodeTypeEnum.LOGIN.getPurpose());
        }

        // 4. 调用 SaToken 执行登录，传入用户 ID
        StpUtil.login(user.getId());

        // 5. 获取 SaToken 生成的 Token
        String token = StpUtil.getTokenValue();

        LoginUserRspVO rspVO = LoginUserRspVO.builder()
                .token(token)
                .userInfo(
                        LoginUserRspVO.UserInfo.builder()
                                .id(user.getId())
                                .username(user.getUsername())
                                .nickname(user.getNickname())
                                .avatar(user.getAvatar())
                                .userType(user.getUserType())
                                .build()
                )
                .build();

        log.info("用户登录成功, userId={}, mobile={}", user.getId(), maskMobile(user.getMobile()));
        return rspVO;
    }

    /**
     * 校验密码
     *
     * @param rawPassword     用户输入的明文密码
     * @param encodedPassword 数据库中存储的密文密码
     * @param mobile          手机号（用于构建 Redis Key）
     */
    private void checkPassword(String rawPassword, String encodedPassword, String mobile) {
        // 1. 判空：passwordEncoder.matches(null, ...) 会抛 IllegalArgumentException
        // StringUtils.hasText() 不仅要求字符串不能为 null，而且不能是空字符串 ""，甚至不能是只有空格、制表符、换行符的“空白字符串”
        if (!StringUtils.hasText(rawPassword)) {
            // 登录失败次数 +1
            addLoginFailCount(mobile);

            throw new BizException(ResultCodeEnum.USER_LOGIN_CREDENTIAL_ERROR); // 改为模糊提示
        }

        // 2. BCrypt 校验：必须用 matches()，绝不能用 equals()
        //    （BCrypt 每次加密结果都不同，因为自带随机盐）
        if (!passwordEncoder.matches(rawPassword, encodedPassword)) {
            // 登录失败次数 +1
            addLoginFailCount(mobile);

            throw new BizException(ResultCodeEnum.USER_LOGIN_CREDENTIAL_ERROR); // 改为模糊提示
        }

        // 密码校验成功
        String failCountKey = LOGIN_FAIL_COUNT_KEY_PREFIX + mobile;
        stringRedisTemplate.delete(failCountKey);
    }

    /**
     * 校验短信验证码
     *
     * @param mobile     手机号（需要用它来拼 Redis Key）
     * @param purpose    场景（登录/注册）
     * @param verifyCode 用户输入的验证码
     */
    private void checkVerifyCode(String verifyCode, String mobile, String purpose) {
        // 1. 非空校验
        if (!StringUtils.hasText(verifyCode)) {
            throw new BizException(ResultCodeEnum.USER_VERIFY_CODE_ERROR);
        }

        // 从 Redis 中获取对应手机号，对应场景的验证码
        String redisKey = VERIFY_CODE_KEY_PREFIX + purpose + ":" + mobile;

        // 执行 Lua 脚本：原子性地比对验证码并删除（匹配返回 1；不匹配或 Key 不存在返回 0）
        Long result = stringRedisTemplate.execute(checkAndDeleteVerifyCodeScript,
                Collections.singletonList(redisKey), verifyCode);

        // 验证码错误或已过期
        if (!Long.valueOf(1L).equals(result)) {
            log.warn("验证码校验失败, mobile={}, purpose={}, result={}", maskMobile(mobile), purpose, result);
            throw new BizException(ResultCodeEnum.USER_VERIFY_CODE_ERROR);
        }

    }

    @Override
    public void sendVerifyCode(SendVerifyCodeReqVO sendVerifyCodeReqVO) {
        String mobile = sendVerifyCodeReqVO.getMobile();
        Integer type = sendVerifyCodeReqVO.getType();

        // 判断验证码类型是否合法
        VerifyCodeTypeEnum verifyCodeType = VerifyCodeTypeEnum.getByCode(type);
        if (Objects.isNull(verifyCodeType)) {
            throw new BizException(ResultCodeEnum.VERIFY_CODE_TYPE_ERROR);
        }

        // 发送频率限制：检查是否在 60 秒内重复发送
        String limitKey = VERIFY_CODE_LIMIT_KEY_PREFIX + verifyCodeType.getPurpose() + ":" + mobile;
        Boolean firstSend = stringRedisTemplate.opsForValue()
                .setIfAbsent(limitKey, "1", VERIFY_CODE_LIMIT_SECONDS, TimeUnit.SECONDS);
        if (!Boolean.TRUE.equals(firstSend)) {
            throw new BizException(ResultCodeEnum.VERIFY_CODE_SEND_TOO_FREQUENT);
        }
        String purpose = verifyCodeType.getPurpose();

        // 每日发送次数限制：同一手机号、同一场景，每天最多 10 条（Lua 原子：先判后增）
        String dailyLimitKey = VERIFY_CODE_DAILY_LIMIT_KEY_PREFIX + purpose
                + ":" + mobile + ":" + LocalDate.now();
        checkDailySendLimit(dailyLimitKey, mobile);

        // 生成 6 位随机数字验证码
        String verifyCode = RandomUtil.randomNumbers(VERIFY_CODE_LENGTH);

        // 写入 Redis，5 分钟有效
        String redisKey = VERIFY_CODE_KEY_PREFIX + purpose + ":" + mobile;
        stringRedisTemplate.opsForValue()
                .set(redisKey, verifyCode, VERIFY_CODE_EXPIRE_MINUTES, TimeUnit.MINUTES);

        // 异步发送短信验证码
        bizExecutor.execute(() -> sendSms(mobile, verifyCode));

        log.info("验证码已下发, mobile={}, type={}", maskMobile(mobile), verifyCodeType.getDescription());
    }

    /**
     * 发送短信验证码（异步执行，由线程池调度）
     *
     * @param mobile     手机号
     * @param verifyCode 验证码
     */
    private void sendSms(String mobile, String verifyCode) {
        try {
            // TODO: 调用短信服务商 API 发送验证码

            log.info("==> 验证码发送成功, mobile: {}", maskMobile(mobile));
        } catch (Exception e) {
            log.error("==> 验证码发送失败, mobile: {}", maskMobile(mobile), e);
        }
    }

    /**
     * 校验并累加每日发送次数（Lua 原子执行：先判后增，超限不累加，并保证 Key 有过期时间）
     *
     * @param dailyLimitKey 每日计数 Key（含日期，如 verify_code_daily:register:138****8001:2026-10-06）
     */
    private void checkDailySendLimit(String dailyLimitKey, String mobile) {
        // 用同一个 now 计算，避免跨零点时 Key 日期与 TTL 不一致
        LocalDateTime now = LocalDateTime.now();
        long secondsUntilMidnight = Duration.between(
                now, now.toLocalDate().plusDays(1).atStartOfDay()).getSeconds();
        // 兜底：23:59:59.x 时算出来是 0，而 EXPIRE 0 会直接删掉 Key，至少给 1 秒
        secondsUntilMidnight = Math.max(secondsUntilMidnight, 1L);

        // 执行 Lua 脚本：达上限返回 -1；未达上限返回累加后的值
        Long dailyCount = stringRedisTemplate.execute(checkAndIncrementDailyLimitScript,
                Collections.singletonList(dailyLimitKey), // 表示只有一个Key
                String.valueOf(VERIFY_CODE_DAILY_LIMIT),
                String.valueOf(secondsUntilMidnight));

        // fail-closed：拿不到计数就拒绝，绝不放行（否则限流会被绕过）
        if (dailyCount == null) {
            log.error("验证码每日计数获取失败, mobile={}", maskMobile(mobile));
            throw new BizException(ResultCodeEnum.SYSTEM_ERROR);
        }

        // 已达每日上限
        if (Long.valueOf(-1L).equals(dailyCount)) {
            log.warn("验证码每日发送次数已达上限, mobile={}", maskMobile(mobile));
            throw new BizException(ResultCodeEnum.VERIFY_CODE_DAILY_LIMIT_EXCEEDED);
        }

        log.info("验证码每日计数 +1, 今日第 {} 次, mobile={}", dailyCount, maskMobile(mobile));
    }

    /**
     * 检查登录失败次数是否超限
     *
     * @param mobile 手机号
     */
    private void checkLoginFailLimit(String mobile) {
        // 构建 Redis Key
        String failCountKey = LOGIN_FAIL_COUNT_KEY_PREFIX + mobile;

        // 查询 Redis 缓存中的计数
        String failCountStr = stringRedisTemplate.opsForValue().get(failCountKey);

        // key 不存在 = 从未失败过，直接放行
        if (!StringUtils.hasText(failCountStr)) {
            return;
        }

        int failCount = Convert.toInt(failCountStr, 0);
        if (failCount >= LOGIN_FAIL_MAX_COUNT) {
            log.warn("账号已被临时锁定, mobile={}, failCount={}", maskMobile(mobile), failCount);
            throw new BizException(ResultCodeEnum.LOGIN_FAIL_TOO_MANY);
        }
    }

    /**
     * 累加登录失败次数
     *
     * @param mobile 手机号
     */
    private void addLoginFailCount(String mobile) {
        // 构建 Redis Key
        String failCountKey = LOGIN_FAIL_COUNT_KEY_PREFIX + mobile;

        // 执行 Lua 脚本：原子性地检查失败次数并累加（超限返回 -1；未超限返回累加后的值）
        Long result = stringRedisTemplate.execute(checkAndIncrementLoginFailScript,
                Collections.singletonList(failCountKey),
                String.valueOf(LOGIN_FAIL_MAX_COUNT),
                String.valueOf(LOGIN_LOCK_MINUTES * 60));

        // fail-closed：拿不到计数就拒绝，绝不放行（否则限流会被绕过）
        if (result == null) {
            log.error("登录失败次数获取失败, mobile={}", maskMobile(mobile));
            throw new BizException(ResultCodeEnum.SYSTEM_ERROR);
        }
        // 失败次数已达上限，直接拒绝
        if (Long.valueOf(-1L).equals(result)) {
            throw new BizException(ResultCodeEnum.LOGIN_FAIL_TOO_MANY);
        }

        log.info("登录失败次数 +1, mobile={}, failCount={}", maskMobile(mobile), result);
    }

    /**
     * 退出登录
     *
     */
    @Override
    public void logout() {
        // 未登录直接拒绝，不依赖 Sa-Token 拦截器是否已配置
        if (!StpUtil.isLogin()) {
            throw new BizException(ResultCodeEnum.UNAUTHORIZED);
        }

        // 获取当前请求中的Token值
        String tokenValue = StpUtil.getTokenValue();
        // 获取当前登录用户的ID
        Object userId = StpUtil.getLoginId();

        // 调用 SaToken 的退出登录方法
        // 此方法会自动从请求头中获取 Token，然后清楚该 Token 对应的会话信息
        StpUtil.logout();

        log.info("==> 用户退出登录，userId：{}, token：{}", userId, maskToken(tokenValue));
    }

    /**
     * 令牌脱敏，避免完整凭证落盘到日志文件
     */
    private String maskToken(String token) {
        if (!StringUtils.hasText(token)) {
            return "无";
        }
        return token.length() > 8 ? token.substring(0, 8) + "******" : "******";
    }

    private String maskMobile(String mobile) {
        if (mobile == null || mobile.length() < 7) {
            return mobile;
        }
        return mobile.substring(0, 3) + "****" + mobile.substring(7);
    }

    /**
     * 查看个人资料
     */
    @Override
    public UserProfileRspVO getProfile() {
        Long userId = StpUtil.getLoginIdAsLong();
        User user = userMapper.selectById(userId);

        if (Objects.isNull(user)) {
            StpUtil.logout();
            throw new BizException(ResultCodeEnum.USER_NOT_EXIST);
        }

        if(!UserStatusEnum.ENABLED.getCode().equals(user.getStatus())) {
            StpUtil.logout();
            throw new BizException(ResultCodeEnum.USER_STATUS_DISABLED);
        }

        return UserProfileRspVO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .mobile(user.getMobile())
                .avatar(user.getAvatar())
                .userType(user.getUserType())
                .status(user.getStatus())
                .createTime(user.getCreateTime())
                .build();
    }
}
