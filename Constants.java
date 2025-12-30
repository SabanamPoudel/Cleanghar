package com.example.cleanghar.utils;

public class Constants {

    public static final String ROLE_CUSTOMER = "customer";
    public static final String ROLE_CLEANER = "cleaner";

    public static final String SERVICE_2HR = "2hr";
    public static final String SERVICE_4HR = "4hr";
    public static final String SERVICE_FULLDAY = "fullday";

    public static final int PRICE_2HR = 600;
    public static final int PRICE_4HR = 1100;
    public static final int PRICE_FULLDAY = 2200;

    public static final String STATUS_PENDING = "pending";
    public static final String STATUS_ASSIGNED = "assigned";
    public static final String STATUS_ACCEPTED = "accepted";
    public static final String STATUS_COMPLETED = "completed";
    public static final String STATUS_CANCELLED = "cancelled";

    public static final String AREA_BANESHWOR = "New Baneshwor";
    public static final String AREA_KOTESHWOR = "Koteshwor";

    public static final String COLLECTION_USERS = "users";
    public static final String COLLECTION_CLEANERS = "cleaners";
    public static final String COLLECTION_BOOKINGS = "bookings";
    public static final String COLLECTION_AREAS = "areas";

    public static final String PAYMENT_CASH = "cash";

    public static int getPriceForService(String serviceType) {
        switch (serviceType) {
            case SERVICE_2HR:
                return PRICE_2HR;
            case SERVICE_4HR:
                return PRICE_4HR;
            case SERVICE_FULLDAY:
                return PRICE_FULLDAY;
            default:
                return 0;
        }
    }

    public static String getServiceDisplayName(String serviceType) {
        switch (serviceType) {
            case SERVICE_2HR:
                return "2 Hours Cleaning";
            case SERVICE_4HR:
                return "4 Hours Cleaning";
            case SERVICE_FULLDAY:
                return "Full Day Cleaning";
            default:
                return "Unknown Service";
        }
    }

    public static String getStatusDisplayName(String status) {
        switch (status) {
            case STATUS_PENDING:
                return "Pending Assignment";
            case STATUS_ASSIGNED:
                return "Assigned to Cleaner";
            case STATUS_ACCEPTED:
                return "Accepted by Cleaner";
            case STATUS_COMPLETED:
                return "Completed";
            case STATUS_CANCELLED:
                return "Cancelled";
            default:
                return "Unknown Status";
        }
    }
}

