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


public enum Timeframe {
    ONE_MIN("1m"), FIVE_MIN("5m"), FIFTEEN_MIN("15m"),
    THIRTY_MIN("30m"), ONE_HOUR("1h"), FOUR_HOUR("4h"),
    ONE_DAY("1d"), ONE_WEEK("1w"), ONE_MONTH("1M");
    
    private final String value;
    
    Timeframe(String value) {
        this.value = value;
    }
    
    public String getValue() {
        return value;
    }
}
