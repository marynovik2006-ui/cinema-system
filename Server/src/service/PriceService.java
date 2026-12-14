package service;

import db.DatabaseManager;
import java.sql.*;

public class PriceService {
    private final DatabaseManager dbManager;

    public PriceService(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    public String updatePrice(String filmName, String basePrice, String vipPrice, String discount) {

        return "PRICE_UPDATED";
    }
}
