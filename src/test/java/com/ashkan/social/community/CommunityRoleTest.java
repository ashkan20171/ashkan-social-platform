package com.ashkan.social.community;

import com.ashkan.social.model.AppUser;
import com.ashkan.social.model.ChatGroup;
import com.ashkan.social.model.ChatGroupMember;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CommunityRoleTest {
    @Test
    void memberRoleCanBeChangedAndOwnerIdentityRemainsExplicit() {
        AppUser owner = new AppUser("owner", "owner@example.test", "encoded", "Owner");
        AppUser member = new AppUser("member", "member@example.test", "encoded", "Member");
        ChatGroup group = new ChatGroup("Design Circle", "A design community", "GROUP", "PUBLIC", owner);
        ChatGroupMember membership = new ChatGroupMember(group, member, "MEMBER");
        membership.setRole("MODERATOR");
        assertEquals("MODERATOR", membership.getRole());
        assertEquals(owner, group.getOwner());
    }
}
