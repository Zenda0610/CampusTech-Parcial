package com.campus.CampusTechHub.exception;

import com.campus.CampusTechHub.entity.WorkShopStatus;

public class BusinessRuleException extends RuntimeException {
    public BusinessRuleException(WorkShopStatus status) {
        super("No se puede agregar material a un taller con estado " + status);
    }
}
