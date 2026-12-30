package com.agrimeteo.fieldmanagement;

import com.agrimeteo.fieldmanagement.dto.ParcelRequest;
import com.agrimeteo.fieldmanagement.messaging.EventPublisher;
import com.agrimeteo.fieldmanagement.messaging.FieldConfigured;
import com.agrimeteo.fieldmanagement.model.Parcel;
import com.agrimeteo.fieldmanagement.repository.ParcelRepository;
import com.agrimeteo.fieldmanagement.security.CurrentUser;
import com.agrimeteo.fieldmanagement.service.ParcelService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ParcelServiceTests {

    private final ParcelRepository repository = mock(ParcelRepository.class);
    private final EventPublisher publisher = mock(EventPublisher.class);
    private final ParcelService service = new ParcelService(repository, publisher, new CurrentUser());

    @AfterEach
    void clear() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void laCreationAppartientALUtilisateurEtPublieFieldConfigured() {
        login("amine", "ROLE_user");
        when(repository.save(any())).thenAnswer(i -> i.getArgument(0));
        ParcelRequest request = new ParcelRequest();
        request.setName("P1");
        request.setOwnerId("quelquun-dautre");

        assertThat(service.createParcel(request).getOwnerId()).isEqualTo("amine");
        verify(publisher).publish(eq("field.configured"), eq("FieldConfigured"), any(FieldConfigured.class));
    }

    @Test
    void unUtilisateurNeLitPasLaParcelleDunAutre() {
        login("amine", "ROLE_user");
        Parcel parcel = new Parcel();
        parcel.setOwnerId("ahmed");
        when(repository.findById("1")).thenReturn(Optional.of(parcel));

        assertThatThrownBy(() -> service.getParcelById("1")).isInstanceOf(AccessDeniedException.class);
    }

    private void login(String name, String role) {
        SecurityContextHolder.getContext().setAuthentication(new TestingAuthenticationToken(name, "", role));
    }
}
