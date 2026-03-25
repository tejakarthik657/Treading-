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


public enum CompanySector {
    TECHNOLOGY, FINANCE, HEALTHCARE, ENERGY,
    CONSUMER, INDUSTRIAL, REAL_ESTATE, UTILITIES,
    MATERIALS, TELECOMMUNICATIONS
}
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }
}
