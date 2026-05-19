package org.hrdroom.hrdroombackend.repository;

import org.apache.ibatis.annotations.*;
import org.hrdroom.hrdroombackend.model.entity.MeetingRoom;
import org.hrdroom.hrdroombackend.model.request.MeetingRoomRequest;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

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
    void  updateMeetingRoom(@Param("meetingRoomId") UUID meetingRoomId);

    @Select("""
  SELECT * FROM meeting_rooms
  WHERE meeting_room_id = #{roomId}
  """)
    MeetingRoom findMeetingRoomById(UUID roomId);

    @Select("""
  SELECT EXISTS (
    SELECT 1
    FROM meeting_participant_sessions
    WHERE meeting_room_id = #{roomId}
      AND user_id = #{userId}
      AND left_at IS NULL
  )
  """)
    boolean isActiveParticipant(UUID roomId, UUID userId);

    @Select("""
  SELECT COUNT(*)
  FROM meeting_participant_sessions
  WHERE meeting_room_id = #{roomId}
    AND left_at IS NULL
    AND user_id = #{userId}
  """)
    int countActiveParticipants(UUID roomId, UUID userId);





}
