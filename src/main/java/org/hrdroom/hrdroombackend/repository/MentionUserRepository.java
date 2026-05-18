package org.hrdroom.hrdroombackend.repository;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.hrdroom.hrdroombackend.model.response.MentionUserResponse;

import java.util.List;
import java.util.UUID;

@Mapper
public interface MentionUserRepository {


    @Select("""
   SELECT * from chat_mention_user_view WHERE chat_message_id = #{chatMessageId}
""")
    List<MentionUserResponse> getMentionUsersByChatMessageId(UUID chatMessageId);
    List<MentionUserResponse> getMentionUsersByChatMentionId();
}
