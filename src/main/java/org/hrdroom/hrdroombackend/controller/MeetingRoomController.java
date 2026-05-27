package org.hrdroom.hrdroombackend.controller;


import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.hrdroom.hrdroombackend.model.entity.MeetingRoom;
import org.hrdroom.hrdroombackend.model.enumeration.MeetingRoomStatus;
import org.hrdroom.hrdroombackend.model.request.MeetingRoomInviteRequest;
import org.hrdroom.hrdroombackend.model.request.MeetingRoomRequest;
import org.hrdroom.hrdroombackend.model.response.ApiResponse;
import org.hrdroom.hrdroombackend.model.response.MeetingActiveUserResponse;
import org.hrdroom.hrdroombackend.model.response.MeetingParticipantResponse;
import org.hrdroom.hrdroombackend.model.response.MeetingRoomStatsResponse;
import org.hrdroom.hrdroombackend.model.response.MeetingRoomMemberDetailResponse;
import org.hrdroom.hrdroombackend.service.MeetingRoomService;
import org.hrdroom.hrdroombackend.utils.UserAuthenticated;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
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

    @Operation(description = "create a meeting room (teacher only)")
    @PreAuthorize("hasAuthority('teacher')")
    @PostMapping
    public ResponseEntity<ApiResponse<MeetingRoom>> createMeetingRoom(@Valid @RequestBody MeetingRoomRequest request) {
        MeetingRoom room = meetingRoomService.createAndReturnMeetingRoom(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("meeting room created", room, HttpStatus.CREATED));
    }

    @Operation(description = "reopen a closed meeting room (assessment owner only)")
    @PutMapping("/{meetingRoomId}/reopen")
    public ResponseEntity<ApiResponse<Void>> reopenMeetingRoom(@PathVariable UUID meetingRoomId) {
        meetingRoomService.reopenMeetingRoom(meetingRoomId);
        return ResponseEntity.ok(ApiResponse.success("meeting room reopened"));
    }

    @Operation(description = "join a meeting room")
    @PostMapping("/{meetingRoomId}/join")
    public ResponseEntity<ApiResponse<Void>> joinMeetingRoom(@PathVariable UUID meetingRoomId) {
        meetingRoomService.joinMeetingRoom(meetingRoomId);
        return ResponseEntity.ok(ApiResponse.success("joined meeting room"));
    }

    @Operation(description = "leave a meeting room")
    @PostMapping("/{meetingRoomId}/leave")
    public ResponseEntity<ApiResponse<Void>> leaveMeetingRoom(@PathVariable UUID meetingRoomId) {
        meetingRoomService.leaveMeetingRoom(meetingRoomId);
        return ResponseEntity.ok(ApiResponse.success("left meeting room"));
    }

    @Operation(description = "list participants of a meeting room")
    @GetMapping("/{meetingRoomId}/participants")
    public ResponseEntity<ApiResponse<List<MeetingParticipantResponse>>> getParticipants(@PathVariable UUID meetingRoomId) {
        List<MeetingParticipantResponse> participants = meetingRoomService.getParticipants(meetingRoomId);
        return ResponseEntity.ok(ApiResponse.success("participants fetched", participants));
    }

    @Operation(description = "invite users to a meeting room (assessment owner only)")
    @PreAuthorize("hasAuthority('teacher')")
    @PostMapping("/{meetingRoomId}/invite")
    public ResponseEntity<ApiResponse<Map<String, Integer>>> inviteUsers(
            @PathVariable UUID meetingRoomId,
            @Valid @RequestBody MeetingRoomInviteRequest request) {
        int invited = meetingRoomService.inviteUsers(meetingRoomId, request);
        return ResponseEntity.ok(ApiResponse.success("users invited", Map.of("invited", invited)));
    }

    @Operation(description = "list meeting rooms (teacher only) — optional status filter")
    @PreAuthorize("hasAuthority('teacher')")
    @GetMapping
    public ResponseEntity<ApiResponse<List<MeetingRoom>>> listMeetingRooms(
            @RequestParam(required = false) MeetingRoomStatus status,
            @Positive @RequestParam(defaultValue = "1") int page,
            @Positive @RequestParam(defaultValue = "20") int size) {
        List<MeetingRoom> rooms = meetingRoomService.listMeetingRooms(status, page, size);
        return ResponseEntity.ok(ApiResponse.success("meeting rooms fetched", rooms));
    }

    @Operation(description = "meeting room stats: totalMembers (eligible from classroom assignment) + activeCount (currently in room)")
    @GetMapping("/{meetingRoomId}/stats")
    public ResponseEntity<ApiResponse<MeetingRoomStatsResponse>> getStats(@PathVariable UUID meetingRoomId) {
        MeetingRoomStatsResponse stats = meetingRoomService.getStats(meetingRoomId);
        return ResponseEntity.ok(ApiResponse.success("meeting room stats fetched", stats));
    }

    @Operation(description = "snapshot of users currently inside the meeting room (live updates pushed via WS /topic/meeting-room/{id}/presence)")
    @GetMapping("/{meetingRoomId}/active-users")
    public ResponseEntity<ApiResponse<List<MeetingActiveUserResponse>>> getActiveUsers(@PathVariable UUID meetingRoomId) {
        List<MeetingActiveUserResponse> users = meetingRoomService.getActiveUsers(meetingRoomId);
        return ResponseEntity.ok(ApiResponse.success("active users fetched", users));
    }

    @Operation(description = "create a LiveKit access token for joining the meeting room video call")
    @GetMapping("/{meetingRoomId}/livekit-token")
    public ResponseEntity<ApiResponse<String>> getLiveKitToken(@PathVariable UUID meetingRoomId) {
        String token = meetingRoomService.createLiveKitToken(meetingRoomId);
        return ResponseEntity.ok(ApiResponse.success("livekit token generated", token));
    }

    @Operation(description = "full roster of every eligible member (all users in classrooms assigned to the assessment)")
    @GetMapping("/{meetingRoomId}/members")
    public ResponseEntity<ApiResponse<List<MeetingRoomMemberDetailResponse>>> getMembers(@PathVariable UUID meetingRoomId) {
        List<MeetingRoomMemberDetailResponse> members = meetingRoomService.getEligibleMembers(meetingRoomId);
        return ResponseEntity.ok(ApiResponse.success("meeting room members fetched", members));
    }

    @Operation(description = "paginated join/leave history for the meeting room")
    @GetMapping("/{meetingRoomId}/sessions")
    public ResponseEntity<ApiResponse<List<MeetingParticipantResponse>>> getSessionHistory(
            @PathVariable UUID meetingRoomId,
            @Positive @RequestParam(defaultValue = "1") int page,
            @Positive @RequestParam(defaultValue = "20") int size) {
        List<MeetingParticipantResponse> sessions = meetingRoomService.getSessionHistory(meetingRoomId, page, size);
        return ResponseEntity.ok(ApiResponse.success("session history fetched", sessions));
    }
}
