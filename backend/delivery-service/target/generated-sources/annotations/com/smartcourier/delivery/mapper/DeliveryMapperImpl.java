package com.smartcourier.delivery.mapper;

import com.smartcourier.delivery.dto.AddressDto;
import com.smartcourier.delivery.dto.DeliveryResponse;
import com.smartcourier.delivery.dto.PackageDetailsDto;
import com.smartcourier.delivery.entity.Address;
import com.smartcourier.delivery.entity.Delivery;
import com.smartcourier.delivery.entity.DeliveryStatus;
import com.smartcourier.delivery.entity.PackageDetails;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-04-30T15:28:13+0530",
    comments = "version: 1.6.2, compiler: Eclipse JDT (IDE) 3.46.0.v20260407-0427, environment: Java 21.0.10 (Eclipse Adoptium)"
)
@Component
public class DeliveryMapperImpl implements DeliveryMapper {

    @Override
    public Address toAddress(AddressDto dto) {
        if ( dto == null ) {
            return null;
        }

        Address.AddressBuilder address = Address.builder();

        address.city( dto.city() );
        address.contactName( dto.contactName() );
        address.country( dto.country() );
        address.line1( dto.line1() );
        address.line2( dto.line2() );
        address.phoneNumber( dto.phoneNumber() );
        address.postalCode( dto.postalCode() );
        address.state( dto.state() );

        return address.build();
    }

    @Override
    public AddressDto toAddressDto(Address address) {
        if ( address == null ) {
            return null;
        }

        String contactName = null;
        String phoneNumber = null;
        String line1 = null;
        String line2 = null;
        String city = null;
        String state = null;
        String postalCode = null;
        String country = null;

        contactName = address.getContactName();
        phoneNumber = address.getPhoneNumber();
        line1 = address.getLine1();
        line2 = address.getLine2();
        city = address.getCity();
        state = address.getState();
        postalCode = address.getPostalCode();
        country = address.getCountry();

        AddressDto addressDto = new AddressDto( contactName, phoneNumber, line1, line2, city, state, postalCode, country );

        return addressDto;
    }

    @Override
    public PackageDetails toPackageDetails(PackageDetailsDto dto) {
        if ( dto == null ) {
            return null;
        }

        PackageDetails.PackageDetailsBuilder packageDetails = PackageDetails.builder();

        packageDetails.declaredValue( dto.declaredValue() );
        packageDetails.heightCm( dto.heightCm() );
        packageDetails.itemDescription( dto.itemDescription() );
        packageDetails.lengthCm( dto.lengthCm() );
        packageDetails.weightKg( dto.weightKg() );
        packageDetails.widthCm( dto.widthCm() );

        return packageDetails.build();
    }

    @Override
    public PackageDetailsDto toPackageDetailsDto(PackageDetails details) {
        if ( details == null ) {
            return null;
        }

        String itemDescription = null;
        double weightKg = 0.0d;
        double lengthCm = 0.0d;
        double widthCm = 0.0d;
        double heightCm = 0.0d;
        BigDecimal declaredValue = null;

        itemDescription = details.getItemDescription();
        weightKg = details.getWeightKg();
        lengthCm = details.getLengthCm();
        widthCm = details.getWidthCm();
        heightCm = details.getHeightCm();
        declaredValue = details.getDeclaredValue();

        PackageDetailsDto packageDetailsDto = new PackageDetailsDto( itemDescription, weightKg, lengthCm, widthCm, heightCm, declaredValue );

        return packageDetailsDto;
    }

    @Override
    public DeliveryResponse toResponse(Delivery delivery) {
        if ( delivery == null ) {
            return null;
        }

        String id = null;
        String customerId = null;
        String trackingNumber = null;
        DeliveryStatus status = null;
        String serviceType = null;
        String specialInstructions = null;
        BigDecimal deliveryPrice = null;
        String originWarehouse = null;
        String destinationWarehouse = null;
        String currentWarehouse = null;
        AddressDto pickupAddress = null;
        AddressDto dropAddress = null;
        PackageDetailsDto packageDetails = null;
        LocalDateTime createdAt = null;
        LocalDateTime updatedAt = null;

        id = delivery.getId();
        customerId = delivery.getCustomerId();
        trackingNumber = delivery.getTrackingNumber();
        status = delivery.getStatus();
        serviceType = delivery.getServiceType();
        specialInstructions = delivery.getSpecialInstructions();
        deliveryPrice = delivery.getDeliveryPrice();
        originWarehouse = delivery.getOriginWarehouse();
        destinationWarehouse = delivery.getDestinationWarehouse();
        currentWarehouse = delivery.getCurrentWarehouse();
        pickupAddress = toAddressDto( delivery.getPickupAddress() );
        dropAddress = toAddressDto( delivery.getDropAddress() );
        packageDetails = toPackageDetailsDto( delivery.getPackageDetails() );
        createdAt = delivery.getCreatedAt();
        updatedAt = delivery.getUpdatedAt();

        DeliveryResponse deliveryResponse = new DeliveryResponse( id, customerId, trackingNumber, status, serviceType, specialInstructions, deliveryPrice, originWarehouse, destinationWarehouse, currentWarehouse, pickupAddress, dropAddress, packageDetails, createdAt, updatedAt );

        return deliveryResponse;
    }
}
