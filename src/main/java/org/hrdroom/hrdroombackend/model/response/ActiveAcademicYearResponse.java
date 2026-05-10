package org.hrdroom.hrdroombackend.model.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class ActiveAcademicYearResponse {
   String academicYearId;
   String name;
   Integer generation;
   String status;
   Date startDate;
   Date endDate;
   String version;
   Date createdAt;
   Date updatedAt;
}
