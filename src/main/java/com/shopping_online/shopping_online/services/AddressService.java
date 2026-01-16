package com.shopping_online.shopping_online.services;

import com.shopping_online.shopping_online.entities.Addresse;
import com.shopping_online.shopping_online.repositories.AddressRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AddressService {

    @Autowired
    private AddressRepository addressRepository;

    public List<Addresse> getAddressesByUserId(int userId) {
        return addressRepository.findByUserId(userId);
    }

    public Addresse addAddress(int userId, Addresse address) {
        address.setUserId(userId);
        return addressRepository.save(address);
    }

    public void deleteAddress(int addressId, int userId) {
        Addresse address = addressRepository.findById(addressId)
                .orElseThrow(() -> new RuntimeException("Address not found"));

        if (address.getUserId() != userId) {
            throw new RuntimeException("Access denied");
        }

        addressRepository.delete(address);
    }
}
