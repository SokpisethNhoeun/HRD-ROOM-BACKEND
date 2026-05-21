package org.hrdroom.hrdroombackend.controller;


import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import jakarta.ws.rs.PathParam;
import lombok.RequiredArgsConstructor;
import org.hrdroom.hrdroombackend.model.entity.MeetingRoom;
import org.hrdroom.hrdroombackend.model.response.ApiResponse;
import org.hrdroom.hrdroombackend.service.MeetingRoomService;
import org.hrdroom.hrdroombackend.utils.UserAuthenticated;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/meeting-room")
@SecurityRequirement(name = "bearerAuth")
@Validated
@RequiredArgsConstructor
@Tag(name = "Meeting room", description = "Endpoints for meeting room")
public class MeetingRoomController {

private  final MeetingRoomService meetingRoomService;
    private final UserAuthenticated userAuthenticated;


    @Operation(description = "get meeting room by meeting id")
    @GetMapping("/{meetingRoomId}")
    public ResponseEntity<ApiResponse<MeetingRoom>> findMeetingRoomById(@PathVariable UUID meetingRoomId)
    {
        MeetingRoom meetingRoom = meetingRoomService.findMeetingRoomById(meetingRoomId);
        return ResponseEntity.ok(ApiResponse.success("get MeetingRoom By meetingRoomId successfully",meetingRoom));
    }

    @Operation(description = "get my meeting")
    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<MeetingRoom>>> getMyMeetingRoom(@Positive  @RequestParam(defaultValue = "1") int page, @Positive @RequestParam(defaultValue = "10") int size)
    {
        List<MeetingRoom> meetingRoom = meetingRoomService.getMyMeetingRoom(page,size);
        return ResponseEntity.ok(ApiResponse.success("get MeetingRoom successfully",meetingRoom));
    }

    @Operation(description = "update meeting room to closed")
    @PutMapping("/{meetingRoomId}")
    public ResponseEntity<ApiResponse<Void>> updateMeetingRoomToClosed(@PathVariable UUID meetingRoomId) {
        meetingRoomService.updateMeetingRoomToClosed(meetingRoomId);
        return ResponseEntity.ok(ApiResponse.success("update meeting room to closed successfully"));
    }




}
