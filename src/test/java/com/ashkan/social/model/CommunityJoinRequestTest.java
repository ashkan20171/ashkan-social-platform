
package com.ashkan.social.model;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

class CommunityJoinRequestTest {

    @Test
    void requestCanMoveFromPendingToApprovedOrRejected() throws Exception {
        CommunityJoinRequest request = new CommunityJoinRequest();

        Field status = CommunityJoinRequest.class.getDeclaredField("status");
        status.setAccessible(true);

        assertEquals("PENDING", status.get(request));

        request.setStatus("APPROVED");
        assertEquals("APPROVED", status.get(request));

        request.setStatus("REJECTED");
        assertEquals("REJECTED", status.get(request));
    }
}
