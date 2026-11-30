package com.joysistvi.prestigefitnesscliapp.service;

import com.joysistvi.prestigefitnesscliapp.model.PaymentMethod;
import com.joysistvi.prestigefitnesscliapp.repository.PaymentMethodRepository;

import java.util.ArrayList;
import java.util.List;

public class PaymentMethodServiceImpl implements PaymentMethodService {

    private final PaymentMethodRepository paymentMethodRepository;

    public PaymentMethodServiceImpl(PaymentMethodRepository paymentMethodRepository) {
        this.paymentMethodRepository = paymentMethodRepository;
    }

    @Override
    public boolean createPaymentMethod(String methodName, String methodType, String accountNumber, String accountName) {
        if (methodName == null || methodName.trim().isEmpty()) {
            System.out.println("Validation Error: Method name is required.");
            return false;
        }
        if (methodType == null || methodType.trim().isEmpty()) {
            System.out.println("Validation Error: Method type is required.");
            return false;
        }
        String type = methodType.trim().toUpperCase();
        if (!type.equals("E_WALLET") && !type.equals("BANK_TRANSFER")) {
            System.out.println("Validation Error: Method type must be E_WALLET or BANK_TRANSFER.");
            return false;
        }
        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            System.out.println("Validation Error: Account number is required.");
            return false;
        }
        if (accountName == null || accountName.trim().isEmpty()) {
            System.out.println("Validation Error: Account name is required.");
            return false;
        }

        PaymentMethod pm = new PaymentMethod(methodName.trim(), type, accountNumber.trim(), accountName.trim());
        return paymentMethodRepository.save(pm);
    }

    @Override
    public PaymentMethod getById(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: ID must be greater than 0.");
            return null;
        }
        return paymentMethodRepository.findById(id);
    }

    @Override
    public List<PaymentMethod> getAllActive() {
        return paymentMethodRepository.findAllActive();
    }

    @Override
    public List<PaymentMethod> getAllArchived() {
        return paymentMethodRepository.findAllArchived();
    }

    @Override
    public List<PaymentMethod> getByType(String methodType) {
        if (methodType == null || methodType.trim().isEmpty()) {
            System.out.println("Validation Error: Method type is required.");
            return new ArrayList<>();
        }
        return paymentMethodRepository.findByType(methodType.trim().toUpperCase());
    }

    @Override
    public List<PaymentMethod> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            System.out.println("Validation Error: Search keyword is required.");
            return new ArrayList<>();
        }
        return paymentMethodRepository.search(keyword.trim());
    }

    @Override
    public boolean updatePaymentMethod(int id, String methodName, String methodType, String accountNumber,
            String accountName) {
        if (id <= 0) {
            System.out.println("Validation Error: ID must be greater than 0.");
            return false;
        }
        if (methodName == null || methodName.trim().isEmpty()) {
            System.out.println("Validation Error: Method name is required.");
            return false;
        }
        if (methodType == null || methodType.trim().isEmpty()) {
            System.out.println("Validation Error: Method type is required.");
            return false;
        }
        String type = methodType.trim().toUpperCase();
        if (!type.equals("E_WALLET") && !type.equals("BANK_TRANSFER")) {
            System.out.println("Validation Error: Method type must be E_WALLET or BANK_TRANSFER.");
            return false;
        }
        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            System.out.println("Validation Error: Account number is required.");
            return false;
        }
        if (accountName == null || accountName.trim().isEmpty()) {
            System.out.println("Validation Error: Account name is required.");
            return false;
        }

        PaymentMethod pm = new PaymentMethod();
        pm.setId(id);
        pm.setMethodName(methodName.trim());
        pm.setMethodType(type);
        pm.setAccountNumber(accountNumber.trim());
        pm.setAccountName(accountName.trim());
        return paymentMethodRepository.update(pm);
    }

    @Override
    public boolean archive(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: ID must be greater than 0.");
            return false;
        }
        return paymentMethodRepository.archive(id);
    }

    @Override
    public boolean restore(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: ID must be greater than 0.");
            return false;
        }
        return paymentMethodRepository.restore(id);
    }

    @Override
    public boolean delete(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: ID must be greater than 0.");
            return false;
        }
        return paymentMethodRepository.deleteById(id);
    }
}
