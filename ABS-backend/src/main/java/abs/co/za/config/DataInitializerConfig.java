package abs.co.za.config;

import abs.co.za.domain.Branch;
import abs.co.za.domain.Service;
import abs.co.za.dto.branchDto.BranchRequestDto;
import abs.co.za.dto.serviceDto.ServiceRequestDto;
import abs.co.za.factory.BranchFactory;
import abs.co.za.factory.ServiceFactory;
import abs.co.za.repository.IBranchRepository;
import abs.co.za.repository.IServiceRepository;
import abs.co.za.domain.WorkingHour;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;

@Configuration
public class DataInitializerConfig {
    @Bean
    CommandLineRunner loadInitialData(IBranchRepository branchRepository, IServiceRepository serviceRepository) {
        return args -> {
            List<BranchRequestDto> branchDtos = Arrays.asList(
                BranchRequestDto.builder().branchName("Cape Town Central").address("Goldern Arce, Strand Street, Foreshore, Cape Town, 8001").phoneNumber("0860 102 043").email("GoldernArce@CapitecBank.co.za").workingHours(List.of(
                    new WorkingHour("Monday", LocalTime.of(8,0), LocalTime.of(17,0)),
                    new WorkingHour("Tuesday", LocalTime.of(8,0), LocalTime.of(17,0)),
                    new WorkingHour("Wednesday", LocalTime.of(8,0), LocalTime.of(15,0)),
                    new WorkingHour("Thursday", LocalTime.of(8,0), LocalTime.of(17,0)),
                    new WorkingHour("Friday", LocalTime.of(9,0), LocalTime.of(13,0)),
                    new WorkingHour("Saturday", LocalTime.of(9,0), LocalTime.of(15,0))
                )).build(),
                BranchRequestDto.builder().branchName("Stellenbosch Head Office").address("5 Neutron Rd, Techno Park, Stellenbosch, 7600").phoneNumber("021 809 5900").email("Stellenbosch@CapitecBank.co.za").workingHours(List.of(
                    new WorkingHour("Monday", LocalTime.of(8,0), LocalTime.of(17,0)),
                    new WorkingHour("Tuesday", LocalTime.of(8,0), LocalTime.of(17,0)),
                    new WorkingHour("Wednesday", LocalTime.of(8,0), LocalTime.of(15,0)),
                    new WorkingHour("Thursday", LocalTime.of(8,0), LocalTime.of(17,0)),
                    new WorkingHour("Friday", LocalTime.of(8,0), LocalTime.of(13,0)),
                    new WorkingHour("Saturday", LocalTime.of(8,0), LocalTime.of(15,0))
                )).build(),
                BranchRequestDto.builder().branchName("Canal Walk").address("Shop 171, Century Bvld, Century City, Cape Town, 7441").phoneNumber("021 762 8931").email("CanalWalk@CapitecBank.co.za").workingHours(List.of(
                    new WorkingHour("Monday", LocalTime.of(9,0), LocalTime.of(18,0)),
                    new WorkingHour("Tuesday", LocalTime.of(9,0), LocalTime.of(18,0)),
                    new WorkingHour("Wednesday", LocalTime.of(9,0), LocalTime.of(18,0)),
                    new WorkingHour("Thursday", LocalTime.of(9,0), LocalTime.of(18,0)),
                    new WorkingHour("Friday", LocalTime.of(9,0), LocalTime.of(18,0)),
                    new WorkingHour("Saturday", LocalTime.of(9,0), LocalTime.of(15,0)),
                    new WorkingHour("Sunday", LocalTime.of(9,0), LocalTime.of(13,0))
                )).build(),
                BranchRequestDto.builder().branchName("Woodstock").address("172 Victoria Rd, Woostock, Cape Town, 7915").phoneNumber("021 941 1377").email("Woodstock@CapitecBank.co.za").workingHours(List.of(
                    new WorkingHour("Monday", LocalTime.of(8,0), LocalTime.of(17,0)),
                    new WorkingHour("Tuesday", LocalTime.of(8,0), LocalTime.of(17,0)),
                    new WorkingHour("Wednesday", LocalTime.of(8,30), LocalTime.of(17,0)),
                    new WorkingHour("Thursday", LocalTime.of(8,0), LocalTime.of(17,0)),
                    new WorkingHour("Friday", LocalTime.of(8,0), LocalTime.of(13,0)),
                    new WorkingHour("Saturday", LocalTime.of(8,0), LocalTime.of(13,0))
                )).build(),
                BranchRequestDto.builder().branchName("Rondebosch").address("Main Rd, Rondebosch, Cape Town").phoneNumber("0860 102 043").email("Rondebosch@CapitecBank.co.za").workingHours(List.of(
                    new WorkingHour("Monday", LocalTime.of(8,0), LocalTime.of(17,0)),
                    new WorkingHour("Tuesday", LocalTime.of(8,0), LocalTime.of(17,0)),
                    new WorkingHour("Wednesday", LocalTime.of(8,30), LocalTime.of(17,0)),
                    new WorkingHour("Thursday", LocalTime.of(8,0), LocalTime.of(17,0)),
                    new WorkingHour("Friday", LocalTime.of(8,0), LocalTime.of(15,0)),
                    new WorkingHour("Saturday", LocalTime.of(8,0), LocalTime.of(13,0))
                )).build()
            );

            for (BranchRequestDto dto : branchDtos) {
                Branch branch = BranchFactory.createBranch(dto);
                if (branch != null && branch.getBranchName() != null && !branchRepository.existsByBranchName(branch.getBranchName())) {
                    branchRepository.save(branch);
                }
            }

            List<ServiceRequestDto> serviceDtos = Arrays.asList(
                ServiceRequestDto.builder().name("Transact").description("Day-to-day banking: transfers, payments, withdrawals, deposits, bill-payments and P2P moves.").requirements(List.of("ID Document")).build(),
                ServiceRequestDto.builder().name("Credit").description("Access credit facilities: loans, credit-card, overdraft solutions.").requirements(List.of("ID Document", "Proof of Income")).build(),
                ServiceRequestDto.builder().name("Save").description("Open and manage savings or deposit accounts.").requirements(List.of("ID Document", "Proof of Address")).build(),
                ServiceRequestDto.builder().name("Insure").description("Insurance and protection products: life, property, health or asset cover.").requirements(List.of("ID Document", "Insurance Application Form")).build(),
                ServiceRequestDto.builder().name("Business Enquiry").description("Business-banking services: business accounts, commercial loans, business support.").requirements(List.of("Business Registration", "ID Document")).build()
            );

            for (ServiceRequestDto dto : serviceDtos) {
                Service service = ServiceFactory.createService(dto);
                if (service != null && service.getName() != null && !serviceRepository.existsByName(service.getName())) {
                    serviceRepository.save(service);
                }
            }
        };
    }
}
