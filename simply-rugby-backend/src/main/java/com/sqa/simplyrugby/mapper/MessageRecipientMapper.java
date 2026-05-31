package com.sqa.simplyrugby.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sqa.simplyrugby.entity.MessageRecipient;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface MessageRecipientMapper extends BaseMapper<MessageRecipient> {

    @Select("""
            SELECT COUNT(*)
            FROM message_recipients
            WHERE recipient_user_id = #{userId}
              AND read_status = 'UNREAD'
            """)
    Integer countUnreadByUserId(Long userId);
}
