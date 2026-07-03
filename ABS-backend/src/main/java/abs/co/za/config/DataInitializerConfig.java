package abs.co.za.config;

import abs.co.za.domain.Service;
import abs.co.za.domain.WorkingHour;
import abs.co.za.dto.branchDto.BranchRequestDto;
import abs.co.za.dto.serviceDto.ServiceRequestDto;
import abs.co.za.factory.ServiceFactory;
import abs.co.za.repository.IBranchRepository;
import abs.co.za.repository.IServiceRepository;
import abs.co.za.service.IBranchService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;

@Configuration
public class DataInitializerConfig {

    @Bean
    CommandLineRunner loadInitialData(
            IBranchService branchService,
            IBranchRepository branchRepository,
            IServiceRepository serviceRepository
    ) {
        return args -> {
            List<BranchRequestDto> branchDtos = Arrays.asList(
                BranchRequestDto.builder()
                    .branchName("Cape Town Central")
                    .address("Golden Acre, Strand Street, Foreshore, Cape Town, 8001")
                    .phoneNumber("0860102043")
                    .email("GoldenAcre@CapitecBank.co.za")
                    .workingHours(List.of(
                        new WorkingHour("MONDAY",    LocalTime.of(8,  0), LocalTime.of(17, 0)),
                        new WorkingHour("TUESDAY",   LocalTime.of(8,  0), LocalTime.of(17, 0)),
                        new WorkingHour("WEDNESDAY", LocalTime.of(8,  0), LocalTime.of(15, 0)),
                        new WorkingHour("THURSDAY",  LocalTime.of(8,  0), LocalTime.of(17, 0)),
                        new WorkingHour("FRIDAY",    LocalTime.of(9,  0), LocalTime.of(13, 0)),
                        new WorkingHour("SATURDAY",  LocalTime.of(9,  0), LocalTime.of(15, 0))
                    )).build(),
                BranchRequestDto.builder()
                    .branchName("Stellenbosch Head Office")
                    .address("5 Neutron Rd, Techno Park, Stellenbosch, 7600")
                    .phoneNumber("0218095900")
                    .email("Stellenbosch@CapitecBank.co.za")
                    .workingHours(List.of(
                        new WorkingHour("MONDAY",    LocalTime.of(8, 0), LocalTime.of(17, 0)),
                        new WorkingHour("TUESDAY",   LocalTime.of(8, 0), LocalTime.of(17, 0)),
                        new WorkingHour("WEDNESDAY", LocalTime.of(8, 0), LocalTime.of(15, 0)),
                        new WorkingHour("THURSDAY",  LocalTime.of(8, 0), LocalTime.of(17, 0)),
                        new WorkingHour("FRIDAY",    LocalTime.of(8, 0), LocalTime.of(13, 0)),
                        new WorkingHour("SATURDAY",  LocalTime.of(8, 0), LocalTime.of(15, 0))
                    )).build(),
                BranchRequestDto.builder()
                    .branchName("Canal Walk")
                    .address("Shop 171, Century Blvd, Century City, Cape Town, 7441")
                    .phoneNumber("0217628931")
                    .email("CanalWalk@CapitecBank.co.za")
                    .workingHours(List.of(
                        new WorkingHour("MONDAY",    LocalTime.of(9, 0), LocalTime.of(18, 0)),
                        new WorkingHour("TUESDAY",   LocalTime.of(9, 0), LocalTime.of(18, 0)),
                        new WorkingHour("WEDNESDAY", LocalTime.of(9, 0), LocalTime.of(18, 0)),
                        new WorkingHour("THURSDAY",  LocalTime.of(9, 0), LocalTime.of(18, 0)),
                        new WorkingHour("FRIDAY",    LocalTime.of(9, 0), LocalTime.of(18, 0)),
                        new WorkingHour("SATURDAY",  LocalTime.of(9, 0), LocalTime.of(15, 0)),
                        new WorkingHour("SUNDAY",    LocalTime.of(9, 0), LocalTime.of(13, 0))
                    )).build(),
                BranchRequestDto.builder()
                    .branchName("Woodstock")
                    .address("172 Victoria Rd, Woodstock, Cape Town, 7915")
                    .phoneNumber("0219411377")
                    .email("Woodstock@CapitecBank.co.za")
                    .workingHours(List.of(
                        new WorkingHour("MONDAY",    LocalTime.of(8,   0), LocalTime.of(17, 0)),
                        new WorkingHour("TUESDAY",   LocalTime.of(8,   0), LocalTime.of(17, 0)),
                        new WorkingHour("WEDNESDAY", LocalTime.of(8,  30), LocalTime.of(17, 0)),
                        new WorkingHour("THURSDAY",  LocalTime.of(8,   0), LocalTime.of(17, 0)),
                        new WorkingHour("FRIDAY",    LocalTime.of(8,   0), LocalTime.of(13, 0)),
                        new WorkingHour("SATURDAY",  LocalTime.of(8,   0), LocalTime.of(13, 0))
                    )).build(),
                BranchRequestDto.builder()
                    .branchName("Rondebosch")
                    .address("Main Rd, Rondebosch, Cape Town, 7700")
                    .phoneNumber("0860102043")
                    .email("Rondebosch@CapitecBank.co.za")
                    .workingHours(List.of(
                        new WorkingHour("MONDAY",    LocalTime.of(8,   0), LocalTime.of(17, 0)),
                        new WorkingHour("TUESDAY",   LocalTime.of(8,   0), LocalTime.of(17, 0)),
                        new WorkingHour("WEDNESDAY", LocalTime.of(8,  30), LocalTime.of(17, 0)),
                        new WorkingHour("THURSDAY",  LocalTime.of(8,   0), LocalTime.of(17, 0)),
                        new WorkingHour("FRIDAY",    LocalTime.of(8,   0), LocalTime.of(15, 0)),
                        new WorkingHour("SATURDAY",  LocalTime.of(8,   0), LocalTime.of(13, 0))
                    )).build(),
                BranchRequestDto.builder()
                    .branchName("Bellville")
                    .address("72 Voortrekker Rd, Bellville, Cape Town, 7530")
                    .phoneNumber("0219460500")
                    .email("Bellville@CapitecBank.co.za")
                    .workingHours(List.of(
                        new WorkingHour("MONDAY",    LocalTime.of(8,  0), LocalTime.of(17, 0)),
                        new WorkingHour("TUESDAY",   LocalTime.of(8,  0), LocalTime.of(17, 0)),
                        new WorkingHour("WEDNESDAY", LocalTime.of(8,  0), LocalTime.of(17, 0)),
                        new WorkingHour("THURSDAY",  LocalTime.of(8,  0), LocalTime.of(17, 0)),
                        new WorkingHour("FRIDAY",    LocalTime.of(8,  0), LocalTime.of(13, 0)),
                        new WorkingHour("SATURDAY",  LocalTime.of(8,  0), LocalTime.of(13, 0))
                    )).build(),
                BranchRequestDto.builder()
                    .branchName("Claremont")
                    .address("Shop G48, Cavendish Square, Dreyer St, Claremont, Cape Town, 7708")
                    .phoneNumber("0216741234")
                    .email("Claremont@CapitecBank.co.za")
                    .workingHours(List.of(
                        new WorkingHour("MONDAY",    LocalTime.of(9,  0), LocalTime.of(18, 0)),
                        new WorkingHour("TUESDAY",   LocalTime.of(9,  0), LocalTime.of(18, 0)),
                        new WorkingHour("WEDNESDAY", LocalTime.of(9,  0), LocalTime.of(18, 0)),
                        new WorkingHour("THURSDAY",  LocalTime.of(9,  0), LocalTime.of(18, 0)),
                        new WorkingHour("FRIDAY",    LocalTime.of(9,  0), LocalTime.of(18, 0)),
                        new WorkingHour("SATURDAY",  LocalTime.of(9,  0), LocalTime.of(15, 0)),
                        new WorkingHour("SUNDAY",    LocalTime.of(9,  0), LocalTime.of(13, 0))
                    )).build(),
                BranchRequestDto.builder()
                    .branchName("Somerset West")
                    .address("Shop 120, Somerset Mall, Main Rd, Somerset West, 7130")
                    .phoneNumber("0218515678")
                    .email("SomersetWest@CapitecBank.co.za")
                    .workingHours(List.of(
                        new WorkingHour("MONDAY",    LocalTime.of(9,  0), LocalTime.of(18, 0)),
                        new WorkingHour("TUESDAY",   LocalTime.of(9,  0), LocalTime.of(18, 0)),
                        new WorkingHour("WEDNESDAY", LocalTime.of(9,  0), LocalTime.of(18, 0)),
                        new WorkingHour("THURSDAY",  LocalTime.of(9,  0), LocalTime.of(18, 0)),
                        new WorkingHour("FRIDAY",    LocalTime.of(9,  0), LocalTime.of(18, 0)),
                        new WorkingHour("SATURDAY",  LocalTime.of(9,  0), LocalTime.of(15, 0)),
                        new WorkingHour("SUNDAY",    LocalTime.of(10, 0), LocalTime.of(13, 0))
                    )).build(),
                BranchRequestDto.builder()
                    .branchName("Paarl")
                    .address("Shop 45, Paarl Mall, Cecilia St, Paarl, 7646")
                    .phoneNumber("0218631456")
                    .email("Paarl@CapitecBank.co.za")
                    .workingHours(List.of(
                        new WorkingHour("MONDAY",    LocalTime.of(8,  30), LocalTime.of(17, 0)),
                        new WorkingHour("TUESDAY",   LocalTime.of(8,  30), LocalTime.of(17, 0)),
                        new WorkingHour("WEDNESDAY", LocalTime.of(8,  30), LocalTime.of(17, 0)),
                        new WorkingHour("THURSDAY",  LocalTime.of(8,  30), LocalTime.of(17, 0)),
                        new WorkingHour("FRIDAY",    LocalTime.of(8,  30), LocalTime.of(13, 0)),
                        new WorkingHour("SATURDAY",  LocalTime.of(8,  30), LocalTime.of(13, 0))
                    )).build(),
                BranchRequestDto.builder()
                    .branchName("George")
                    .address("Shop 12, Outeniqua Mall, York St, George, 6529")
                    .phoneNumber("0448741200")
                    .email("George@CapitecBank.co.za")
                    .workingHours(List.of(
                        new WorkingHour("MONDAY",    LocalTime.of(9,  0), LocalTime.of(17, 0)),
                        new WorkingHour("TUESDAY",   LocalTime.of(9,  0), LocalTime.of(17, 0)),
                        new WorkingHour("WEDNESDAY", LocalTime.of(9,  0), LocalTime.of(17, 0)),
                        new WorkingHour("THURSDAY",  LocalTime.of(9,  0), LocalTime.of(17, 0)),
                        new WorkingHour("FRIDAY",    LocalTime.of(9,  0), LocalTime.of(13, 0)),
                        new WorkingHour("SATURDAY",  LocalTime.of(9,  0), LocalTime.of(13, 0))
                    )).build(),
                BranchRequestDto.builder()
                    .branchName("Mossel Bay")
                    .address("Shop 22, Bayshore Mall, Marsh St, Mossel Bay, 6506")
                    .phoneNumber("0448005600")
                    .email("MosselBay@CapitecBank.co.za")
                    .workingHours(List.of(
                        new WorkingHour("MONDAY",    LocalTime.of(8,  30), LocalTime.of(17, 0)),
                        new WorkingHour("TUESDAY",   LocalTime.of(8,  30), LocalTime.of(17, 0)),
                        new WorkingHour("WEDNESDAY", LocalTime.of(8,  30), LocalTime.of(17, 0)),
                        new WorkingHour("THURSDAY",  LocalTime.of(8,  30), LocalTime.of(17, 0)),
                        new WorkingHour("FRIDAY",    LocalTime.of(8,  30), LocalTime.of(13, 0)),
                        new WorkingHour("SATURDAY",  LocalTime.of(9,  0), LocalTime.of(13, 0))
                    )).build(),
                BranchRequestDto.builder()
                    .branchName("Tygervalley")
                    .address("Shop 55, Tygervalley Centre, Willie van Schoor Ave, Bellville, Cape Town, 7530")
                    .phoneNumber("0219104500")
                    .email("Tygervalley@CapitecBank.co.za")
                    .workingHours(List.of(
                        new WorkingHour("MONDAY",    LocalTime.of(9,  0), LocalTime.of(18, 0)),
                        new WorkingHour("TUESDAY",   LocalTime.of(9,  0), LocalTime.of(18, 0)),
                        new WorkingHour("WEDNESDAY", LocalTime.of(9,  0), LocalTime.of(18, 0)),
                        new WorkingHour("THURSDAY",  LocalTime.of(9,  0), LocalTime.of(18, 0)),
                        new WorkingHour("FRIDAY",    LocalTime.of(9,  0), LocalTime.of(18, 0)),
                        new WorkingHour("SATURDAY",  LocalTime.of(9,  0), LocalTime.of(15, 0)),
                        new WorkingHour("SUNDAY",    LocalTime.of(9,  0), LocalTime.of(13, 0))
                    )).build(),
                BranchRequestDto.builder()
                    .branchName("Mitchells Plain")
                    .address("Shop 8, Promenade Mall, Klipfontein Rd, Mitchells Plain, Cape Town, 7785")
                    .phoneNumber("0217614300")
                    .email("MitchellsPlain@CapitecBank.co.za")
                    .workingHours(List.of(
                        new WorkingHour("MONDAY",    LocalTime.of(8,  0), LocalTime.of(17, 0)),
                        new WorkingHour("TUESDAY",   LocalTime.of(8,  0), LocalTime.of(17, 0)),
                        new WorkingHour("WEDNESDAY", LocalTime.of(8,  0), LocalTime.of(17, 0)),
                        new WorkingHour("THURSDAY",  LocalTime.of(8,  0), LocalTime.of(17, 0)),
                        new WorkingHour("FRIDAY",    LocalTime.of(8,  0), LocalTime.of(13, 0)),
                        new WorkingHour("SATURDAY",  LocalTime.of(8,  0), LocalTime.of(13, 0))
                    )).build(),
                BranchRequestDto.builder()
                    .branchName("Wynberg")
                    .address("23 Maynard Rd, Wynberg, Cape Town, 7800")
                    .phoneNumber("0217612100")
                    .email("Wynberg@CapitecBank.co.za")
                    .workingHours(List.of(
                        new WorkingHour("MONDAY",    LocalTime.of(8,  0), LocalTime.of(17, 0)),
                        new WorkingHour("TUESDAY",   LocalTime.of(8,  0), LocalTime.of(17, 0)),
                        new WorkingHour("WEDNESDAY", LocalTime.of(8,  30), LocalTime.of(17, 0)),
                        new WorkingHour("THURSDAY",  LocalTime.of(8,  0), LocalTime.of(17, 0)),
                        new WorkingHour("FRIDAY",    LocalTime.of(8,  0), LocalTime.of(13, 0)),
                        new WorkingHour("SATURDAY",  LocalTime.of(8,  0), LocalTime.of(13, 0))
                    )).build(),
                BranchRequestDto.builder()
                    .branchName("Hermanus")
                    .address("56 Main Rd, Hermanus, 7200")
                    .phoneNumber("0283123456")
                    .email("Hermanus@CapitecBank.co.za")
                    .workingHours(List.of(
                        new WorkingHour("MONDAY",    LocalTime.of(8,  30), LocalTime.of(16, 30)),
                        new WorkingHour("TUESDAY",   LocalTime.of(8,  30), LocalTime.of(16, 30)),
                        new WorkingHour("WEDNESDAY", LocalTime.of(8,  30), LocalTime.of(16, 30)),
                        new WorkingHour("THURSDAY",  LocalTime.of(8,  30), LocalTime.of(16, 30)),
                        new WorkingHour("FRIDAY",    LocalTime.of(8,  30), LocalTime.of(13, 0)),
                        new WorkingHour("SATURDAY",  LocalTime.of(9,  0), LocalTime.of(12, 0))
                    )).build()
            );

            for (BranchRequestDto dto : branchDtos) {
                if (!branchRepository.existsByBranchName(dto.getBranchName())) {
                    branchService.save(dto);
                }
            }

            List<ServiceRequestDto> serviceDtos = Arrays.asList(
                ServiceRequestDto.builder()
                    .name("Transact")
                    .description("Day-to-day banking: transfers, payments, withdrawals, deposits, bill-payments and P2P moves.")
                    .requirements(List.of("ID Document"))
                    .build(),
                ServiceRequestDto.builder()
                    .name("Credit")
                    .description("Access credit facilities: loans, credit-card, overdraft solutions.")
                    .requirements(List.of("ID Document", "Proof of Income"))
                    .build(),
                ServiceRequestDto.builder()
                    .name("Save")
                    .description("Open and manage savings or deposit accounts.")
                    .requirements(List.of("ID Document", "Proof of Address"))
                    .build(),
                ServiceRequestDto.builder()
                    .name("Insure")
                    .description("Insurance and protection products: life, property, health or asset cover.")
                    .requirements(List.of("ID Document", "Insurance Application Form"))
                    .build(),
                ServiceRequestDto.builder()
                    .name("Business Enquiry")
                    .description("Business-banking services: business accounts, commercial loans, business support.")
                    .requirements(List.of("Business Registration", "ID Document"))
                    .build()
            );

            for (ServiceRequestDto dto : serviceDtos) {
                Service service = ServiceFactory.createService(dto);
                if (service != null && !serviceRepository.existsByName(service.getName())) {
                    serviceRepository.save(service);
                }
            }
        };
    }
}
