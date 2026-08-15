package com.service;

import java.util.List;

import com.exception.SupplyChainException;
import com.management.TransportationManagement;
import com.model.Account;
import com.model.Order;
import com.model.Transportation;
import com.util.ApplicationUtil;

public class TransportationService {

    private TransportationManagement transportationManagement = new TransportationManagement();
    private OrderService orderService = new OrderService();

    public String generateShipmentId(String carrierId) {
        return ApplicationUtil.generateUniqueId("SHIP", carrierId);
    }

    /** Places a shipment and returns its generated ID so the UI can display it. */
    public String placeShipment(String orderId, String carrierId, String status, Account currentAccount) throws Exception {
        String shipmentId = generateShipmentId(carrierId);
        boolean success = insert(orderId, carrierId, status, currentAccount, shipmentId);
        return success ? shipmentId : null;
    }

    public boolean insert(String orderId, String carrierId, String status, Account currentAccount) throws Exception {
        return insert(orderId, carrierId, status, currentAccount, generateShipmentId(carrierId));
    }

    public boolean insert(String orderId, String carrierId, String status, Account currentAccount, String shipmentId) throws Exception {
        if (currentAccount == null) {
            throw new SupplyChainException("Please login first.");
        }

        if (!isValidStatus(status)) {
            throw new SupplyChainException("Shipment status must be Pending, In Transit, Shipped, Delivered, or Cancelled.");
        }

        Order order = orderService.retrieve(orderId, currentAccount);

        Transportation transportation = new Transportation(
                shipmentId,
                order,
                carrierId,
                status,
                currentAccount
        );

        return transportationManagement.insertTransportation(transportation);
    }

    public boolean updateStatus(String shipmentId, String status, Account currentAccount) throws Exception {
        if (currentAccount == null) {
            throw new SupplyChainException("Please login first.");
        }

        if (!isValidStatus(status)) {
            throw new SupplyChainException("Shipment status must be Pending, In Transit, or Delivered.");
        }

        Transportation transportation = retrieve(shipmentId, currentAccount);

        boolean updated = transportationManagement.updateTransportationStatus(
                shipmentId,
                status,
                currentAccount.getAccountId()
        );

        if (updated && status.equalsIgnoreCase("Delivered")) {
            orderService.updateStatus(transportation.getOrder().getOrderId(), "Delivered", currentAccount);
        }

        return updated;
    }

    public boolean delete(String shipmentId, Account currentAccount) throws Exception {
        if (currentAccount == null) {
            throw new SupplyChainException("Please login first.");
        }

        retrieve(shipmentId, currentAccount);

        return transportationManagement.deleteTransportation(shipmentId, currentAccount.getAccountId());
    }

    public Transportation retrieve(String shipmentId, Account currentAccount) throws Exception {
        if (currentAccount == null) {
            throw new SupplyChainException("Please login first.");
        }

        Transportation transportation = transportationManagement.retrieveTransportation(
                shipmentId,
                currentAccount.getAccountId()
        );

        if (transportation == null) {
            throw new SupplyChainException("Shipment ID not found in your account.");
        }

        return transportation;
    }

    public Transportation retrieveByOrderId(String orderId, Account currentAccount) throws Exception {
        if (currentAccount == null) {
            throw new SupplyChainException("Please login first.");
        }

        Transportation transportation = transportationManagement.retrieveTransportationByOrderId(
                orderId,
                currentAccount.getAccountId()
        );

        if (transportation == null) {
            throw new SupplyChainException("Shipment not found for this order in your account.");
        }

        return transportation;
    }

    public List<Transportation> retrieveAll(Account currentAccount) throws Exception {
        if (currentAccount == null) {
            throw new SupplyChainException("Please login first.");
        }

        return transportationManagement.retrieveAllTransportation(currentAccount.getAccountId());
    }

    private boolean isValidStatus(String status) {
        return status.equalsIgnoreCase("Pending")
                || status.equalsIgnoreCase("In Transit")
                || status.equalsIgnoreCase("Shipped")
                || status.equalsIgnoreCase("Delivered")
                || status.equalsIgnoreCase("Cancelled");
    }
}