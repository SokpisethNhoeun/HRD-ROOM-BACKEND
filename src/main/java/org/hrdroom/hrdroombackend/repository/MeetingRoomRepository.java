package org.hrdroom.hrdroombackend.repository;

import org.apache.ibatis.annotations.*;
import org.hrdroom.hrdroombackend.model.entity.MeetingRoom;
import org.hrdroom.hrdroombackend.model.enumeration.MeetingRoomStatus;
import org.hrdroom.hrdroombackend.model.request.MeetingRoomRequest;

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
    FROM meeting_participant_sessions
    WHERE meeting_room_id = #{meetingRoomId}
      AND user_id = #{userId}
      AND left_at IS NULL
  )
  """)
    boolean isActiveParticipant(@Param("meetingRoomId") UUID meetingRoomId, @Param("userId") UUID userId);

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


    @Select("SELECT * FROM meeting_rooms mr JOIN meeting_participant_sessions mps on mr.meeting_room_id = mps.meeting_room_id WHERE mps.user_id = #{userId} LIMIT #{size} OFFSET #{offset}")
    List<MeetingRoom> getMyMeetingRoom(int offset, int size, UUID userId);
}
