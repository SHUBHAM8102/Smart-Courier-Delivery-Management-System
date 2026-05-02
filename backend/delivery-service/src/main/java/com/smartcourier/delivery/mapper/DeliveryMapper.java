package com.smartcourier.delivery.mapper;

import com.smartcourier.delivery.dto.AddressDto;
import com.smartcourier.delivery.dto.DeliveryResponse;
import com.smartcourier.delivery.dto.PackageDetailsDto;
import com.smartcourier.delivery.entity.Address;
import com.smartcourier.delivery.entity.Delivery;
import com.smartcourier.delivery.entity.PackageDetails;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface DeliveryMapper {

    Address toAddress(AddressDto dto);

    AddressDto toAddressDto(Address address);

    PackageDetails toPackageDetails(PackageDetailsDto dto);

    PackageDetailsDto toPackageDetailsDto(PackageDetails details);

    DeliveryResponse toResponse(Delivery delivery);
}
