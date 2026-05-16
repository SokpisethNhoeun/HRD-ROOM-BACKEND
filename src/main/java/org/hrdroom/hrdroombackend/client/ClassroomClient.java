package org.hrdroom.hrdroombackend.client;

import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(value = "${external.api.base-url}" + "classrooms")
public interface ClassroomClient {
    
}
