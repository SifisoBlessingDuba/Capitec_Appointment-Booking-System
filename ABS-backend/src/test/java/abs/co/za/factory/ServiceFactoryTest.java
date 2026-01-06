package abs.co.za.factory;

import abs.co.za.domain.Service;
import abs.co.za.dto.serviceDto.ServiceRequestDto;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

class ServiceFactoryTest {

    @Test
    void createService_success() {
        ServiceRequestDto dto = ServiceRequestDto.builder()
                .name("Account Opening")
                .description("Process for creating new bank accounts")
                .requirements(Arrays.asList("Proof of Address", "Initial Deposit"))
                .build();

        Service service = ServiceFactory.createService(dto);

        assertNotNull(service);
        assertEquals("Account Opening", service.getName());
        assertEquals("Process for creating new bank accounts", service.getDescription());
        assertEquals(Arrays.asList("Proof of Address", "Initial Deposit"), service.getRequirements());
    }

    @Test
    void createService_nullName_returnsNull() {
        ServiceRequestDto dto = ServiceRequestDto.builder()
                .name(null)
                .description("Some description")
                .requirements(Arrays.asList("Proof of Address", "Initial Deposit"))
                .build();

        Service service = ServiceFactory.createService(dto);

        assertNull(service);
    }

    @Test
    void createService_emptyName_returnsNull() {
        ServiceRequestDto dto = ServiceRequestDto.builder()
                .name("")
                .description("Some description")
                .requirements(Arrays.asList("Proof of Address", "Initial Deposit"))
                .build();

        Service service = ServiceFactory.createService(dto);

        assertNull(service);
    }

    @Test
    void createService_nullDescription_returnsNull() {
        ServiceRequestDto dto = ServiceRequestDto.builder()
                .name("Account Opening")
                .description(null)
                .requirements(Arrays.asList("Proof of Address", "Initial Deposit"))
                .build();

        Service service = ServiceFactory.createService(dto);

        assertNull(service);
    }

    @Test
    void createService_emptyDescription_returnsNull() {
        ServiceRequestDto dto = ServiceRequestDto.builder()
                .name("Account Opening")
                .description("")
                .requirements(Arrays.asList("Proof of Address", "Initial Deposit"))
                .build();

        Service service = ServiceFactory.createService(dto);

        assertNull(service);
    }
    @Test
    void createService_nullRequirements_returnsNull() {
        ServiceRequestDto dto = ServiceRequestDto.builder()
                .name("Account Opening")
                .description("Some description")
                .requirements(null)
                .build();

        Service service = ServiceFactory.createService(dto);

        assertNull(service);
    }
    @Test
    void createService_emptyRequirements_returnsNull() {
        ServiceRequestDto dto = ServiceRequestDto.builder()
                .name("Account Opening")
                .description("Some description")
                .requirements(Collections.emptyList())
                .build();
        Service service = ServiceFactory.createService(dto);

        assertNull(service);
    }
}
