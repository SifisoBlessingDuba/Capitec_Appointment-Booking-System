package abs.co.za.factory;

import abs.co.za.domain.Branch;
import abs.co.za.dto.branchDto.BranchRequestDto;
import abs.co.za.util.Helper;

public class BranchFactory {
    public static Branch createBranch(BranchRequestDto dto){
        if(Helper.isNullOrEmpty(dto.getBranchName()) ||
                Helper.isNullOrEmpty(dto.getAddress()) ||
                Helper.isNullOrEmpty(dto.getPhoneNumber())) {
            return null;
        }
        return Branch.builder()
                .branchName(dto.getBranchName())
                .phoneNumber(dto.getPhoneNumber())
                .address(dto.getAddress())
                .workingHours(dto.getWorkingHours())
                .email(dto.getEmail())
                .build();
    }
}
