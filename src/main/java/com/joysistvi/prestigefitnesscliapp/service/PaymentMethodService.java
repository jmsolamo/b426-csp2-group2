package com.joysistvi.prestigefitnesscliapp.service;

import com.joysistvi.prestigefitnesscliapp.model.PaymentMethod;

import java.util.List;

public interface PaymentMethodService {
    boolean createPaymentMethod(String methodName, String methodType, String accountNumber, String accountName);
    PaymentMethod getById(int id);
    List<PaymentMethod> getAllActive();
    List<PaymentMethod> getAllArchived();
    List<PaymentMethod> getByType(String methodType);
    List<PaymentMethod> search(String keyword);
    boolean updatePaymentMethod(int id, String methodName, String methodType, String accountNumber, String accountName);
    boolean archive(int id);
    boolean restore(int id);
    boolean delete(int id);
}
