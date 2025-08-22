package cn.cgs.ymcc.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 封装验证码和过期时间戳
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CodeDto {
    private String code;
    private Long timer;
}
