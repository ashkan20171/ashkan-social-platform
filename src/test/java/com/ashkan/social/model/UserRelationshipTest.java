package com.ashkan.social.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class UserRelationshipTest {
    @Test
    void blockRelationshipStoresItsType() {
        AppUser owner = new AppUser("owner_test", "owner@test.example", "encoded", "Owner");
        AppUser target = new AppUser("target_test", "target@test.example", "encoded", "Target");
        UserRelationship relationship = new UserRelationship(owner, target, "BLOCK");
        assertEquals("BLOCK", relationship.getType());
        assertEquals(owner, relationship.getOwner());
        assertEquals(target, relationship.getTarget());
    }

    @Test
    void restrictRelationshipStoresItsType() {
        AppUser owner = new AppUser("owner_test2", "owner2@test.example", "encoded", "Owner");
        AppUser target = new AppUser("target_test2", "target2@test.example", "encoded", "Target");
        UserRelationship relationship = new UserRelationship(owner, target, "RESTRICT");
        assertEquals("RESTRICT", relationship.getType());
    }
}
