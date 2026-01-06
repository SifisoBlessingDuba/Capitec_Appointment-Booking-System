package abs.co.za.factory;

import abs.co.za.domain.Service;
import abs.co.za.dto.serviceDto.ServiceRequestDto;
import abs.co.za.util.Helper;

public class ServiceFactory {
    public static Service createService(ServiceRequestDto dto){
        if(Helper.isNullOrEmpty(dto.getName())
        || Helper.isNullOrEmpty(dto.getDescription())
        || !Helper.isValidStringList(dto.getRequirements())){
            return null;
        }
        return Service.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .requirements(dto.getRequirements())
                .build();
    }
}