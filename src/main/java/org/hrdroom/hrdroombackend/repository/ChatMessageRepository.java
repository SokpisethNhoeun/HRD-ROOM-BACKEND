package org.hrdroom.hrdroombackend.repository;

import org.apache.ibatis.annotations.*;
import org.hrdroom.hrdroombackend.model.entity.ChatMessage;
import org.hrdroom.hrdroombackend.model.request.ChatMessageRequest;
import org.hrdroom.hrdroombackend.model.response.ChatMessageResponse;
import org.hrdroom.hrdroombackend.model.response.MentionUserResponse;

import java.util.List;
import java.util.UUID;

@Mapper
public interface ChatMessageRepository {


    @Results(id = "ChatMessageMapper" ,value={
            @Result(property = "chatMessageId",column = "chat_message_id"),
            @Result(property = "mentionUsers" , column = "chat_message_id",many = @Many(select = "org.hrdroom.hrdroombackend.repository.MentionUserRepository.getMentionUsersByChatMessageId"))
    })
    @Select("""
    SELECT * from chat_message_view 
    WHERE meeting_room_id = #{roomId}
    ORDER BY created_at Desc
    OFFSET #{offset} limit #{size}
""")
    List<ChatMessageResponse> getAllChatMessages(UUID roomId, int offset, int size);

    @ResultMap("ChatMessageMapper")
    @Select("""
    INSERT INTO chat_messages (chat_message_id, content, created_at, meeting_room_id, user_id) 
    VALUES (gen_random_uuid(),#{req.content},CURRENT_TIMESTAMP,#{roomId},#{userId}) 
    RETURNING *;
""")
    ChatMessageResponse createMessage(@Param("roomId") UUID roomId, @Param("req") ChatMessageRequest request, @Param("userId") UUID userId);

    @ResultMap("ChatMessageMapper")
    @Select("""
    SELECT * from chat_message_view WHERE chat_message_id = #{messageId} and meeting_room_id=#{roomId}
""")
    ChatMessageResponse getMessageById(@Param("roomId") UUID roomId,@Param("messageId") UUID messageId);

    @Delete("""
    DELETE FROM chat_messages 
    WHERE chat_message_id = #{messageId} AND user_id = #{userId}
""")
    int deleteMessage(@Param("messageId") UUID messageId, @Param("userId") UUID userId);


    @Insert("""
    <script>
    INSERT INTO chat_mentions (chat_message_id, user_id) VALUES
    <foreach collection='mentionUserIds' item='mentionUserId' separator=','>
    (#{chatMessageId}, #{mentionUserId})
    </foreach>
    </script>
""")
    void createMentionsBatch(@Param("chatMessageId") UUID chatMessageId, @Param("mentionUserIds") List<UUID> mentionUserIds);
}
