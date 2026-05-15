package org.hrdroom.hrdroombackend.repository;

import org.apache.ibatis.annotations.*;
import org.hrdroom.hrdroombackend.model.entity.ChatMessage;
import org.hrdroom.hrdroombackend.model.request.ChatMessageRequest;

import java.util.List;
import java.util.UUID;

@Mapper
public interface ChatMessageRepository {


    @Results(id = "ChatMessageMapper" ,value={
            @Result(property = "chatMessageId" , column = "chat_message_id"),
            @Result(property = "meetingRoomId" , column = "meeting_room_id")
    })
    @Select("""
    SELECT cm.*
    FROM chat_messages cm
    JOIN meeting_participant_sessions mps
        ON mps.meeting_room_id = cm.meeting_room_id
    WHERE cm.meeting_room_id = #{roomId}
      AND mps.user_id = #{userId}
    ORDER BY cm.created_at ASC
    OFFSET #{offset}
    LIMIT #{size}
""")
    List<ChatMessage> getAllChatMessages(UUID roomId, int offset, int size,UUID userId);

    @ResultMap("ChatMessageMapper")
    @Select("""
    INSERT INTO chat_messages VALUES (gen_random_uuid(),#{req.content},CURRENT_TIMESTAMP,#{roomId},#{userId}) RETURNING *;
""")
    ChatMessage createMessage(UUID roomId,@Param("req") ChatMessageRequest request, UUID userId);

    @ResultMap("ChatMessageMapper")
    @Select("""
    SELECT cm.*
    FROM chat_messages cm
    JOIN meeting_participant_sessions mps ON mps.meeting_room_id = cm.meeting_room_id
    WHERE cm.chat_message_id = #{messageId} AND mps.user_id = #{userId}
""")
    ChatMessage getMessageById(@Param("messageId") UUID messageId, @Param("userId") UUID userId);

    @Delete("""
    DELETE FROM chat_messages 
    WHERE chat_message_id = #{messageId} AND user_id = #{userId}
""")
    int deleteMessage(@Param("messageId") UUID messageId, @Param("userId") UUID userId);
}
