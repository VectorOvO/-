package com.smartstudy.auth.vo;

import com.smartstudy.user.vo.UserVo;

public record LoginVo(String token, String tokenType, long expiresInSeconds, UserVo user) {
}
