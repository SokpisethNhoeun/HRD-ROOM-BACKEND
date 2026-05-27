package org.hrdroom.hrdroombackend.repository;

import org.apache.ibatis.annotations.*;
import org.hrdroom.hrdroombackend.model.entity.MeetingRoom;
import org.hrdroom.hrdroombackend.model.enumeration.MeetingRoomStatus;
import org.hrdroom.hrdroombackend.model.request.MeetingRoomRequest;
import org.hrdroom.hrdroombackend.model.response.MeetingActiveUserResponse;
import org.hrdroom.hrdroombackend.model.response.MeetingParticipantResponse;
import org.hrdroom.hrdroombackend.model.response.MeetingRoomMemberDetailResponse;
import org.hrdroom.hrdroombackend.model.response.MeetingRoomPeerResponse;

import java.util.List;
import java.util.UUID;

@Mapper
public interface MeetingRoomRepository {


    @Select("""
    SELECT * FROM meeting_rooms WHERE assessment_id = #{assessment_id};
""")
    MeetingRoom getMeetingRoomByAssessmentId(UUID assessmentId);

    @Insert("""
    INSERT INTO meeting_rooms VALUES (DEFAULT,#{req.title},'OPENED'::meeting_status_enum,NULL,CURRENT_TIMESTAMP,#{req.assessmentId});
""")
    void createMeetingRoom(@Param("req") MeetingRoomRequest req);

    @Update("""
UPDATE meeting_rooms SET status = 'CLOSED'::meeting_status_enum WHERE meeting_room_id = #{meetingRoomId}
""")
    void  updateMeetingRoomToClosed(@Param("meetingRoomId") UUID meetingRoomId);

    @Select("""
  SELECT * FROM meeting_rooms
  WHERE meeting_room_id = #{meetingRoomId}
  """)
    MeetingRoom findMeetingRoomById(@Param("meetingRoomId") UUID meetingRoomId);

    @Select("""
  SELECT EXISTS (
    SELECT 1
    FROM meeting_rooms mr
    JOIN assessment_assigns am ON am.assessment_id = mr.assessment_id
    JOIN users u ON u.classroom_id = am.classroom_id
    WHERE mr.meeting_room_id = #{meetingRoomId}
      AND (u.academic_year_id = #{academicYearId}::UUID OR #{academicYearId}::UUID IS NULL)
      AND mr.status = 'OPENED'::meeting_status_enum
      AND u.user_id = #{userId}
  )
  """)
    boolean canJoinMeetingRoom(@Param("meetingRoomId") UUID meetingRoomId,@Param("academicYearId") UUID academicYearId , @Param("userId") UUID userId);

    @Select("""
  SELECT COUNT(*)
  FROM meeting_participant_sessions
  WHERE meeting_room_id = #{meetingRoomId}
    AND left_at IS NULL
    AND user_id = #{userId}
  """)
    int countActiveParticipants(@Param("meetingRoomId") UUID meetingRoomId, @Param("userId") UUID userId);


    @Update("UPDATE meeting_rooms SET status = #{status}::meeting_status_enum WHERE assessment_id = #{assessmentId}")
    void updateMeetingRoomStatusByAssessmentId(UUID assessmentId, MeetingRoomStatus status);


   @Select("""
SELECT mr.*
FROM meeting_rooms mr
JOIN assessment_assigns am
  ON am.assessment_id = mr.assessment_id
JOIN users u
  ON u.classroom_id = am.classroom_id
WHERE u.user_id = #{userId}
ORDER BY mr.created_at DESC
LIMIT #{size} OFFSET #{offset};
    
    
""")
    List<MeetingRoom> getMyMeetingRoom(int offset, int size, UUID userId);

    @Insert("""
    INSERT INTO meeting_rooms (meeting_room_id, title, status, closed_at, created_at, assessment_id)
    VALUES (gen_random_uuid(), #{req.title}, 'OPENED'::meeting_status_enum, NULL, CURRENT_TIMESTAMP, #{req.assessmentId})
""")
    @Options(useGeneratedKeys = true, keyProperty = "meetingRoomId", keyColumn = "meeting_room_id")
    void insertMeetingRoom(@Param("req") MeetingRoomRequest req);

    @Update("""
    UPDATE meeting_rooms
    SET status = 'OPENED'::meeting_status_enum,
        closed_at = NULL
    WHERE meeting_room_id = #{meetingRoomId}
""")
    void reopenMeetingRoom(@Param("meetingRoomId") UUID meetingRoomId);

    @Insert("""
    INSERT INTO meeting_participant_sessions (meeting_participant_session_id, joined_at, left_at, meeting_room_id, user_id)
    VALUES (gen_random_uuid(), CURRENT_TIMESTAMP, NULL, #{meetingRoomId}, #{userId})
""")
    void joinMeetingRoom(@Param("meetingRoomId") UUID meetingRoomId, @Param("userId") UUID userId);

    @Insert("""
    INSERT INTO meeting_participant_sessions (meeting_participant_session_id, joined_at, left_at, meeting_room_id, user_id, peer_id)
    VALUES (gen_random_uuid(), CURRENT_TIMESTAMP, NULL, #{meetingRoomId}, #{userId}, #{peerId})
""")
    void joinMeetingRoomWithPeer(@Param("meetingRoomId") UUID meetingRoomId,
                                 @Param("userId") UUID userId,
                                 @Param("peerId") String peerId);

    @Update("""
    UPDATE meeting_participant_sessions
    SET peer_id = #{peerId}
    WHERE meeting_room_id = #{meetingRoomId}
      AND user_id = #{userId}
      AND left_at IS NULL
""")
    int updateActivePeerId(@Param("meetingRoomId") UUID meetingRoomId,
                           @Param("userId") UUID userId,
                           @Param("peerId") String peerId);

    @Update("""
    UPDATE meeting_participant_sessions
    SET left_at = CURRENT_TIMESTAMP
    WHERE meeting_room_id = #{meetingRoomId}
      AND user_id = #{userId}
      AND left_at IS NULL
""")
    int leaveMeetingRoom(@Param("meetingRoomId") UUID meetingRoomId, @Param("userId") UUID userId);

    @Results({
            @Result(property = "meetingParticipantSessionId", column = "meeting_participant_session_id"),
            @Result(property = "userId",        column = "user_id"),
            @Result(property = "username",      column = "username"),
            @Result(property = "firstName",     column = "first_name"),
            @Result(property = "lastName",      column = "last_name"),
            @Result(property = "profileImage",  column = "profile_image"),
            @Result(property = "joinedAt",      column = "joined_at"),
            @Result(property = "leftAt",        column = "left_at")
    })
    @Select("""
    SELECT mps.meeting_participant_session_id,
           u.user_id, u.username, u.first_name, u.last_name, u.profile_image,
           mps.joined_at, mps.left_at
    FROM meeting_participant_sessions mps
    JOIN users u ON u.user_id = mps.user_id
    WHERE mps.meeting_room_id = #{meetingRoomId}
    ORDER BY mps.joined_at DESC
""")
    List<MeetingParticipantResponse> findParticipants(@Param("meetingRoomId") UUID meetingRoomId);

    @Select("""
    SELECT EXISTS (
      SELECT 1 FROM meeting_participant_sessions
      WHERE meeting_room_id = #{meetingRoomId} AND user_id = #{userId}
    )
""")
    boolean hasParticipantRecord(@Param("meetingRoomId") UUID meetingRoomId, @Param("userId") UUID userId);

    @Select("""
    SELECT * FROM meeting_rooms
    WHERE status = #{status}::meeting_status_enum
    ORDER BY created_at DESC
    LIMIT #{size} OFFSET #{offset}
""")
    List<MeetingRoom> listMeetingRoomsByStatus(@Param("status") MeetingRoomStatus status,
                                               @Param("offset") int offset,
                                               @Param("size") int size);

    @Select("""
    SELECT * FROM meeting_rooms
    ORDER BY created_at DESC
    LIMIT #{size} OFFSET #{offset}
""")
    List<MeetingRoom> listMeetingRooms(@Param("offset") int offset,
                                       @Param("size") int size);

    @Select("""
    SELECT COUNT(DISTINCT u.user_id)
    FROM meeting_rooms mr
    JOIN assessment_assigns am ON am.assessment_id = mr.assessment_id
    JOIN users u ON u.classroom_id = am.classroom_id
    WHERE mr.meeting_room_id = #{meetingRoomId}
""")
    int countTotalEligibleMembers(@Param("meetingRoomId") UUID meetingRoomId);

    @Results({
            @Result(property = "userId",       column = "user_id"),
            @Result(property = "username",     column = "username"),
            @Result(property = "firstName",    column = "first_name"),
            @Result(property = "lastName",     column = "last_name"),
            @Result(property = "profileImage", column = "profile_image"),
            @Result(property = "classroomName", column = "classroom_id")
    })
    @Select("""
    SELECT DISTINCT u.user_id, u.username, u.first_name, u.last_name, u.profile_image,u.classroom_id
    FROM meeting_rooms mr
    JOIN assessment_assigns am ON am.assessment_id = mr.assessment_id
    JOIN users u ON u.classroom_id = am.classroom_id
    WHERE mr.meeting_room_id = #{meetingRoomId}
    ORDER BY u.first_name, u.last_name
""")
    List<MeetingRoomMemberDetailResponse> findEligibleMembers(@Param("meetingRoomId") UUID meetingRoomId);

    @Select("""
    SELECT COUNT(DISTINCT user_id)
    FROM meeting_participant_sessions
    WHERE meeting_room_id = #{meetingRoomId}
      AND left_at IS NULL
""")
    int countActiveInRoom(@Param("meetingRoomId") UUID meetingRoomId);

    @Select("""
    SELECT COUNT(*)
    FROM meeting_participant_sessions
    WHERE meeting_room_id = #{meetingRoomId}
      AND peer_id = #{peerId}
      AND user_id <> #{userId}
      AND left_at IS NULL
""")
    int countActivePeerIdOwnedByOtherUser(@Param("meetingRoomId") UUID meetingRoomId,
                                          @Param("peerId") String peerId,
                                          @Param("userId") UUID userId);

    @Results({
            @Result(property = "userId",       column = "user_id"),
            @Result(property = "username",     column = "username"),
            @Result(property = "firstName",    column = "first_name"),
            @Result(property = "lastName",     column = "last_name"),
            @Result(property = "profileImage", column = "profile_image")
    })
    @Select("""
    SELECT DISTINCT u.user_id, u.username, u.first_name, u.last_name, u.profile_image
    FROM meeting_participant_sessions mps
    JOIN users u ON u.user_id = mps.user_id
    WHERE mps.meeting_room_id = #{meetingRoomId}
      AND mps.left_at IS NULL
""")
    List<MeetingActiveUserResponse> findActiveUsers(@Param("meetingRoomId") UUID meetingRoomId);

    @Results({
            @Result(property = "userId",       column = "user_id"),
            @Result(property = "peerId",       column = "peer_id"),
            @Result(property = "username",     column = "username"),
            @Result(property = "firstName",    column = "first_name"),
            @Result(property = "lastName",     column = "last_name"),
            @Result(property = "profileImage", column = "profile_image"),
            @Result(property = "joinedAt",     column = "joined_at")
    })
    @Select("""
    SELECT DISTINCT ON (u.user_id)
           u.user_id, mps.peer_id, u.username, u.first_name, u.last_name, u.profile_image, mps.joined_at
    FROM meeting_participant_sessions mps
    JOIN users u ON u.user_id = mps.user_id
    WHERE mps.meeting_room_id = #{meetingRoomId}
      AND mps.left_at IS NULL
      AND mps.peer_id IS NOT NULL
      AND mps.peer_id <> ''
    ORDER BY u.user_id, mps.joined_at DESC
""")
    List<MeetingRoomPeerResponse> findActivePeers(@Param("meetingRoomId") UUID meetingRoomId);

    @Results({
            @Result(property = "userId",       column = "user_id"),
            @Result(property = "peerId",       column = "peer_id"),
            @Result(property = "username",     column = "username"),
            @Result(property = "firstName",    column = "first_name"),
            @Result(property = "lastName",     column = "last_name"),
            @Result(property = "profileImage", column = "profile_image"),
            @Result(property = "joinedAt",     column = "joined_at")
    })
    @Select("""
    SELECT u.user_id, mps.peer_id, u.username, u.first_name, u.last_name, u.profile_image, mps.joined_at
    FROM meeting_participant_sessions mps
    JOIN users u ON u.user_id = mps.user_id
    WHERE mps.meeting_room_id = #{meetingRoomId}
      AND mps.user_id = #{userId}
      AND mps.left_at IS NULL
      AND mps.peer_id IS NOT NULL
      AND mps.peer_id <> ''
    ORDER BY mps.joined_at DESC
    LIMIT 1
""")
    MeetingRoomPeerResponse findActivePeerByUser(@Param("meetingRoomId") UUID meetingRoomId,
                                                 @Param("userId") UUID userId);

    @Results({
            @Result(property = "meetingParticipantSessionId", column = "meeting_participant_session_id"),
            @Result(property = "userId",        column = "user_id"),
            @Result(property = "username",      column = "username"),
            @Result(property = "firstName",     column = "first_name"),
            @Result(property = "lastName",      column = "last_name"),
            @Result(property = "profileImage",  column = "profile_image"),
            @Result(property = "joinedAt",      column = "joined_at"),
            @Result(property = "leftAt",        column = "left_at")
    })
    @Select("""
    SELECT mps.meeting_participant_session_id,
           u.user_id, u.username, u.first_name, u.last_name, u.profile_image,
           mps.joined_at, mps.left_at
    FROM meeting_participant_sessions mps
    JOIN users u ON u.user_id = mps.user_id
    WHERE mps.meeting_room_id = #{meetingRoomId}
    ORDER BY mps.joined_at DESC
    LIMIT #{size} OFFSET #{offset}
""")
    List<MeetingParticipantResponse> findSessionHistory(@Param("meetingRoomId") UUID meetingRoomId,
                                                       @Param("offset") int offset,
                                                       @Param("size") int size);
}
