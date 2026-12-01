package com.keepyourmoney.model;

import java.math.BigDecimal;

public record MonthlyStats (BigDecimal income, BigDecimal totalSpent, BigDecimal totalSavings, BigDecimal balance) {}
