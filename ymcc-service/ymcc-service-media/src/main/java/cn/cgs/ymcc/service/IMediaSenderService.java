package cn.cgs.ymcc.service;

import cn.cgs.ymcc.domain.MediaFile;

public interface IMediaSenderService {
    /**
     * 发送异步推流消息
     * @param mediaFile
     * @return
     */
    Boolean send(MediaFile mediaFile);
}
