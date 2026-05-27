package org.hrdroom.hrdroombackend.repository;

import org.apache.ibatis.annotations.*;
import org.hrdroom.hrdroombackend.model.request.ChatMessageRequest;
import org.hrdroom.hrdroombackend.model.response.ChatMessageResponse;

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
    WHERE meeting_room_id = #{meetingRoomId}
    ORDER BY created_at Desc
    OFFSET #{offset} limit #{size}
""")
    List<ChatMessageResponse> getAllChatMessages(@Param("meetingRoomId") UUID meetingRoomId, @Param("offset") int offset, @Param("size") int size);

    @ResultMap("ChatMessageMapper")
    @Select("""
    INSERT INTO chat_messages (chat_message_id, content, created_at, meeting_room_id, user_id) 
    VALUES (gen_random_uuid(),#{req.content},CURRENT_TIMESTAMP,#{meetingRoomId},#{userId}) 
    RETURNING *;
""")
    ChatMessageResponse createMessage(@Param("meetingRoomId") UUID meetingRoomId, @Param("req") ChatMessageRequest request, @Param("userId") UUID userId);

    @ResultMap("ChatMessageMapper")
    @Select("""
    SELECT * from chat_message_view WHERE chat_message_id = #{messageId} and meeting_room_id=#{meetingRoomId}
""")
    ChatMessageResponse getMessageById(@Param("meetingRoomId") UUID meetingRoomId,@Param("messageId") UUID messageId);

    @Delete("""
    DELETE FROM chat_messages
    WHERE chat_message_id = #{messageId} AND user_id = #{userId}
""")
    int deleteMessage(@Param("messageId") UUID messageId, @Param("userId") UUID userId);


    @Select("""
    INSERT INTO chat_mentions VALUES (DEFAULT,CURRENT_TIMESTAMP,#{chatMessageId},#{mentionUserId})
""")
    void createMention(UUID chatMessageId, UUID mentionUserId);

    @Update("""
    UPDATE chat_messages
    SET content = #{content}
    WHERE chat_message_id = #{messageId}
      AND meeting_room_id = #{meetingRoomId}
      AND user_id = #{userId}
""")
    int updateMessage(@Param("meetingRoomId") UUID meetingRoomId,
                      @Param("messageId") UUID messageId,
                      @Param("userId") UUID userId,
                      @Param("content") String content);

    @ResultMap("ChatMessageMapper")
    @Select("""
    SELECT * FROM chat_message_view
    WHERE meeting_room_id = #{meetingRoomId}
      AND content ILIKE '%' || #{q} || '%'
    ORDER BY created_at DESC
    OFFSET #{offset} LIMIT #{size}
""")
    List<ChatMessageResponse> searchMessages(@Param("meetingRoomId") UUID meetingRoomId,
                                             @Param("q") String q,
                                             @Param("offset") int offset,
                                             @Param("size") int size);
}
