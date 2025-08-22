package cn.cgs.ymcc.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MessageEmailDto {
    private String title;
    private String content;
    private Date sendTime;
    private String copyTo;
    private List<UserEmailDto> userEmailDtos;
}
