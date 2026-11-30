package com.joysistvi.prestigefitnesscliapp.repository;

import com.joysistvi.prestigefitnesscliapp.model.PaymentMethod;

import java.util.List;

public interface PaymentMethodRepository {
    boolean save(PaymentMethod paymentMethod);
    PaymentMethod findById(int id);
    List<PaymentMethod> findAllActive();
    List<PaymentMethod> findAllArchived();
    List<PaymentMethod> findByType(String methodType);
    List<PaymentMethod> search(String keyword);
    boolean update(PaymentMethod paymentMethod);
    boolean archive(int id);
    boolean restore(int id);
    boolean deleteById(int id);
}
