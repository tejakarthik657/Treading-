package com.tradingplatform.model.enums;

import com.tradingplatform.model.entity.*;
import com.tradingplatform.model.enums.*;
import com.tradingplatform.model.dto.request.*;
import com.tradingplatform.model.dto.response.*;
import com.tradingplatform.repository.*;
import com.tradingplatform.service.*;
import com.tradingplatform.security.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.*;
import org.springframework.security.core.Authentication;
import jakarta.validation.Valid;
import java.util.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.stream.Collectors;


/**
 * Price data quality enumeration tracking data source and freshness
 */
public enum PriceDataQuality {
    REAL_TIME("Real-time data (< 1 second delay)"),
    DELAYED_15MIN("15-minute delayed data"),
    EOD("End of day data"),
    SIMULATED("Simulated/backtesting data");
    
    private final String description;
    
    PriceDataQuality(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
    
    public boolean isRealTime() {
        return this == REAL_TIME;
    }
}
