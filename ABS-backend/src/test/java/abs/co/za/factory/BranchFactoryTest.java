package abs.co.za.factory;

import abs.co.za.domain.Branch;
import abs.co.za.dto.branchDto.BranchRequestDto;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BranchFactoryTest {

    @Test
    void createBranch_success() {
        BranchRequestDto dto = BranchRequestDto.builder()
                .branchName("Cape Town Branch")
                .address("123 Loop Street")
                .phoneNumber("0211234567")
                .build();

        Branch branch = BranchFactory.createBranch(dto);

        assertNotNull(branch);
       // assertNotNull(branch.getBranchID());
        assertEquals("Cape Town Branch", branch.getBranchName());
        assertEquals("123 Loop Street", branch.getAddress());
        assertEquals("0211234567", branch.getPhoneNumber());
    }

    @Test
    void createBranch_nullName_returnsNull() {
        BranchRequestDto dto = BranchRequestDto.builder()
                .branchName(null)
                .address("123 Loop Street")
                .phoneNumber("0211234567")
                .build();

        Branch branch = BranchFactory.createBranch(dto);

        assertNull(branch);
    }

    @Test
    void createBranch_emptyAddress_returnsNull() {
        BranchRequestDto dto = BranchRequestDto.builder()
                .branchName("Cape Town")
                .address(null)
                .phoneNumber("0211234567")
                .build();

        Branch branch = BranchFactory.createBranch(dto);

        assertNull(branch);
    }

    @Test
    void createBranch_emptyPhone_returnsNull() {
        BranchRequestDto dto = BranchRequestDto.builder()
                .branchName("Cape Town")
                .address("123 Loop Street")
                .phoneNumber(null)
                .build();

        Branch branch = BranchFactory.createBranch(dto);

        assertNull(branch);
    }
}
