package com.gymprogress.app;

import com.gymprogress.api.dto.InviteCodeCreateDto;
import com.gymprogress.api.dto.InviteCodeDto;
import com.gymprogress.api.dto.UserDto;
import com.gymprogress.domain.InviteCodeEntity;
import com.gymprogress.domain.UserEntity;
import com.gymprogress.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class InviteCodeServiceTest {
    UserRepository users = mock(UserRepository.class);
    InviteCodeRepository invites = mock(InviteCodeRepository.class);
    InviteMailer mailer = mock(InviteMailer.class);
    AuthService service = new AuthService(users, invites, mock(PasswordEncoder.class), mock(JwtService.class), mailer);

    UUID adminId = UUID.randomUUID();
    UUID userId = UUID.randomUUID();
    UserEntity admin = UserEntity.builder().id(adminId).username("admin").email("admin@example.com").isAdmin(true).build();
    UserEntity regular = UserEntity.builder().id(userId).username("anna").email("anna@example.com").isAdmin(false).build();

    @BeforeEach
    void setup() {
        when(users.findById(adminId)).thenReturn(java.util.Optional.of(admin));
        when(users.findById(userId)).thenReturn(java.util.Optional.of(regular));
        when(invites.save(any(InviteCodeEntity.class))).thenAnswer(inv -> {
            InviteCodeEntity e = inv.getArgument(0);
            e.setId(UUID.randomUUID());
            return e;
        });
    }

    @Test
    void nonAdminCannotGenerateOrList() {
        assertThrows(IllegalArgumentException.class, () -> service.generateInviteCode(userId, null));
        assertThrows(IllegalArgumentException.class, () -> service.listInviteCodes(userId));
        verifyNoInteractions(mailer);
        verify(invites, never()).save(any());
    }

    @Test
    void adminGeneratesCodeWithoutSendingMailWhenNoEmailGiven() {
        InviteCodeDto dto = service.generateInviteCode(adminId, null);

        assertEquals(8, dto.getCode().length());
        assertFalse(dto.isUsed());
        assertNull(dto.getEmailSent());
        verifyNoInteractions(mailer);
    }

    @Test
    void blankEmailIsTreatedAsNoEmail() {
        InviteCodeCreateDto request = new InviteCodeCreateDto();
        request.setEmail("   ");

        assertNull(service.generateInviteCode(adminId, request).getEmailSent());
        verifyNoInteractions(mailer);
    }

    @Test
    void adminGeneratesAndEmailsCode() {
        when(mailer.send(anyString(), anyString(), anyString())).thenReturn(true);
        InviteCodeCreateDto request = new InviteCodeCreateDto();
        request.setEmail(" friend@example.com ");
        request.setLanguage("en");

        InviteCodeDto dto = service.generateInviteCode(adminId, request);

        assertEquals(Boolean.TRUE, dto.getEmailSent());
        verify(mailer).send(eq("friend@example.com"), eq(dto.getCode()), eq("en"));
    }

    @Test
    void failedEmailStillReturnsTheSavedCode() {
        when(mailer.send(anyString(), anyString(), anyString())).thenReturn(false);
        InviteCodeCreateDto request = new InviteCodeCreateDto();
        request.setEmail("friend@example.com");

        InviteCodeDto dto = service.generateInviteCode(adminId, request);

        assertEquals(Boolean.FALSE, dto.getEmailSent());
        assertNotNull(dto.getCode());
        verify(invites).save(any(InviteCodeEntity.class));
    }

    @Test
    void listShowsUsedStateAndWhoRedeemedEachCode() {
        InviteCodeEntity free = InviteCodeEntity.builder().id(UUID.randomUUID()).code("FREE0001").build();
        InviteCodeEntity taken = InviteCodeEntity.builder().id(UUID.randomUUID()).code("TAKEN001")
                .used(true).usedBy(regular).usedAt(OffsetDateTime.now()).build();
        when(invites.findAllWithUsedBy()).thenReturn(List.of(free, taken));

        List<InviteCodeDto> list = service.listInviteCodes(adminId);

        assertEquals(2, list.size());
        assertFalse(list.get(0).isUsed());
        assertNull(list.get(0).getUsedByUsername());
        assertTrue(list.get(1).isUsed());
        assertEquals("anna", list.get(1).getUsedByUsername());
        assertEquals("anna@example.com", list.get(1).getUsedByEmail());
    }

    @Test
    void adminFlagIsSerializedAsIsAdmin() throws Exception {
        String json = new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(service.getCurrentUser(adminId));
        assertTrue(json.contains("\"isAdmin\":true"), json);
    }

    @Test
    void currentUserExposesAdminFlag() {
        assertEquals(Boolean.TRUE, service.getCurrentUser(adminId).getIsAdmin());
        UserDto regularDto = service.getCurrentUser(userId);
        assertEquals(Boolean.FALSE, regularDto.getIsAdmin());
    }
}
